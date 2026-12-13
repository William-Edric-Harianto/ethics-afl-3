import { Prisma } from '@prisma/client';
import type { z } from 'zod';
import { HttpError } from '../errors/http-error';
import {
  DailyNutritionPoint,
  MealHistorySummaryResponse,
  toMealHistoryResponse,
} from '../models/meal-history.response';
import { prisma } from '../prisma';
import { resolveAndValidateIngredientLines } from '../utils/ingredient-lines';
import { calculateGoalKcal, calculateMacroTargets } from '../utils/nutrition';
import { addUtcDays, formatDateOnlyUtc, parseDateOnlyUtc, roundOne } from '../utils/params';
import type {
  createMealHistory,
  mealHistoryListQuery,
  mealHistorySummaryQuery,
  updateMealHistory,
} from '../validations/meal-history.validation';
import { customMealInclude } from './custom-meal.service';
import { recipeInclude } from './recipe.service';

export const mealHistoryInclude = {
  mealSlot: true,
  recipe: { include: recipeInclude },
  customMeal: { include: customMealInclude },
} satisfies Prisma.MealHistoryInclude;

export const mealHistoryService = {
  list(userId: string, query: z.infer<typeof mealHistoryListQuery>) {
    const where: Prisma.MealHistoryWhereInput = { userId };

    if (query.mealSlotId) {
      where.mealSlotId = query.mealSlotId;
    }

    if (query.date) {
      const start = parseDateOnlyUtc(query.date);
      const end = addUtcDays(start, 1);
      where.eatenAt = { gte: start, lt: end };
    } else if (query.startDate || query.endDate) {
      where.eatenAt = {
        ...(query.startDate ? { gte: parseDateOnlyUtc(query.startDate) } : {}),
        ...(query.endDate ? { lt: addUtcDays(parseDateOnlyUtc(query.endDate), 1) } : {}),
      };
    }

    return prisma.mealHistory.findMany({
      where,
      include: mealHistoryInclude,
      orderBy: [{ eatenAt: 'asc' }, { id: 'asc' }],
    });
  },
  get(userId: string, id: string) {
    return prisma.mealHistory.findFirst({
      where: { id, userId },
      include: mealHistoryInclude,
    });
  },
  async create(userId: string, input: z.infer<typeof createMealHistory>) {
    const mealSlot = await prisma.mealSlot.findUnique({ where: { id: input.mealSlotId } });
    if (!mealSlot) {
      throw new HttpError(400, 'Meal slot not found');
    }

    const eatenAt = input.eatenAt ? new Date(input.eatenAt) : new Date();

    if (input.recipeId !== undefined) {
      const recipe = await prisma.recipe.findUnique({ where: { id: input.recipeId } });
      if (!recipe) {
        throw new HttpError(400, 'Recipe not found');
      }
      return prisma.mealHistory.create({
        data: {
          userId,
          mealSlotId: input.mealSlotId,
          recipeId: input.recipeId,
          eatenAt,
        },
        include: mealHistoryInclude,
      });
    }

    if (input.customMealId !== undefined) {
      const customMeal = await prisma.customMeal.findUnique({
        where: { id: input.customMealId },
        include: { mealHistories: { select: { userId: true } } },
      });
      if (!customMeal) {
        throw new HttpError(400, 'Custom meal not found');
      }
      const ownedByOtherOnly = customMeal.mealHistories.length > 0
        && !customMeal.mealHistories.some(function isOwner(history) {
          return history.userId === userId;
        });
      if (ownedByOtherOnly) {
        throw new HttpError(404, 'Custom meal not found');
      }
      return prisma.mealHistory.create({
        data: {
          userId,
          mealSlotId: input.mealSlotId,
          customMealId: input.customMealId,
          eatenAt,
        },
        include: mealHistoryInclude,
      });
    }

    if (!input.customMeal) {
      throw new HttpError(400, 'A recipe or custom meal is required');
    }

    await resolveAndValidateIngredientLines(input.customMeal.ingredients);
    const inlineCustomMeal = input.customMeal;

    return prisma.$transaction(async function createCustomAndLog(tx) {
      const createdCustomMeal = await tx.customMeal.create({
        data: {
          name: inlineCustomMeal.name,
          recipeIngredients: {
            create: inlineCustomMeal.ingredients.map(function toLine(item) {
              return {
                ingredientId: item.ingredientId,
                unitId: item.unitId,
                quantity: item.quantity,
              };
            }),
          },
        },
      });
      return tx.mealHistory.create({
        data: {
          userId,
          mealSlotId: input.mealSlotId,
          customMealId: createdCustomMeal.id,
          eatenAt,
        },
        include: mealHistoryInclude,
      });
    });
  },
  async update(userId: string, id: string, input: z.infer<typeof updateMealHistory>) {
    const existing = await prisma.mealHistory.findFirst({ where: { id, userId } });
    if (!existing) {
      throw new HttpError(404, 'Meal history entry not found');
    }

    if (input.mealSlotId !== undefined) {
      const mealSlot = await prisma.mealSlot.findUnique({ where: { id: input.mealSlotId } });
      if (!mealSlot) {
        throw new HttpError(400, 'Meal slot not found');
      }
    }

    let nextRecipeId = existing.recipeId;
    let nextCustomMealId = existing.customMealId;

    if (input.recipeId !== undefined) {
      if (input.recipeId !== null) {
        const recipe = await prisma.recipe.findUnique({ where: { id: input.recipeId } });
        if (!recipe) {
          throw new HttpError(400, 'Recipe not found');
        }
        nextRecipeId = input.recipeId;
        nextCustomMealId = null;
      } else {
        nextRecipeId = null;
      }
    }

    if (input.customMealId !== undefined) {
      if (input.customMealId !== null) {
        const customMeal = await prisma.customMeal.findUnique({
          where: { id: input.customMealId },
          include: { mealHistories: { select: { userId: true } } },
        });
        if (!customMeal) {
          throw new HttpError(400, 'Custom meal not found');
        }
        const ownedByOtherOnly = customMeal.mealHistories.length > 0
          && !customMeal.mealHistories.some(function isOwner(history) {
            return history.userId === userId;
          });
        if (ownedByOtherOnly) {
          throw new HttpError(404, 'Custom meal not found');
        }
        nextCustomMealId = input.customMealId;
        nextRecipeId = null;
      } else {
        nextCustomMealId = null;
      }
    }

    if ((nextRecipeId === null) === (nextCustomMealId === null)) {
      throw new HttpError(400, 'Meal history must reference exactly one of recipeId or customMealId');
    }

    return prisma.mealHistory.update({
      where: { id: existing.id },
      data: {
        ...(input.mealSlotId !== undefined ? { mealSlotId: input.mealSlotId } : {}),
        ...(input.eatenAt !== undefined ? { eatenAt: new Date(input.eatenAt) } : {}),
        recipeId: nextRecipeId,
        customMealId: nextCustomMealId,
      },
      include: mealHistoryInclude,
    });
  },
  async remove(userId: string, id: string) {
    const existing = await prisma.mealHistory.findFirst({ where: { id, userId } });
    if (!existing) {
      throw new HttpError(404, 'Meal history entry not found');
    }
    return prisma.mealHistory.delete({ where: { id: existing.id } });
  },
  async summary(
    userId: string,
    query: z.infer<typeof mealHistorySummaryQuery>,
  ): Promise<MealHistorySummaryResponse> {
    const daysCount = query.period === 'monthly' ? 30 : query.period === 'weekly' ? 7 : 1;
    const endDateKey = query.date ?? formatDateOnlyUtc(new Date());
    const endDate = parseDateOnlyUtc(endDateKey);
    const startDate = addUtcDays(endDate, -(daysCount - 1));
    const exclusiveEnd = addUtcDays(endDate, 1);

    const [entries, latestCalibration] = await Promise.all([
      prisma.mealHistory.findMany({
        where: {
          userId,
          eatenAt: { gte: startDate, lt: exclusiveEnd },
        },
        include: mealHistoryInclude,
        orderBy: [{ eatenAt: 'asc' }, { id: 'asc' }],
      }),
      prisma.bodyCalibration.findFirst({
        where: { userId },
        orderBy: [{ lastUpdated: 'desc' }, { createdAt: 'desc' }],
      }),
    ]);

    const goalKcal = latestCalibration
      ? calculateGoalKcal(latestCalibration.tdeeActual, latestCalibration.targetGoal)
      : 1800;
    const targets = calculateMacroTargets(goalKcal);

    const bucketMap = new Map<string, DailyNutritionPoint>();
    for (let offset = 0; offset < daysCount; offset += 1) {
      const key = formatDateOnlyUtc(addUtcDays(startDate, offset));
      bucketMap.set(key, {
        date: key,
        calories: 0,
        protein: 0,
        carbs: 0,
        fat: 0,
        mealCount: 0,
      });
    }

    for (const rawEntry of entries) {
      const dto = toMealHistoryResponse(rawEntry);
      const dayKey = formatDateOnlyUtc(rawEntry.eatenAt);
      const bucket = bucketMap.get(dayKey);
      if (bucket) {
        bucket.calories += dto.nutrition.calories;
        bucket.protein = roundOne(bucket.protein + dto.nutrition.protein);
        bucket.carbs = roundOne(bucket.carbs + dto.nutrition.carbs);
        bucket.fat = roundOne(bucket.fat + dto.nutrition.fat);
        bucket.mealCount += 1;
      }
    }

    const dailyBreakdown = Array.from(bucketMap.values());
    const totalCalories = dailyBreakdown.reduce(function sumKcal(acc, day) {
      return acc + day.calories;
    }, 0);
    const totalProtein = roundOne(dailyBreakdown.reduce(function sumProtein(acc, day) {
      return acc + day.protein;
    }, 0));
    const totalCarbs = roundOne(dailyBreakdown.reduce(function sumCarbs(acc, day) {
      return acc + day.carbs;
    }, 0));
    const totalFat = roundOne(dailyBreakdown.reduce(function sumFat(acc, day) {
      return acc + day.fat;
    }, 0));

    return {
      period: query.period,
      startDate: formatDateOnlyUtc(startDate),
      endDate: endDateKey,
      daysCount,
      averageCalories: Math.round(totalCalories / daysCount),
      averageProtein: roundOne(totalProtein / daysCount),
      averageCarbs: roundOne(totalCarbs / daysCount),
      averageFat: roundOne(totalFat / daysCount),
      totalCalories,
      totalProtein,
      totalCarbs,
      totalFat,
      targets,
      dailyBreakdown,
    };
  },
};
