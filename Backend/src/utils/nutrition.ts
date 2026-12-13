import { Sex } from '@prisma/client';
import { decimalToNumber, roundOne, roundTwo } from './params';

export interface MacroTargets {
  goalKcal: number;
  carbsGrams: number;
  proteinGrams: number;
  fatGrams: number;
}

export interface MacroEnergyShare {
  carbsPercent: number;
  proteinPercent: number;
  fatPercent: number;
}

export interface NutritionSummary {
  calories: number;
  protein: number;
  carbs: number;
  fat: number;
  estimatedPrice: number;
  macroEnergyShare: MacroEnergyShare;
}

export interface IngredientNutritionLike {
  price: { toString(): string } | number;
  protein: number;
  calorie: number;
  fat: number;
  carbs: number;
  grams: number;
  milliliters: number;
}

export interface IngredientLineLike {
  quantity: number;
  unit: { name: string };
  ingredient: IngredientNutritionLike;
}

export function calculateBmr(input: { sex: Sex; age: number; weight: number; height: number }): number {
  const sexOffset = input.sex === 'FEMALE' ? -161 : 5;
  return Math.round(10 * input.weight + 6.25 * input.height - 5 * input.age + sexOffset);
}

export function calculateTdeeEstimate(bmr: number, activityLevel: number): number {
  return Math.round(bmr * activityLevel);
}

export function calculateTdeeActual(tdeeEstimate: number, calibration = 0): number {
  return Math.max(800, Math.round(tdeeEstimate + calibration));
}

export function calculateGoalKcal(tdeeActual: number, targetGoal: string): number {
  const normalized = targetGoal.trim().toLowerCase();
  let delta = 0;
  if (normalized.includes('turun') || normalized.includes('lose')) {
    delta = -500;
  } else if (normalized.includes('naik') || normalized.includes('gain')) {
    delta = 300;
  }
  return Math.max(1200, Math.round(tdeeActual + delta));
}

export function calculateMacroTargets(goalKcal: number): MacroTargets {
  const safeGoal = Math.max(800, Math.round(goalKcal));
  return {
    goalKcal: safeGoal,
    carbsGrams: Math.round((safeGoal * 0.5) / 4),
    proteinGrams: Math.round((safeGoal * 0.25) / 4),
    fatGrams: Math.round((safeGoal * 0.25) / 9),
  };
}

export function calculateMacroEnergyShare(carbs: number, protein: number, fat: number): MacroEnergyShare {
  const carbsKcal = Math.max(0, carbs) * 4;
  const proteinKcal = Math.max(0, protein) * 4;
  const fatKcal = Math.max(0, fat) * 9;
  const total = carbsKcal + proteinKcal + fatKcal;
  if (total <= 0) {
    return { carbsPercent: 0, proteinPercent: 0, fatPercent: 0 };
  }
  return {
    carbsPercent: Math.round((carbsKcal / total) * 100),
    proteinPercent: Math.round((proteinKcal / total) * 100),
    fatPercent: Math.round((fatKcal / total) * 100),
  };
}

export function getIngredientBaseAmount(ingredient: IngredientNutritionLike, unitName: string): number {
  const normalized = unitName.trim().toLowerCase();
  if (normalized === 'militer' || normalized === 'ml') {
    if (ingredient.milliliters > 0) {
      return ingredient.milliliters;
    }
    return ingredient.grams > 0 ? ingredient.grams : 100;
  }
  if (ingredient.grams > 0) {
    return ingredient.grams;
  }
  return ingredient.milliliters > 0 ? ingredient.milliliters : 100;
}

export function isUnitCompatibleWithIngredient(ingredient: IngredientNutritionLike, unitName: string): boolean {
  const normalized = unitName.trim().toLowerCase();
  if (normalized === 'militer' || normalized === 'ml') {
    return ingredient.milliliters > 0;
  }
  if (normalized === 'gram' || normalized === 'g') {
    return ingredient.grams > 0;
  }
  return true;
}

export function calculateLineNutrition(
  ingredient: IngredientNutritionLike,
  unitName: string,
  quantity: number,
): { calories: number; protein: number; carbs: number; fat: number; estimatedPrice: number } {
  const baseAmount = getIngredientBaseAmount(ingredient, unitName);
  const factor = quantity / baseAmount;
  const basePrice = decimalToNumber(ingredient.price);
  return {
    calories: roundOne(ingredient.calorie * factor),
    protein: roundOne(ingredient.protein * factor),
    carbs: roundOne(ingredient.carbs * factor),
    fat: roundOne(ingredient.fat * factor),
    estimatedPrice: roundTwo(basePrice * factor),
  };
}

export function summarizeLines(lines: IngredientLineLike[], portionScaling = 1): NutritionSummary {
  let calories = 0;
  let protein = 0;
  let carbs = 0;
  let fat = 0;
  let estimatedPrice = 0;

  for (const line of lines) {
    const scaledQty = line.quantity * portionScaling;
    const item = calculateLineNutrition(line.ingredient, line.unit.name, scaledQty);
    calories += item.calories;
    protein += item.protein;
    carbs += item.carbs;
    fat += item.fat;
    estimatedPrice += item.estimatedPrice;
  }

  const roundedCarbs = roundOne(carbs);
  const roundedProtein = roundOne(protein);
  const roundedFat = roundOne(fat);

  return {
    calories: Math.round(calories),
    protein: roundedProtein,
    carbs: roundedCarbs,
    fat: roundedFat,
    estimatedPrice: roundTwo(estimatedPrice),
    macroEnergyShare: calculateMacroEnergyShare(roundedCarbs, roundedProtein, roundedFat),
  };
}

export function computeMealPlanFactor(
  baseCalories: number,
  basePrice: number,
  dailyGoalKcal: number,
  dailyBudget: number,
  useBudget: boolean,
): number {
  const safeGoal = dailyGoalKcal > 0 ? dailyGoalKcal : 1800;
  const safeBudget = dailyBudget > 0 ? dailyBudget : 50000;
  const kcalLimit = (safeGoal / 3) / Math.max(1, baseCalories);
  const budgetLimit = useBudget ? (safeBudget / 3) / Math.max(1, basePrice) : 10;
  const raw = Math.max(0.15, Math.min(kcalLimit, budgetLimit));
  return Math.round(raw * 1000) / 1000;
}
