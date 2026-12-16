import { FridgeItem, Ingredient, Unit } from '@prisma/client';
import { calculateLineNutrition } from '../utils/nutrition';
import { roundTwo } from '../utils/params';
import { IngredientResponse, toIngredientResponse } from './ingredient.response';

export type FridgeItemWithRelations = FridgeItem & {
  ingredient: Ingredient;
};

export interface FridgeEntryResponse {
  id: string;
  userId: string;
  quantity: number;
  unit: Unit;
  ingredientId: string;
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

export function toFridgeEntryResponse(fridgeItem: FridgeItemWithRelations): FridgeEntryResponse {
  const computed = calculateLineNutrition(
    fridgeItem.ingredient,
    fridgeItem.unit,
    fridgeItem.quantity,
  );
  return {
    id: fridgeItem.id,
    userId: fridgeItem.userId,
    quantity: fridgeItem.quantity,
    unit: fridgeItem.unit,
    ingredientId: fridgeItem.ingredientId,
    ingredient: toIngredientResponse(fridgeItem.ingredient),
    estimatedPrice: computed.estimatedPrice,
    createdAt: fridgeItem.createdAt,
    updatedAt: fridgeItem.updatedAt,
  };
}

export function toFridgeListResponse(entries: FridgeItemWithRelations[]): FridgeListResponse {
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
