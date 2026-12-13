import { BodyCalibration, Sex } from '@prisma/client';
import { calculateGoalKcal, calculateMacroTargets, MacroTargets } from '../utils/nutrition';

export interface BodyCalibrationResponse {
  id: string;
  age: number;
  height: number;
  weight: number;
  sex: Sex;
  activityLevel: number;
  tdeeEstimate: number;
  tdeeActual: number;
  bmrEstimate: number;
  targetGoal: string;
  suggestedGoalKcal: number;
  macroTargets: MacroTargets;
  lastUpdated: Date;
  userId: string;
  createdAt: Date;
  updatedAt: Date;
}

export function toBodyCalibrationResponse(calibration: BodyCalibration): BodyCalibrationResponse {
  const suggestedGoalKcal = calculateGoalKcal(calibration.tdeeActual, calibration.targetGoal);
  return {
    id: calibration.id,
    age: calibration.age,
    height: calibration.height,
    weight: calibration.weight,
    sex: calibration.sex,
    activityLevel: calibration.activityLevel,
    tdeeEstimate: calibration.tdeeEstimate,
    tdeeActual: calibration.tdeeActual,
    bmrEstimate: calibration.bmrEstimate,
    targetGoal: calibration.targetGoal,
    suggestedGoalKcal,
    macroTargets: calculateMacroTargets(suggestedGoalKcal),
    lastUpdated: calibration.lastUpdated,
    userId: calibration.userId,
    createdAt: calibration.createdAt,
    updatedAt: calibration.updatedAt,
  };
}
