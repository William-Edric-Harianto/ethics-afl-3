import { z } from 'zod';
import { dateOnly } from './common.validation';
import { createCustomMeal } from './custom-meal.validation';

export const createMealHistory = z.object({
  mealSlotId: z.uuid(),
  eatenAt: z.iso.datetime().optional(),
  recipeId: z.uuid().optional(),
  customMealId: z.uuid().optional(),
  customMeal: createCustomMeal.optional(),
}).strict().refine(function exactlyOneMealSource(input) {
  const count = Number(input.recipeId !== undefined)
    + Number(input.customMealId !== undefined)
    + Number(input.customMeal !== undefined);
  return count === 1;
}, 'Provide exactly one of recipeId, customMealId, or customMeal');

export const updateMealHistory = z.object({
  mealSlotId: z.uuid().optional(),
  eatenAt: z.iso.datetime().optional(),
  recipeId: z.uuid().nullable().optional(),
  customMealId: z.uuid().nullable().optional(),
}).strict().refine(function hasFields(input) {
  return Object.keys(input).length > 0;
}, 'At least one field is required').refine(function notBothSources(input) {
  return !(input.recipeId && input.customMealId);
}, 'Cannot set both recipeId and customMealId');

export const mealHistoryListQuery = z.object({
  date: dateOnly.optional(),
  startDate: dateOnly.optional(),
  endDate: dateOnly.optional(),
  mealSlotId: z.uuid().optional(),
}).strict();

export const mealHistorySummaryQuery = z.object({
  date: dateOnly.optional(),
  period: z.enum(['daily', 'weekly', 'monthly']).default('daily'),
}).strict();
