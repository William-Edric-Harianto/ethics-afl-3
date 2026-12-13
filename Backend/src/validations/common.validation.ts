import { z } from 'zod';

export const emptyBody = z.object({}).strict().optional();

export const dateOnly = z.string().regex(/^\d{4}-\d{2}-\d{2}$/, 'Date must use YYYY-MM-DD format').refine(
  function isValidCalendarDate(value) {
    const parsed = new Date(`${value}T00:00:00.000Z`);
    if (Number.isNaN(parsed.getTime())) {
      return false;
    }
    return parsed.toISOString().slice(0, 10) === value;
  },
  'Date must be a valid calendar date',
);

export const ingredientLineInput = z.object({
  ingredientId: z.uuid(),
  unitId: z.uuid(),
  quantity: z.number().positive().max(100000),
}).strict();
