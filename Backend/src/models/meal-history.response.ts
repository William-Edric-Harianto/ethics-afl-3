import { MealHistory, MealSlot } from '@prisma/client';
import { MacroTargets, NutritionSummary } from '../utils/nutrition';
import { CustomMealResponse, CustomMealWithRelations, toCustomMealResponse } from './custom-meal.response';
import { MealSlotResponse, toMealSlotResponse } from './meal-slot.response';
import { RecipeResponse, RecipeWithRelations, toRecipeResponse } from './recipe.response';

export type MealHistoryWithRelations = MealHistory & {
  mealSlot: MealSlot;
  recipe: RecipeWithRelations | null;
  customMeal: CustomMealWithRelations | null;
};

export interface MealHistoryResponse {
  id: string;
  userId: string;
  eatenAt: Date;
  mealSlotId: string;
  mealSlot: MealSlotResponse;
  recipeId: string | null;
  customMealId: string | null;
  recipe: RecipeResponse | null;
  customMeal: CustomMealResponse | null;
  nutrition: NutritionSummary;
  createdAt: Date;
  updatedAt: Date;
}

export interface DailyNutritionPoint {
  date: string;
  calories: number;
  protein: number;
  carbs: number;
  fat: number;
  mealCount: number;
}

export interface MealHistorySummaryResponse {
  period: 'daily' | 'weekly' | 'monthly';
  startDate: string;
  endDate: string;
  daysCount: number;
  averageCalories: number;
  averageProtein: number;
  averageCarbs: number;
  averageFat: number;
  totalCalories: number;
  totalProtein: number;
  totalCarbs: number;
  totalFat: number;
  targets: MacroTargets;
  dailyBreakdown: DailyNutritionPoint[];
}

const zeroNutrition: NutritionSummary = {
  calories: 0,
  protein: 0,
  carbs: 0,
  fat: 0,
  estimatedPrice: 0,
  macroEnergyShare: { carbsPercent: 0, proteinPercent: 0, fatPercent: 0 },
};

export function toMealHistoryResponse(entry: MealHistoryWithRelations): MealHistoryResponse {
  const recipe = entry.recipe ? toRecipeResponse(entry.recipe) : null;
  const customMeal = entry.customMeal ? toCustomMealResponse(entry.customMeal) : null;
  const nutrition = recipe?.nutrition ?? customMeal?.nutrition ?? zeroNutrition;

  return {
    id: entry.id,
    userId: entry.userId,
    eatenAt: entry.eatenAt,
    mealSlotId: entry.mealSlotId,
    mealSlot: toMealSlotResponse(entry.mealSlot),
    recipeId: entry.recipeId,
    customMealId: entry.customMealId,
    recipe,
    customMeal,
    nutrition,
    createdAt: entry.createdAt,
    updatedAt: entry.updatedAt,
  };
}
