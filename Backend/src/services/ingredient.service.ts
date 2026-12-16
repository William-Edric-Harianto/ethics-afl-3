import { Prisma } from '@prisma/client';
import type { z } from 'zod';
import { HttpError } from '../errors/http-error';
import { prisma } from '../prisma';
import type { createIngredient, updateIngredient } from '../validations/ingredient.validation';

export const ingredientService = {
  list(search?: string) {
    const trimmed = search?.trim();
    return prisma.ingredient.findMany({
      where: trimmed ? { name: { contains: trimmed, mode: 'insensitive' } } : undefined,
      orderBy: [{ name: 'asc' }, { id: 'asc' }],
    });
  },
  get(id: string) {
    return prisma.ingredient.findUnique({ where: { id } });
  },
  create(data: z.infer<typeof createIngredient>) {
    return prisma.ingredient.create({
      data: {
        name: data.name,
        price: BigInt(data.price),
        protein: data.protein,
        calorie: data.calorie,
        fat: data.fat,
        carbs: data.carbs,
        grams: data.grams ?? 0,
        milliliters: data.milliliters ?? 0,
        imagePath: data.imagePath ?? null,
      },
    });
  },
  async update(id: string, data: z.infer<typeof updateIngredient>) {
    const existing = await prisma.ingredient.findUnique({ where: { id } });
    if (!existing) {
      throw new HttpError(404, 'Ingredient not found');
    }
    const nextGrams = data.grams ?? existing.grams;
    const nextMl = data.milliliters ?? existing.milliliters;
    if (nextGrams <= 0 && nextMl <= 0) {
      throw new HttpError(400, 'Either grams or milliliters must be greater than 0');
    }
    const updateData: Prisma.IngredientUpdateInput = {
      ...(data.name !== undefined ? { name: data.name } : {}),
      ...(data.price !== undefined ? { price: BigInt(data.price) } : {}),
      ...(data.protein !== undefined ? { protein: data.protein } : {}),
      ...(data.calorie !== undefined ? { calorie: data.calorie } : {}),
      ...(data.fat !== undefined ? { fat: data.fat } : {}),
      ...(data.carbs !== undefined ? { carbs: data.carbs } : {}),
      ...(data.grams !== undefined ? { grams: data.grams } : {}),
      ...(data.milliliters !== undefined ? { milliliters: data.milliliters } : {}),
      ...(data.imagePath !== undefined ? { imagePath: data.imagePath } : {}),
    };
    return prisma.ingredient.update({
      where: { id },
      data: updateData,
    });
  },
  remove(id: string) {
    return prisma.ingredient.delete({ where: { id } });
  },
};
