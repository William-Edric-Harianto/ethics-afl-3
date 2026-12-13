import { z } from 'zod';
import { ingredientLineInput } from './common.validation';

export const createCustomMeal = z.object({
  name: z.string().trim().min(1).max(150),
  ingredients: z.array(ingredientLineInput).min(1),
}).strict();

export const updateCustomMeal = z.object({
  name: z.string().trim().min(1).max(150).optional(),
  ingredients: z.array(ingredientLineInput).min(1).optional(),
}).strict().refine(function hasFields(input) {
  return Object.keys(input).length > 0;
}, 'At least one field is required');
