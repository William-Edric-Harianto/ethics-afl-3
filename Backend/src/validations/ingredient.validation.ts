import { z } from 'zod';
import { bigIntAmount } from './common.validation';

const ingredientBase = z.object({
  name: z.string().trim().min(1).max(150),
  price: bigIntAmount,
  protein: z.number().min(0).max(10000),
  calorie: z.number().min(0).max(100000),
  fat: z.number().min(0).max(10000),
  carbs: z.number().min(0).max(10000),
  grams: z.number().min(0).max(100000).optional(),
  milliliters: z.number().min(0).max(100000).optional(),
  imagePath: z.string().trim().min(1).max(500).nullable().optional(),
}).strict();

export const createIngredient = ingredientBase.refine(function hasBaseAmount(input) {
  return (input.grams ?? 0) > 0 || (input.milliliters ?? 0) > 0;
}, 'Either grams or milliliters must be greater than 0');

export const updateIngredient = ingredientBase.partial().refine(function hasFields(input) {
  return Object.keys(input).length > 0;
}, 'At least one field is required');
