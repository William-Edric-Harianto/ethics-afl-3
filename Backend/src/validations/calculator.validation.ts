import { z } from 'zod';
import { ingredientLineInput } from './common.validation';

export const calculateRecipeInput = z.object({
  recipeId: z.uuid(),
  portionScaling: z.number().positive().max(100).optional(),
  targetQuantity: z.number().positive().max(10000).optional(),
}).strict().refine(function notBothScalingModes(input) {
  return !(input.portionScaling !== undefined && input.targetQuantity !== undefined);
}, 'Provide either portionScaling or targetQuantity, not both');

export const calculateCustomInput = z.object({
  name: z.string().trim().min(1).max(150).optional(),
  items: z.array(ingredientLineInput).min(1),
}).strict();
