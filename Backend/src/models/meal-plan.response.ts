import { MealPlan, MealSlot, PlannedMeal } from '@prisma/client';
import { NutritionSummary, summarizeLines } from '../utils/nutrition';
import { formatDateOnlyUtc, roundOne, roundTwo } from '../utils/params';
import { MealSlotResponse, toMealSlotResponse } from './meal-slot.response';
import { RecipeResponse, RecipeWithRelations, toRecipeResponse } from './recipe.response';

export type PlannedMealWithRelations = PlannedMeal & {
  recipe: RecipeWithRelations;
  mealSlot: MealSlot;
};

export type MealPlanWithRelations = MealPlan & {
  plannedMeals: PlannedMealWithRelations[];
};

export interface MissingIngredientResponse {
  ingredientId: string;
  ingredientName: string;
  unitId: string;
  unitName: string;
  requiredQuantity: number;
  availableQuantity: number;
  missingQuantity: number;
}

export interface PlannedMealResponse {
  id: string;
  mealPlanId: string;
  recipeId: string;
  mealSlotId: string;
  date: string;
  portionScaling: number;
  isEaten: boolean;
  mealSlot: MealSlotResponse;
  recipe: RecipeResponse;
  nutrition: NutritionSummary;
  missingIngredients: MissingIngredientResponse[];
  createdAt: Date;
  updatedAt: Date;
}

export interface MealPlanResponse {
  id: string;
  userId: string;
  plannedMeals: PlannedMealResponse[];
  totalCalories: number;
  totalEstimatedPrice: number;
  createdAt: Date;
  updatedAt: Date;
}

export type FridgeAvailabilityMap = Map<string, number>;

export function fridgeStockKey(ingredientId: string, unitId: string): string {
  return `${ingredientId}:${unitId}`;
}

export function findMissingIngredients(
  recipe: RecipeWithRelations,
  portionScaling: number,
  availability: FridgeAvailabilityMap,
): MissingIngredientResponse[] {
  const missing: MissingIngredientResponse[] = [];
  for (const line of recipe.recipeIngredients) {
    const required = roundOne(line.quantity * portionScaling);
    const available = roundOne(availability.get(fridgeStockKey(line.ingredientId, line.unitId)) ?? 0);
    if (available < required) {
      missing.push({
        ingredientId: line.ingredientId,
        ingredientName: line.ingredient.name,
        unitId: line.unitId,
        unitName: line.unit.name,
        requiredQuantity: required,
        availableQuantity: available,
        missingQuantity: roundOne(required - available),
      });
    }
  }
  return missing;
}

export function toPlannedMealResponse(
  meal: PlannedMealWithRelations,
  availability: FridgeAvailabilityMap,
): PlannedMealResponse {
  const recipe = toRecipeResponse(meal.recipe, meal.portionScaling);
  const nutrition = summarizeLines(meal.recipe.recipeIngredients, meal.portionScaling);
  return {
    id: meal.id,
    mealPlanId: meal.mealPlanId,
    recipeId: meal.recipeId,
    mealSlotId: meal.mealSlotId,
    date: formatDateOnlyUtc(meal.date),
    portionScaling: meal.portionScaling,
    isEaten: meal.isEaten,
    mealSlot: toMealSlotResponse(meal.mealSlot),
    recipe,
    nutrition,
    missingIngredients: findMissingIngredients(meal.recipe, meal.portionScaling, availability),
    createdAt: meal.createdAt,
    updatedAt: meal.updatedAt,
  };
}

export function toMealPlanResponse(
  plan: MealPlanWithRelations,
  availability: FridgeAvailabilityMap = new Map(),
): MealPlanResponse {
  const plannedMeals = plan.plannedMeals.map(function mapPlanned(meal) {
    return toPlannedMealResponse(meal, availability);
  });
  const totalCalories = plannedMeals.reduce(function sumCalories(acc, item) {
    return acc + item.nutrition.calories;
  }, 0);
  const totalEstimatedPrice = roundTwo(
    plannedMeals.reduce(function sumPrice(acc, item) {
      return acc + item.nutrition.estimatedPrice;
    }, 0),
  );
  return {
    id: plan.id,
    userId: plan.userId,
    plannedMeals,
    totalCalories,
    totalEstimatedPrice,
    createdAt: plan.createdAt,
    updatedAt: plan.updatedAt,
  };
}
