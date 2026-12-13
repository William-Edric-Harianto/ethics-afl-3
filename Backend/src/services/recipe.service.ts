import { Prisma } from '@prisma/client';
import type { z } from 'zod';
import { HttpError } from '../errors/http-error';
import { prisma } from '../prisma';
import { resolveAndValidateIngredientLines } from '../utils/ingredient-lines';
import type { createRecipe, updateRecipe } from '../validations/recipe.validation';

export const recipeInclude = {
  recipeIngredients: {
    include: {
      ingredient: true,
      unit: true,
    },
    orderBy: [{ createdAt: 'asc' as const }, { id: 'asc' as const }],
  },
} satisfies Prisma.RecipeInclude;

export const recipeService = {
  list(search?: string) {
    const trimmed = search?.trim();
    return prisma.recipe.findMany({
      where: trimmed ? { name: { contains: trimmed, mode: 'insensitive' } } : undefined,
      include: recipeInclude,
      orderBy: [{ name: 'asc' }, { id: 'asc' }],
    });
  },
  get(id: string) {
    return prisma.recipe.findUnique({
      where: { id },
      include: recipeInclude,
    });
  },
  async create(input: z.infer<typeof createRecipe>) {
    await resolveAndValidateIngredientLines(input.ingredients);
    return prisma.recipe.create({
      data: {
        name: input.name,
        imagePath: input.imagePath ?? null,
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
      include: recipeInclude,
    });
  },
  async update(id: string, input: z.infer<typeof updateRecipe>) {
    const existing = await prisma.recipe.findUnique({ where: { id } });
    if (!existing) {
      throw new HttpError(404, 'Recipe not found');
    }
    if (input.ingredients !== undefined) {
      await resolveAndValidateIngredientLines(input.ingredients);
    }

    return prisma.$transaction(async function updateRecipeTx(tx) {
      if (input.ingredients !== undefined) {
        await tx.recipeIngredient.deleteMany({ where: { recipeId: id } });
      }
      return tx.recipe.update({
        where: { id },
        data: {
          ...(input.name !== undefined ? { name: input.name } : {}),
          ...(input.imagePath !== undefined ? { imagePath: input.imagePath } : {}),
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
        include: recipeInclude,
      });
    });
  },
  remove(id: string) {
    return prisma.recipe.delete({ where: { id } });
  },
};
