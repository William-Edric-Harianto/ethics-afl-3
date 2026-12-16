import { z } from 'zod';
import { SEXES, UNITS } from '../constants/enums';
import { calculateAge, parseDateOnlyUtc } from '../utils/params';

export const emptyBody = z.object({}).strict().optional();

export const unitSchema = z.enum(UNITS);

export const sexSchema = z.enum(SEXES);

export const bigIntAmount = z.number().int().min(0).max(Number.MAX_SAFE_INTEGER);

export const dateOnly = z.string().regex(/^\d{4}-\d{2}-\d{2}$/, 'Date must use YYYY-MM-DD format').refine(
  function isValidCalendarDate(value) {
    const parsed = parseDateOnlyUtc(value);
    if (Number.isNaN(parsed.getTime())) {
      return false;
    }
    return parsed.toISOString().slice(0, 10) === value;
  },
  'Date must be a valid calendar date',
);

export const birthdaySchema = dateOnly.refine(
  function isValidBirthday(value) {
    const parsed = parseDateOnlyUtc(value);
    const now = new Date();
    const todayUtc = new Date(Date.UTC(now.getUTCFullYear(), now.getUTCMonth(), now.getUTCDate()));
    if (parsed > todayUtc) {
      return false;
    }
    const age = calculateAge(parsed, todayUtc);
    return age >= 1 && age <= 120;
  },
  'Birthday must be a valid past date (age between 1 and 120 years)',
);

export const ingredientLineInput = z.object({
  ingredientId: z.uuid(),
  unit: unitSchema,
  quantity: z.number().positive().max(100000),
}).strict();
