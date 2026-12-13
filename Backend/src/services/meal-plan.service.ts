import { Prisma } from '@prisma/client';
import type { z } from 'zod';
import { HttpError } from '../errors/http-error';
import { findMissingIngredients } from '../models/meal-plan.response';
import { prisma } from '../prisma';
import {
  calculateGoalKcal,
  computeMealPlanFactor,
  summarizeLines,
} from '../utils/nutrition';
import {
  addUtcDays,
  decimalToNumber,
  formatDateOnlyUtc,
  parseDateOnlyUtc,
  roundOne,
} from '../utils/params';
import type {
  createMealPlan,
  eatPlannedMeal,
  generateMealPlan,
  updatePlannedMeal,
} from '../validations/meal-plan.validation';
import { fridgeService } from './fridge.service';
import { mealHistoryInclude } from './meal-history.service';
import { recipeInclude } from './recipe.service';

export const mealPlanInclude = {
  plannedMeals: {
    include: {
      recipe: { include: recipeInclude },
      mealSlot: true,
    },
    orderBy: [{ date: 'asc' as const }, { createdAt: 'asc' as const }, { id: 'asc' as const }],
  },
} satisfies Prisma.MealPlanInclude;

const mainMealSlotNames = ['Sarapan', 'Makan Siang', 'Makan Malam'] as const;

export const mealPlanService = {
  list(userId: string) {
    return prisma.mealPlan.findMany({
      where: { userId },
      include: mealPlanInclude,
      orderBy: [{ createdAt: 'desc' }, { id: 'asc' }],
    });
  },
  get(userId: string, id: string) {
    return prisma.mealPlan.findFirst({
      where: { id, userId },
      include: mealPlanInclude,
    });
  },
  async create(userId: string, input: z.infer<typeof createMealPlan>) {
    const recipeIds = Array.from(new Set(input.plannedMeals.map(function getRecipeId(meal) {
      return meal.recipeId;
    })));
    const slotIds = Array.from(new Set(input.plannedMeals.map(function getSlotId(meal) {
      return meal.mealSlotId;
    })));

    const [recipes, slots] = await Promise.all([
      prisma.recipe.findMany({ where: { id: { in: recipeIds } }, select: { id: true } }),
      prisma.mealSlot.findMany({ where: { id: { in: slotIds } }, select: { id: true } }),
    ]);

    if (recipes.length !== recipeIds.length) {
      throw new HttpError(400, 'One or more recipes do not exist');
    }
    if (slots.length !== slotIds.length) {
      throw new HttpError(400, 'One or more meal slots do not exist');
    }

    return prisma.mealPlan.create({
      data: {
        userId,
        plannedMeals: {
          create: input.plannedMeals.map(function toPlanned(item) {
            return {
              recipeId: item.recipeId,
              mealSlotId: item.mealSlotId,
              date: parseDateOnlyUtc(item.date),
              portionScaling: item.portionScaling ?? 1,
              isEaten: item.isEaten ?? false,
            };
          }),
        },
      },
      include: mealPlanInclude,
    });
  },
  async generate(userId: string, input: z.infer<typeof generateMealPlan>) {
    const [user, latestCalibration, allRecipes, allSlots, availability] = await Promise.all([
      prisma.user.findUnique({ where: { id: userId } }),
      prisma.bodyCalibration.findFirst({
        where: { userId },
        orderBy: [{ lastUpdated: 'desc' }, { createdAt: 'desc' }],
      }),
      prisma.recipe.findMany({
        include: recipeInclude,
        orderBy: [{ createdAt: 'asc' }, { id: 'asc' }],
      }),
      prisma.mealSlot.findMany({ orderBy: [{ createdAt: 'asc' }, { id: 'asc' }] }),
      fridgeService.getAvailabilityMap(userId),
    ]);

    if (!user) {
      throw new HttpError(404, 'User not found');
    }

    const usableRecipes = allRecipes.filter(function hasIngredients(recipe) {
      return recipe.recipeIngredients.length > 0;
    });
    if (usableRecipes.length === 0) {
      throw new HttpError(400, 'No recipes with ingredients are available for meal planning');
    }

    const multiIngredientRecipes = usableRecipes.filter(function isMultiIngredient(recipe) {
      return recipe.recipeIngredients.length > 1;
    });
    const candidateRecipes = multiIngredientRecipes.length > 0 ? multiIngredientRecipes : usableRecipes;

    const dailyGoalKcal = input.dailyGoalKcal
      ?? (latestCalibration
        ? calculateGoalKcal(latestCalibration.tdeeActual, latestCalibration.targetGoal)
        : 1800);
    const dailyBudget = decimalToNumber(user.budget);
    const useBudget = input.useBudget ?? true;
    const prioritizeFridge = input.prioritizeFridge ?? true;

    const scoredCandidates = candidateRecipes.map(function evaluateCandidate(recipe) {
      const baseSummary = summarizeLines(recipe.recipeIngredients, 1);
      const factor = computeMealPlanFactor(
        baseSummary.calories,
        baseSummary.estimatedPrice,
        dailyGoalKcal,
        dailyBudget,
        useBudget,
      );
      const missingCount = findMissingIngredients(recipe, factor, availability).length;
      return { recipe, factor, missingCount };
    });

    if (prioritizeFridge) {
      scoredCandidates.sort(function byMissingCount(left, right) {
        return left.missingCount - right.missingCount;
      });
    }

    const startDateKey = input.startDate ?? formatDateOnlyUtc(new Date());
    const startDate = parseDateOnlyUtc(startDateKey);

    let targetSlots: Array<{ id: string }>;
    let daysCount = 1;

    if (input.horizon === 'SINGLE_MEAL') {
      if (input.mealSlotId) {
        const chosen = allSlots.find(function matchesSlot(slot) {
          return slot.id === input.mealSlotId;
        });
        if (!chosen) {
          throw new HttpError(400, 'Meal slot not found');
        }
        targetSlots = [chosen];
      } else {
        const defaultSlot = allSlots.find(function isSarapan(slot) {
          return slot.name === 'Sarapan';
        }) ?? allSlots[0];
        if (!defaultSlot) {
          throw new HttpError(400, 'No meal slots configured');
        }
        targetSlots = [defaultSlot];
      }
    } else {
      daysCount = input.horizon === 'MULTI_DAY' ? (input.days ?? 3) : 1;
      const orderedMain = mainMealSlotNames
        .map(function findSlot(name) {
          return allSlots.find(function matchesName(slot) {
            return slot.name === name;
          });
        })
        .filter(function isDefined<T>(value: T | undefined): value is T {
          return value !== undefined;
        });
      targetSlots = orderedMain.length > 0 ? orderedMain : allSlots.slice(0, 3);
      if (targetSlots.length === 0) {
        throw new HttpError(400, 'No meal slots configured');
      }
    }

    const plannedMealsData: Array<{
      recipeId: string;
      mealSlotId: string;
      date: Date;
      portionScaling: number;
      isEaten: boolean;
    }> = [];

    let cursor = 0;
    for (let dayOffset = 0; dayOffset < daysCount; dayOffset += 1) {
      const mealDate = addUtcDays(startDate, dayOffset);
      for (const slot of targetSlots) {
        const pick = scoredCandidates[cursor % scoredCandidates.length];
        plannedMealsData.push({
          recipeId: pick.recipe.id,
          mealSlotId: slot.id,
          date: mealDate,
          portionScaling: pick.factor,
          isEaten: false,
        });
        cursor += 1;
      }
    }

    return prisma.mealPlan.create({
      data: {
        userId,
        plannedMeals: {
          create: plannedMealsData,
        },
      },
      include: mealPlanInclude,
    });
  },
  async updatePlannedMeal(
    userId: string,
    planId: string,
    plannedMealId: string,
    input: z.infer<typeof updatePlannedMeal>,
  ) {
    const existing = await prisma.plannedMeal.findFirst({
      where: {
        id: plannedMealId,
        mealPlanId: planId,
        mealPlan: { userId },
      },
    });
    if (!existing) {
      throw new HttpError(404, 'Planned meal not found');
    }

    if (existing.isEaten && input.isEaten !== false && (input.recipeId !== undefined || input.portionScaling !== undefined)) {
      throw new HttpError(409, 'Cannot modify recipe or portion scaling of an eaten planned meal');
    }

    if (input.recipeId !== undefined) {
      const recipe = await prisma.recipe.findUnique({ where: { id: input.recipeId } });
      if (!recipe) {
        throw new HttpError(400, 'Recipe not found');
      }
    }

    if (input.mealSlotId !== undefined) {
      const slot = await prisma.mealSlot.findUnique({ where: { id: input.mealSlotId } });
      if (!slot) {
        throw new HttpError(400, 'Meal slot not found');
      }
    }

    return prisma.plannedMeal.update({
      where: { id: existing.id },
      data: {
        ...(input.recipeId !== undefined ? { recipeId: input.recipeId } : {}),
        ...(input.mealSlotId !== undefined ? { mealSlotId: input.mealSlotId } : {}),
        ...(input.date !== undefined ? { date: parseDateOnlyUtc(input.date) } : {}),
        ...(input.portionScaling !== undefined ? { portionScaling: input.portionScaling } : {}),
        ...(input.isEaten !== undefined ? { isEaten: input.isEaten } : {}),
      },
      include: {
        recipe: { include: recipeInclude },
        mealSlot: true,
      },
    });
  },
  async eatPlannedMeal(
    userId: string,
    planId: string,
    plannedMealId: string,
    input?: z.infer<typeof eatPlannedMeal>,
  ) {
    const deductFridge = input?.deductFridge ?? false;
    const eatenAt = input?.eatenAt ? new Date(input.eatenAt) : undefined;

    return prisma.$transaction(async function markEatenTx(tx) {
      const plannedMeal = await tx.plannedMeal.findFirst({
        where: {
          id: plannedMealId,
          mealPlanId: planId,
          mealPlan: { userId },
        },
        include: {
          recipe: { include: recipeInclude },
          mealSlot: true,
        },
      });
      if (!plannedMeal) {
        throw new HttpError(404, 'Planned meal not found');
      }
      if (plannedMeal.isEaten) {
        throw new HttpError(409, 'Planned meal has already been logged');
      }

      if (deductFridge) {
        const userFridges = await tx.fridge.findMany({
          where: { userId },
          include: {
            fridgeItem: {
              include: { ingredient: true, unit: true },
            },
          },
          orderBy: [{ createdAt: 'asc' }, { id: 'asc' }],
        });

        const requiredByKey = new Map<string, { ingredientName: string; unitName: string; required: number }>();
        for (const line of plannedMeal.recipe.recipeIngredients) {
          const key = `${line.ingredientId}:${line.unitId}`;
          const prev = requiredByKey.get(key);
          const scaledQty = roundOne(line.quantity * plannedMeal.portionScaling);
          requiredByKey.set(key, {
            ingredientName: line.ingredient.name,
            unitName: line.unit.name,
            required: roundOne((prev?.required ?? 0) + scaledQty),
          });
        }

        const missingLabels: string[] = [];
        for (const [key, req] of requiredByKey.entries()) {
          const matching = userFridges.filter(function matchesEntry(entry) {
            return `${entry.fridgeItem.ingredientId}:${entry.fridgeItem.unitId}` === key;
          });
          const totalAvailable = matching.reduce(function sumQty(acc, entry) {
            return acc + entry.fridgeItem.quantity;
          }, 0);
          if (totalAvailable < req.required) {
            missingLabels.push(`${req.ingredientName} (butuh ${req.required} ${req.unitName}, tersedia ${roundOne(totalAvailable)} ${req.unitName})`);
          }
        }

        if (missingLabels.length > 0) {
          throw new HttpError(400, `Insufficient fridge stock: ${missingLabels.join(', ')}`);
        }

        // FIFO deduction across matching fridge stock entries
        for (const [key, req] of requiredByKey.entries()) {
          let remainingToDeduct = req.required;
          const matching = userFridges.filter(function matchesEntry(entry) {
            return `${entry.fridgeItem.ingredientId}:${entry.fridgeItem.unitId}` === key;
          });
          for (const entry of matching) {
            if (remainingToDeduct <= 0) {
              break;
            }
            const used = Math.min(entry.fridgeItem.quantity, remainingToDeduct);
            const nextQty = roundOne(entry.fridgeItem.quantity - used);
            remainingToDeduct = roundOne(remainingToDeduct - used);

            if (nextQty <= 0) {
              await tx.fridge.delete({ where: { id: entry.id } });
              const otherLinks = await tx.fridge.count({ where: { fridgeItemId: entry.fridgeItemId } });
              if (otherLinks === 0) {
                await tx.fridgeItem.delete({ where: { id: entry.fridgeItemId } });
              }
            } else {
              await tx.fridgeItem.update({
                where: { id: entry.fridgeItemId },
                data: { quantity: nextQty },
              });
            }
          }
        }
      }

      const updatedPlannedMeal = await tx.plannedMeal.update({
        where: { id: plannedMeal.id },
        data: { isEaten: true },
        include: {
          recipe: { include: recipeInclude },
          mealSlot: true,
        },
      });

      const loggedHistory = await tx.mealHistory.create({
        data: {
          userId,
          recipeId: plannedMeal.recipeId,
          mealSlotId: plannedMeal.mealSlotId,
          eatenAt: eatenAt ?? plannedMeal.date,
        },
        include: mealHistoryInclude,
      });

      return { plannedMeal: updatedPlannedMeal, mealHistory: loggedHistory };
    });
  },
  async remove(userId: string, id: string) {
    const existing = await prisma.mealPlan.findFirst({ where: { id, userId } });
    if (!existing) {
      throw new HttpError(404, 'Meal plan not found');
    }
    return prisma.mealPlan.delete({ where: { id: existing.id } });
  },
};
