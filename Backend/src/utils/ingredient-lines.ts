import { Ingredient, Unit } from '@prisma/client';
import { HttpError } from '../errors/http-error';
import { prisma } from '../prisma';
import { isUnitCompatibleWithIngredient } from './nutrition';

export interface IngredientLineSpec {
  ingredientId: string;
  unitId: string;
  quantity: number;
}

export interface ResolvedIngredientLine extends IngredientLineSpec {
  ingredient: Ingredient;
  unit: Unit;
}

export async function resolveAndValidateIngredientLines(
  items: IngredientLineSpec[],
): Promise<ResolvedIngredientLine[]> {
  const ingredientIds = Array.from(new Set(items.map(function getIngId(item) {
    return item.ingredientId;
  })));
  const unitIds = Array.from(new Set(items.map(function getUnitId(item) {
    return item.unitId;
  })));

  const [ingredients, units] = await Promise.all([
    prisma.ingredient.findMany({ where: { id: { in: ingredientIds } } }),
    prisma.unit.findMany({ where: { id: { in: unitIds } } }),
  ]);

  const ingredientMap = new Map(ingredients.map(function toPair(item) {
    return [item.id, item] as const;
  }));
  const unitMap = new Map(units.map(function toPair(item) {
    return [item.id, item] as const;
  }));

  const resolved: ResolvedIngredientLine[] = [];
  for (const item of items) {
    const ingredient = ingredientMap.get(item.ingredientId);
    if (!ingredient) {
      throw new HttpError(400, `Ingredient not found: ${item.ingredientId}`);
    }
    const unit = unitMap.get(item.unitId);
    if (!unit) {
      throw new HttpError(400, `Unit not found: ${item.unitId}`);
    }
    if (!isUnitCompatibleWithIngredient(ingredient, unit.name)) {
      throw new HttpError(400, `Unit "${unit.name}" is not compatible with ingredient "${ingredient.name}"`);
    }
    resolved.push({
      ingredientId: item.ingredientId,
      unitId: item.unitId,
      quantity: item.quantity,
      ingredient,
      unit,
    });
  }

  return resolved;
}
