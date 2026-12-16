import { Unit } from '@prisma/client';
import { NutritionSummary } from '../utils/nutrition';

export interface CalculatorItemResponse {
  ingredientId: string;
  ingredientName: string;
  unit: Unit;
  quantity: number;
  calories: number;
  protein: number;
  carbs: number;
  fat: number;
  estimatedPrice: number;
}

export interface CalculatorResultResponse {
  name: string;
  portionScaling: number;
  items: CalculatorItemResponse[];
  nutrition: NutritionSummary;
}
