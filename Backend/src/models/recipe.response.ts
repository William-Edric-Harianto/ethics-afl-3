import { Ingredient, Recipe, RecipeIngredient, Unit } from '@prisma/client';
import { calculateLineNutrition, NutritionSummary, summarizeLines } from '../utils/nutrition';
import { roundOne } from '../utils/params';
import { IngredientResponse, toIngredientResponse } from './ingredient.response';
import { toUnitResponse, UnitResponse } from './unit.response';

export type RecipeIngredientWithRelations = RecipeIngredient & {
  ingredient: Ingredient;
  unit: Unit;
};

export type RecipeWithRelations = Recipe & {
  recipeIngredients: RecipeIngredientWithRelations[];
};

export interface RecipeIngredientResponse {
  id: string;
  quantity: number;
  unitId: string;
  ingredientId: string;
  unit: UnitResponse;
  ingredient: IngredientResponse;
  calories: number;
  protein: number;
  carbs: number;
  fat: number;
  estimatedPrice: number;
}

export interface RecipeResponse {
  id: string;
  name: string;
  imagePath: string | null;
  ingredients: RecipeIngredientResponse[];
  nutrition: NutritionSummary;
  createdAt: Date;
  updatedAt: Date;
}

export function toRecipeIngredientResponse(
  line: RecipeIngredientWithRelations,
  portionScaling = 1,
): RecipeIngredientResponse {
  const scaledQty = roundOne(line.quantity * portionScaling);
  const computed = calculateLineNutrition(line.ingredient, line.unit.name, scaledQty);
  return {
    id: line.id,
    quantity: scaledQty,
    unitId: line.unitId,
    ingredientId: line.ingredientId,
    unit: toUnitResponse(line.unit),
    ingredient: toIngredientResponse(line.ingredient),
    calories: computed.calories,
    protein: computed.protein,
    carbs: computed.carbs,
    fat: computed.fat,
    estimatedPrice: computed.estimatedPrice,
  };
}

export function toRecipeResponse(recipe: RecipeWithRelations, portionScaling = 1): RecipeResponse {
  return {
    id: recipe.id,
    name: recipe.name,
    imagePath: recipe.imagePath,
    ingredients: recipe.recipeIngredients.map(function mapLine(line) {
      return toRecipeIngredientResponse(line, portionScaling);
    }),
    nutrition: summarizeLines(recipe.recipeIngredients, portionScaling),
    createdAt: recipe.createdAt,
    updatedAt: recipe.updatedAt,
  };
}
