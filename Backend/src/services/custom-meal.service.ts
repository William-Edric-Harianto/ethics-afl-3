import { Prisma } from '@prisma/client';
import type { z } from 'zod';
import { HttpError } from '../errors/http-error';
import { prisma } from '../prisma';
import { resolveAndValidateIngredientLines } from '../utils/ingredient-lines';
import type { createCustomMeal, updateCustomMeal } from '../validations/custom-meal.validation';

export const customMealInclude = {
  recipeIngredients: {
    include: {
      ingredient: true,
      unit: true,
    },
    orderBy: [{ createdAt: 'asc' as const }, { id: 'asc' as const }],
  },
} satisfies Prisma.CustomMealInclude;

async function assertAccessibleByUser(userId: string, id: string) {
  const meal = await prisma.customMeal.findUnique({
    where: { id },
    include: {
      ...customMealInclude,
      mealHistories: { select: { userId: true } },
    },
  });
  if (!meal) {
    return null;
  }
  const hasOtherOwners = meal.mealHistories.some(function isOtherUser(history) {
    return history.userId !== userId;
  });
  const ownedByUser = meal.mealHistories.some(function isCurrentUser(history) {
    return history.userId === userId;
  });
  if (hasOtherOwners && !ownedByUser) {
    return null;
  }
  return meal;
}

export const customMealService = {
  list(userId: string) {
    return prisma.customMeal.findMany({
      where: {
        mealHistories: {
          some: { userId },
        },
      },
      include: customMealInclude,
      orderBy: [{ createdAt: 'desc' }, { id: 'asc' }],
    });
  },
  async get(userId: string, id: string) {
    return assertAccessibleByUser(userId, id);
  },
  async create(input: z.infer<typeof createCustomMeal>) {
    await resolveAndValidateIngredientLines(input.ingredients);
    return prisma.customMeal.create({
      data: {
        name: input.name,
        recipeIngredients: {
          create: input.ingredients.map(function toLine(item) {
            return {
              ingredientId: item.ingredientId,
              unitId: item.unitId,
              quantity: item.quantity,
            };
          }),
        },
      },
      include: customMealInclude,
    });
  },
  async update(userId: string, id: string, input: z.infer<typeof updateCustomMeal>) {
    const existing = await assertAccessibleByUser(userId, id);
    if (!existing) {
      throw new HttpError(404, 'Custom meal not found');
    }
    if (input.ingredients !== undefined) {
      await resolveAndValidateIngredientLines(input.ingredients);
    }

    return prisma.$transaction(async function updateCustomMealTx(tx) {
      if (input.ingredients !== undefined) {
        await tx.recipeIngredient.deleteMany({ where: { customMealId: id } });
      }
      return tx.customMeal.update({
        where: { id },
        data: {
          ...(input.name !== undefined ? { name: input.name } : {}),
          ...(input.ingredients !== undefined
            ? {
              recipeIngredients: {
                create: input.ingredients.map(function toLine(item) {
                  return {
                    ingredientId: item.ingredientId,
                    unitId: item.unitId,
                    quantity: item.quantity,
                  };
                }),
              },
            }
            : {}),
        },
        include: customMealInclude,
      });
    });
  },
  async remove(userId: string, id: string) {
    const existing = await assertAccessibleByUser(userId, id);
    if (!existing) {
      throw new HttpError(404, 'Custom meal not found');
    }
    return prisma.customMeal.delete({ where: { id } });
  },
};
