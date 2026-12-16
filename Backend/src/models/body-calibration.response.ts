import { BodyCalibration } from '@prisma/client';
import { calculateGoalKcal, calculateMacroTargets, MacroTargets } from '../utils/nutrition';

export interface BodyCalibrationResponse {
  id: string;
  height: number;
  weight: number;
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
    height: calibration.height,
    weight: calibration.weight,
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
