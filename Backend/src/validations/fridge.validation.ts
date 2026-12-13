import { z } from 'zod';

export const addFridgeItem = z.object({
  ingredientId: z.uuid(),
  unitId: z.uuid(),
  quantity: z.number().positive().max(100000),
}).strict();

export const updateFridgeItem = z.object({
  quantity: z.number().positive().max(100000).optional(),
  unitId: z.uuid().optional(),
}).strict().refine(function hasFields(input) {
  return Object.keys(input).length > 0;
}, 'At least one field is required');

export const subtractFridgeItem = z.object({
  amount: z.number().positive().max(100000),
}).strict();
