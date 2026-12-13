import { Ingredient } from '@prisma/client';
import { decimalToNumber } from '../utils/params';

export interface IngredientResponse {
  id: string;
  name: string;
  price: number;
  protein: number;
  calorie: number;
  fat: number;
  carbs: number;
  grams: number;
  milliliters: number;
  imagePath: string | null;
  createdAt: Date;
  updatedAt: Date;
}

export function toIngredientResponse(ingredient: Ingredient): IngredientResponse {
  return {
    id: ingredient.id,
    name: ingredient.name,
    price: decimalToNumber(ingredient.price),
    protein: ingredient.protein,
    calorie: ingredient.calorie,
    fat: ingredient.fat,
    carbs: ingredient.carbs,
    grams: ingredient.grams,
    milliliters: ingredient.milliliters,
    imagePath: ingredient.imagePath,
    createdAt: ingredient.createdAt,
    updatedAt: ingredient.updatedAt,
  };
}
