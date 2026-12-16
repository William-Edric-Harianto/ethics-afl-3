import { z } from 'zod';
import { unitSchema } from './common.validation';

export const addFridgeItem = z.object({
  ingredientId: z.uuid(),
  unit: unitSchema,
  quantity: z.number().positive().max(100000),
}).strict();

export const updateFridgeItem = z.object({
  quantity: z.number().positive().max(100000).optional(),
  unit: unitSchema.optional(),
}).strict().refine(function hasFields(input) {
  return Object.keys(input).length > 0;
}, 'At least one field is required');

export const subtractFridgeItem = z.object({
  amount: z.number().positive().max(100000),
}).strict();
