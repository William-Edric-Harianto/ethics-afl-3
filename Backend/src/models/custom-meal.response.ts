import { CustomMeal } from '@prisma/client';
import { NutritionSummary, summarizeLines } from '../utils/nutrition';
import {
  RecipeIngredientResponse,
  RecipeIngredientWithRelations,
  toRecipeIngredientResponse,
} from './recipe.response';

export type CustomMealWithRelations = CustomMeal & {
  recipeIngredients: RecipeIngredientWithRelations[];
};

export interface CustomMealResponse {
  id: string;
  name: string;
  ingredients: RecipeIngredientResponse[];
  nutrition: NutritionSummary;
  createdAt: Date;
  updatedAt: Date;
}

export function toCustomMealResponse(meal: CustomMealWithRelations): CustomMealResponse {
  return {
    id: meal.id,
    name: meal.name,
    ingredients: meal.recipeIngredients.map(function mapLine(line) {
      return toRecipeIngredientResponse(line, 1);
    }),
    nutrition: summarizeLines(meal.recipeIngredients, 1),
    createdAt: meal.createdAt,
    updatedAt: meal.updatedAt,
  };
}
