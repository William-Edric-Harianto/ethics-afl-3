import { z } from 'zod';
import { bigIntAmount, birthdaySchema, sexSchema } from './common.validation';

export const usernameSchema = z
  .string()
  .trim()
  .min(3)
  .max(50)
  .regex(/^[a-zA-Z0-9_]+$/, 'Username may only contain letters, numbers, and underscores')
  .toLowerCase();

export const credentials = z.object({
  username: usernameSchema,
  password: z.string().min(1),
}).strict();

export const registration = credentials.extend({
  password: z.string().min(6),
  birthday: birthdaySchema,
  sex: sexSchema,
  budget: bigIntAmount.optional(),
}).strict();
