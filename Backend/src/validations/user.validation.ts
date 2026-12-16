import { z } from 'zod';
import { usernameSchema } from './auth.validation';
import { bigIntAmount, birthdaySchema, sexSchema } from './common.validation';

export const updateUser = z.object({
  username: usernameSchema.optional(),
  password: z.string().min(6).optional(),
  budget: bigIntAmount.optional(),
  birthday: birthdaySchema.optional(),
  sex: sexSchema.optional(),
}).strict().refine(function hasFields(input) {
  return Object.keys(input).length > 0;
}, 'At least one field is required');
