import type { z } from 'zod';
import { HttpError } from '../errors/http-error';
import { CalculatorResultResponse } from '../models/calculator.response';
import { prisma } from '../prisma';
import { resolveAndValidateIngredientLines } from '../utils/ingredient-lines';
import { calculateLineNutrition, summarizeLines } from '../utils/nutrition';
import { roundOne } from '../utils/params';
import type { calculateCustomInput, calculateRecipeInput } from '../validations/calculator.validation';
import { recipeInclude } from './recipe.service';

export const calculatorService = {
  async calculateRecipe(input: z.infer<typeof calculateRecipeInput>): Promise<CalculatorResultResponse> {
    const recipe = await prisma.recipe.findUnique({
      where: { id: input.recipeId },
      include: recipeInclude,
    });
    if (!recipe) {
      throw new HttpError(404, 'Recipe not found');
    }

    let portionScaling = input.portionScaling ?? 1;
    if (input.targetQuantity !== undefined) {
      const baseTotal = recipe.recipeIngredients.reduce(function sumQty(acc, line) {
        return acc + line.quantity;
      }, 0);
      if (baseTotal <= 0) {
        throw new HttpError(400, 'Recipe has no base ingredient quantities to scale');
      }
      portionScaling = input.targetQuantity / baseTotal;
    }

    const items = recipe.recipeIngredients.map(function computeItem(line) {
      const scaledQty = roundOne(line.quantity * portionScaling);
      const computed = calculateLineNutrition(line.ingredient, line.unit.name, scaledQty);
      return {
        ingredientId: line.ingredientId,
        ingredientName: line.ingredient.name,
        unitId: line.unitId,
        unitName: line.unit.name,
        quantity: scaledQty,
        ...computed,
      };
    });

    return {
      name: recipe.name,
      portionScaling: Math.round(portionScaling * 1000) / 1000,
      items,
      nutrition: summarizeLines(recipe.recipeIngredients, portionScaling),
    };
  },
  async calculateCustom(input: z.infer<typeof calculateCustomInput>): Promise<CalculatorResultResponse> {
    const resolved = await resolveAndValidateIngredientLines(input.items);
    const items = resolved.map(function computeItem(line) {
      const computed = calculateLineNutrition(line.ingredient, line.unit.name, line.quantity);
      return {
        ingredientId: line.ingredientId,
        ingredientName: line.ingredient.name,
        unitId: line.unitId,
        unitName: line.unit.name,
        quantity: line.quantity,
        ...computed,
      };
    });

    return {
      name: input.name ?? `Racikan Bahan (${resolved.length} item)`,
      portionScaling: 1,
      items,
      nutrition: summarizeLines(resolved, 1),
    };
  },
};
