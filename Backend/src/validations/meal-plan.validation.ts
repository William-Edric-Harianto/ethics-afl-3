import { z } from 'zod';
import { dateOnly } from './common.validation';

export const plannedMealInput = z.object({
  recipeId: z.uuid(),
  mealSlotId: z.uuid(),
  date: dateOnly,
  portionScaling: z.number().positive().max(100).optional(),
  isEaten: z.boolean().optional(),
}).strict();

export const createMealPlan = z.object({
  plannedMeals: z.array(plannedMealInput).min(1),
}).strict();

export const generateMealPlan = z.object({
  horizon: z.enum(['SINGLE_MEAL', 'ONE_DAY', 'MULTI_DAY']),
  days: z.number().int().min(2).max(7).optional(),
  mealSlotId: z.uuid().optional(),
  startDate: dateOnly.optional(),
  useBudget: z.boolean().optional(),
  prioritizeFridge: z.boolean().optional(),
  dailyGoalKcal: z.number().min(800).max(10000).optional(),
}).strict();

export const updatePlannedMeal = z.object({
  recipeId: z.uuid().optional(),
  mealSlotId: z.uuid().optional(),
  date: dateOnly.optional(),
  portionScaling: z.number().positive().max(100).optional(),
  isEaten: z.boolean().optional(),
}).strict().refine(function hasFields(input) {
  return Object.keys(input).length > 0;
}, 'At least one field is required');

export const eatPlannedMeal = z.object({
  deductFridge: z.boolean().optional(),
  eatenAt: z.iso.datetime().optional(),
}).strict().optional();
