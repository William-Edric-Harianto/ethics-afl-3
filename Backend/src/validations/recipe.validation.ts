import { z } from 'zod';
import { ingredientLineInput } from './common.validation';

export const createRecipe = z.object({
  name: z.string().trim().min(1).max(150),
  imagePath: z.string().trim().min(1).max(500).nullable().optional(),
  ingredients: z.array(ingredientLineInput).min(1),
}).strict();

export const updateRecipe = z.object({
  name: z.string().trim().min(1).max(150).optional(),
  imagePath: z.string().trim().min(1).max(500).nullable().optional(),
  ingredients: z.array(ingredientLineInput).min(1).optional(),
}).strict().refine(function hasFields(input) {
  return Object.keys(input).length > 0;
}, 'At least one field is required');
