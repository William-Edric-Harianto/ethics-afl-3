import { Fridge, FridgeItem, Ingredient, Unit } from '@prisma/client';
import { calculateLineNutrition } from '../utils/nutrition';
import { roundTwo } from '../utils/params';
import { IngredientResponse, toIngredientResponse } from './ingredient.response';
import { toUnitResponse, UnitResponse } from './unit.response';

export type FridgeWithRelations = Fridge & {
  fridgeItem: FridgeItem & {
    ingredient: Ingredient;
    unit: Unit;
  };
};

export interface FridgeEntryResponse {
  id: string;
  fridgeItemId: string;
  userId: string;
  quantity: number;
  unitId: string;
  ingredientId: string;
  unit: UnitResponse;
  ingredient: IngredientResponse;
  estimatedPrice: number;
  createdAt: Date;
  updatedAt: Date;
}

export interface FridgeListResponse {
  items: FridgeEntryResponse[];
  totalItems: number;
  totalEstimatedValue: number;
}

export function toFridgeEntryResponse(fridge: FridgeWithRelations): FridgeEntryResponse {
  const { fridgeItem } = fridge;
  const computed = calculateLineNutrition(
    fridgeItem.ingredient,
    fridgeItem.unit.name,
    fridgeItem.quantity,
  );
  return {
    id: fridge.id,
    fridgeItemId: fridge.fridgeItemId,
    userId: fridge.userId,
    quantity: fridgeItem.quantity,
    unitId: fridgeItem.unitId,
    ingredientId: fridgeItem.ingredientId,
    unit: toUnitResponse(fridgeItem.unit),
    ingredient: toIngredientResponse(fridgeItem.ingredient),
    estimatedPrice: computed.estimatedPrice,
    createdAt: fridge.createdAt,
    updatedAt: fridge.updatedAt,
  };
}

export function toFridgeListResponse(entries: FridgeWithRelations[]): FridgeListResponse {
  const items = entries.map(toFridgeEntryResponse);
  const totalEstimatedValue = roundTwo(
    items.reduce(function sumPrice(acc, item) {
      return acc + item.estimatedPrice;
    }, 0),
  );
  return {
    items,
    totalItems: items.length,
    totalEstimatedValue,
  };
}
