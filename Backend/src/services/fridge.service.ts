import type { z } from 'zod';
import { HttpError } from '../errors/http-error';
import { FridgeAvailabilityMap, fridgeStockKey } from '../models/meal-plan.response';
import { prisma } from '../prisma';
import { isUnitCompatibleWithIngredient } from '../utils/nutrition';
import { roundOne } from '../utils/params';
import type { addFridgeItem, updateFridgeItem } from '../validations/fridge.validation';

const fridgeInclude = {
  fridgeItem: {
    include: {
      ingredient: true,
      unit: true,
    },
  },
} as const;

export const fridgeService = {
  list(userId: string, search?: string) {
    const trimmed = search?.trim();
    return prisma.fridge.findMany({
      where: {
        userId,
        ...(trimmed
          ? {
            fridgeItem: {
              ingredient: {
                name: { contains: trimmed, mode: 'insensitive' },
              },
            },
          }
          : {}),
      },
      include: fridgeInclude,
      orderBy: [{ createdAt: 'asc' }, { id: 'asc' }],
    });
  },
  get(userId: string, id: string) {
    return prisma.fridge.findFirst({
      where: { id, userId },
      include: fridgeInclude,
    });
  },
  async getAvailabilityMap(userId: string): Promise<FridgeAvailabilityMap> {
    const entries = await prisma.fridge.findMany({
      where: { userId },
      include: { fridgeItem: true },
    });
    const map: FridgeAvailabilityMap = new Map();
    for (const entry of entries) {
      const key = fridgeStockKey(entry.fridgeItem.ingredientId, entry.fridgeItem.unitId);
      map.set(key, (map.get(key) ?? 0) + entry.fridgeItem.quantity);
    }
    return map;
  },
  async add(userId: string, input: z.infer<typeof addFridgeItem>) {
    const [ingredient, unit] = await Promise.all([
      prisma.ingredient.findUnique({ where: { id: input.ingredientId } }),
      prisma.unit.findUnique({ where: { id: input.unitId } }),
    ]);
    if (!ingredient) {
      throw new HttpError(400, 'Ingredient not found');
    }
    if (!unit) {
      throw new HttpError(400, 'Unit not found');
    }
    if (!isUnitCompatibleWithIngredient(ingredient, unit.name)) {
      throw new HttpError(400, `Unit "${unit.name}" is not compatible with ingredient "${ingredient.name}"`);
    }

    return prisma.$transaction(async function addOrMerge(tx) {
      const existing = await tx.fridge.findFirst({
        where: {
          userId,
          fridgeItem: {
            ingredientId: input.ingredientId,
            unitId: input.unitId,
          },
        },
        include: fridgeInclude,
      });

      if (existing) {
        const nextQty = roundOne(existing.fridgeItem.quantity + input.quantity);
        await tx.fridgeItem.update({
          where: { id: existing.fridgeItemId },
          data: { quantity: nextQty },
        });
        return tx.fridge.findUniqueOrThrow({
          where: { id: existing.id },
          include: fridgeInclude,
        });
      }

      const createdItem = await tx.fridgeItem.create({
        data: {
          ingredientId: input.ingredientId,
          unitId: input.unitId,
          quantity: input.quantity,
        },
      });
      return tx.fridge.create({
        data: {
          userId,
          fridgeItemId: createdItem.id,
        },
        include: fridgeInclude,
      });
    });
  },
  async update(userId: string, id: string, input: z.infer<typeof updateFridgeItem>) {
    const existing = await prisma.fridge.findFirst({
      where: { id, userId },
      include: fridgeInclude,
    });
    if (!existing) {
      throw new HttpError(404, 'Fridge item not found');
    }

    if (input.unitId !== undefined) {
      const unit = await prisma.unit.findUnique({ where: { id: input.unitId } });
      if (!unit) {
        throw new HttpError(400, 'Unit not found');
      }
      if (!isUnitCompatibleWithIngredient(existing.fridgeItem.ingredient, unit.name)) {
        throw new HttpError(400, `Unit "${unit.name}" is not compatible with ingredient "${existing.fridgeItem.ingredient.name}"`);
      }
    }

    await prisma.fridgeItem.update({
      where: { id: existing.fridgeItemId },
      data: {
        ...(input.quantity !== undefined ? { quantity: input.quantity } : {}),
        ...(input.unitId !== undefined ? { unitId: input.unitId } : {}),
      },
    });

    return prisma.fridge.findUniqueOrThrow({
      where: { id: existing.id },
      include: fridgeInclude,
    });
  },
  async subtract(userId: string, id: string, amount: number) {
    const existing = await prisma.fridge.findFirst({
      where: { id, userId },
      include: fridgeInclude,
    });
    if (!existing) {
      throw new HttpError(404, 'Fridge item not found');
    }
    if (amount > existing.fridgeItem.quantity) {
      throw new HttpError(400, 'Subtraction amount exceeds available quantity');
    }

    const remaining = roundOne(existing.fridgeItem.quantity - amount);
    if (remaining <= 0) {
      await prisma.$transaction(async function removeDepleted(tx) {
        await tx.fridge.delete({ where: { id: existing.id } });
        const otherLinks = await tx.fridge.count({ where: { fridgeItemId: existing.fridgeItemId } });
        if (otherLinks === 0) {
          await tx.fridgeItem.delete({ where: { id: existing.fridgeItemId } });
        }
      });
      return null;
    }

    await prisma.fridgeItem.update({
      where: { id: existing.fridgeItemId },
      data: { quantity: remaining },
    });
    return prisma.fridge.findUniqueOrThrow({
      where: { id: existing.id },
      include: fridgeInclude,
    });
  },
  async remove(userId: string, id: string) {
    const existing = await prisma.fridge.findFirst({ where: { id, userId } });
    if (!existing) {
      throw new HttpError(404, 'Fridge item not found');
    }
    await prisma.$transaction(async function deleteEntry(tx) {
      await tx.fridge.delete({ where: { id: existing.id } });
      const otherLinks = await tx.fridge.count({ where: { fridgeItemId: existing.fridgeItemId } });
      if (otherLinks === 0) {
        await tx.fridgeItem.delete({ where: { id: existing.fridgeItemId } });
      }
    });
  },
  async clearAll(userId: string) {
    await prisma.$transaction(async function clearUserFridge(tx) {
      const links = await tx.fridge.findMany({
        where: { userId },
        select: { fridgeItemId: true },
      });
      const itemIds = links.map(function getItemId(link) {
        return link.fridgeItemId;
      });
      await tx.fridge.deleteMany({ where: { userId } });
      if (itemIds.length > 0) {
        const stillReferenced = await tx.fridge.findMany({
          where: { fridgeItemId: { in: itemIds } },
          select: { fridgeItemId: true },
        });
        const referencedSet = new Set(stillReferenced.map(function getRefId(link) {
          return link.fridgeItemId;
        }));
        const orphaned = itemIds.filter(function isOrphaned(itemId) {
          return !referencedSet.has(itemId);
        });
        if (orphaned.length > 0) {
          await tx.fridgeItem.deleteMany({ where: { id: { in: orphaned } } });
        }
      }
    });
  },
};
