import { Ingredient, Unit } from '@prisma/client';
import { HttpError } from '../errors/http-error';
import { prisma } from '../prisma';
import { isUnitCompatibleWithIngredient } from './nutrition';

export interface IngredientLineSpec {
  ingredientId: string;
  unit: Unit;
  quantity: number;
}

export interface ResolvedIngredientLine extends IngredientLineSpec {
  ingredient: Ingredient;
}

export async function resolveAndValidateIngredientLines(
  items: IngredientLineSpec[],
): Promise<ResolvedIngredientLine[]> {
  const ingredientIds = Array.from(new Set(items.map(function getIngId(item) {
    return item.ingredientId;
  })));

  const ingredients = await prisma.ingredient.findMany({
    where: { id: { in: ingredientIds } },
  });

  const ingredientMap = new Map(ingredients.map(function toPair(item) {
    return [item.id, item] as const;
  }));

  const resolved: ResolvedIngredientLine[] = [];
  for (const item of items) {
    const ingredient = ingredientMap.get(item.ingredientId);
    if (!ingredient) {
      throw new HttpError(400, `Ingredient not found: ${item.ingredientId}`);
    }
    if (!isUnitCompatibleWithIngredient(ingredient, item.unit)) {
      throw new HttpError(400, `Unit "${item.unit}" is not compatible with ingredient "${ingredient.name}"`);
    }
    resolved.push({
      ingredientId: item.ingredientId,
      unit: item.unit,
      quantity: item.quantity,
      ingredient,
    });
  }

  return resolved;
}
