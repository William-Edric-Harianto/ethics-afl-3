import type { z } from 'zod';
import { HttpError } from '../errors/http-error';
import { FridgeAvailabilityMap, fridgeStockKey } from '../models/meal-plan.response';
import { prisma } from '../prisma';
import { isUnitCompatibleWithIngredient } from '../utils/nutrition';
import { roundOne } from '../utils/params';
import type { addFridgeItem, updateFridgeItem } from '../validations/fridge.validation';

const fridgeItemInclude = {
  ingredient: true,
} as const;

export const fridgeService = {
  list(userId: string, search?: string) {
    const trimmed = search?.trim();
    return prisma.fridgeItem.findMany({
      where: {
        userId,
        ...(trimmed
          ? {
            ingredient: {
              name: { contains: trimmed, mode: 'insensitive' },
            },
          }
          : {}),
      },
      include: fridgeItemInclude,
      orderBy: [{ createdAt: 'asc' }, { id: 'asc' }],
    });
  },
  get(userId: string, id: string) {
    return prisma.fridgeItem.findFirst({
      where: { id, userId },
      include: fridgeItemInclude,
    });
  },
  async getAvailabilityMap(userId: string): Promise<FridgeAvailabilityMap> {
    const entries = await prisma.fridgeItem.findMany({
      where: { userId },
    });
    const map: FridgeAvailabilityMap = new Map();
    for (const entry of entries) {
      const key = fridgeStockKey(entry.ingredientId, entry.unit);
      map.set(key, (map.get(key) ?? 0) + entry.quantity);
    }
    return map;
  },
  async add(userId: string, input: z.infer<typeof addFridgeItem>) {
    const ingredient = await prisma.ingredient.findUnique({ where: { id: input.ingredientId } });
    if (!ingredient) {
      throw new HttpError(400, 'Ingredient not found');
    }
    if (!isUnitCompatibleWithIngredient(ingredient, input.unit)) {
      throw new HttpError(400, `Unit "${input.unit}" is not compatible with ingredient "${ingredient.name}"`);
    }

    return prisma.$transaction(async function addOrMerge(tx) {
      const existing = await tx.fridgeItem.findFirst({
        where: {
          userId,
          ingredientId: input.ingredientId,
          unit: input.unit,
        },
        include: fridgeItemInclude,
      });

      if (existing) {
        const nextQty = roundOne(existing.quantity + input.quantity);
        return tx.fridgeItem.update({
          where: { id: existing.id },
          data: { quantity: nextQty },
          include: fridgeItemInclude,
        });
      }

      return tx.fridgeItem.create({
        data: {
          userId,
          ingredientId: input.ingredientId,
          unit: input.unit,
          quantity: input.quantity,
        },
        include: fridgeItemInclude,
      });
    });
  },
  async update(userId: string, id: string, input: z.infer<typeof updateFridgeItem>) {
    const existing = await prisma.fridgeItem.findFirst({
      where: { id, userId },
      include: fridgeItemInclude,
    });
    if (!existing) {
      throw new HttpError(404, 'Fridge item not found');
    }

    if (input.unit !== undefined && !isUnitCompatibleWithIngredient(existing.ingredient, input.unit)) {
      throw new HttpError(400, `Unit "${input.unit}" is not compatible with ingredient "${existing.ingredient.name}"`);
    }

    return prisma.fridgeItem.update({
      where: { id: existing.id },
      data: {
        ...(input.quantity !== undefined ? { quantity: input.quantity } : {}),
        ...(input.unit !== undefined ? { unit: input.unit } : {}),
      },
      include: fridgeItemInclude,
    });
  },
  async subtract(userId: string, id: string, amount: number) {
    const existing = await prisma.fridgeItem.findFirst({
      where: { id, userId },
      include: fridgeItemInclude,
    });
    if (!existing) {
      throw new HttpError(404, 'Fridge item not found');
    }
    if (amount > existing.quantity) {
      throw new HttpError(400, 'Subtraction amount exceeds available quantity');
    }

    const remaining = roundOne(existing.quantity - amount);
    if (remaining <= 0) {
      await prisma.fridgeItem.delete({ where: { id: existing.id } });
      return null;
    }

    return prisma.fridgeItem.update({
      where: { id: existing.id },
      data: { quantity: remaining },
      include: fridgeItemInclude,
    });
  },
  async remove(userId: string, id: string) {
    const existing = await prisma.fridgeItem.findFirst({ where: { id, userId } });
    if (!existing) {
      throw new HttpError(404, 'Fridge item not found');
    }
    await prisma.fridgeItem.delete({ where: { id: existing.id } });
  },
  async clearAll(userId: string) {
    await prisma.fridgeItem.deleteMany({ where: { userId } });
  },
};
