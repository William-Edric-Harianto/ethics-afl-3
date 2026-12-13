import { z } from 'zod';

const bodyCalibrationBase = z.object({
  age: z.number().int().min(18).max(100),
  height: z.number().min(100).max(240),
  weight: z.number().min(25).max(350),
  sex: z.enum(['MALE', 'FEMALE']),
  activityLevel: z.number().min(1).max(2.5),
  targetGoal: z.string().trim().min(1).max(100),
  tdeeCalibration: z.number().int().min(-300).max(300).optional(),
  tdeeActual: z.number().min(800).max(10000).optional(),
}).strict();

export const createBodyCalibration = bodyCalibrationBase;

export const updateBodyCalibration = bodyCalibrationBase.partial().refine(function hasFields(input) {
  return Object.keys(input).length > 0;
}, 'At least one field is required');
