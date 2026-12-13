import { z } from 'zod';
import { usernameSchema } from './auth.validation';

export const updateUser = z.object({
  username: usernameSchema.optional(),
  password: z.string().min(6).optional(),
  budget: z.number().min(0).max(99999999.99).optional(),
}).strict().refine(function hasFields(input) {
  return Object.keys(input).length > 0;
}, 'At least one field is required');
