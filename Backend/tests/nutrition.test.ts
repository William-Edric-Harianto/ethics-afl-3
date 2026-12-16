import { test } from 'node:test';
import assert from 'node:assert/strict';
import { UNIT } from '../src/constants/enums';
import {
  calculateBmr,
  calculateGoalKcal,
  calculateLineNutrition,
  calculateMacroEnergyShare,
  calculateMacroTargets,
  calculateTdeeActual,
  calculateTdeeEstimate,
  computeMealPlanFactor,
  summarizeLines,
} from '../src/utils/nutrition';
import { calculateAge, parseDateOnlyUtc } from '../src/utils/params';

test('BMR, TDEE, Goal Kcal, Age, and Macro Targets match SakuGizi UI documentation formulas', function testMetabolicFormulas() {
  // Age calculation handles birthdays before and after reference date
  assert.equal(calculateAge(parseDateOnlyUtc('2005-05-10'), parseDateOnlyUtc('2026-12-16')), 21);
  assert.equal(calculateAge(parseDateOnlyUtc('2005-12-20'), parseDateOnlyUtc('2026-12-16')), 20);

  // Matches S24-S26 screenshots: Female, 21y, 55 kg, 162 cm -> BMR 1297
  const bmr = calculateBmr({ sex: 'FEMALE', age: 21, weight: 55, height: 162 });
  assert.equal(bmr, 1297);

  // Sedang (1.55) -> TDEE estimate 2010, +50 calibration -> 2060
  const tdeeEstimate = calculateTdeeEstimate(bmr, 1.55);
  assert.equal(tdeeEstimate, 2010);
  const tdeeActual = calculateTdeeActual(tdeeEstimate, 50);
  assert.equal(tdeeActual, 2060);

  // Turun Berat Badan (-500) -> 1560 kcal
  const goalKcal = calculateGoalKcal(tdeeActual, 'Turun Berat Badan');
  assert.equal(goalKcal, 1560);

  // 50% carbs (195g), 25% protein (98g), 25% fat (43g)
  const macros = calculateMacroTargets(goalKcal);
  assert.deepEqual(macros, {
    goalKcal: 1560,
    carbsGrams: 195,
    proteinGrams: 98,
    fatGrams: 43,
  });

  // Safe floor for low TDEE + deficit is 1200 kcal
  assert.equal(calculateGoalKcal(1400, 'Turun Berat Badan'), 1200);
  // TDEE actual floor is 800 kcal
  assert.equal(calculateTdeeActual(900, -300), 800);
});

test('macro energy share and recipe line scaling compute accurately', function testScalingAndShares() {
  // Ayam Bakar Madu: 15g carbs (60), 27g protein (108), 13g fat (117) -> 21% / 38% / 41% (S09 screenshot)
  const share = calculateMacroEnergyShare(15, 27, 13);
  assert.deepEqual(share, { carbsPercent: 21, proteinPercent: 38, fatPercent: 41 });

  const rice = { price: 1600n, calorie: 360, carbs: 79, protein: 7, fat: 1, grams: 100, milliliters: 0 };
  const chicken = { price: 5500n, calorie: 165, carbs: 0, protein: 31, fat: 4, grams: 100, milliliters: 0 };
  const spinach = { price: 1500n, calorie: 23, carbs: 4, protein: 3, fat: 0.4, grams: 100, milliliters: 0 };

  const line = calculateLineNutrition(chicken, UNIT.GRAM, 120);
  assert.equal(line.calories, 198);
  assert.equal(line.protein, 37.2);
  assert.equal(line.estimatedPrice, 6600);

  const summary = summarizeLines([
    { ingredient: rice, unit: UNIT.GRAM, quantity: 100 },
    { ingredient: chicken, unit: UNIT.GRAM, quantity: 120 },
    { ingredient: spinach, unit: UNIT.GRAM, quantity: 100 },
  ]);
  assert.equal(summary.calories, 581);
  assert.equal(summary.estimatedPrice, 9700);

  // For 1560 kcal daily goal and 50000 daily budget -> kcal limit (520/581 ≈ 0.895) < budget limit (16666/9700)
  const factor = computeMealPlanFactor(summary.calories, summary.estimatedPrice, 1560, 50000, true);
  assert.equal(factor, 0.895);

  // Tight budget caps the factor
  const tightFactor = computeMealPlanFactor(summary.calories, summary.estimatedPrice, 1560, 15000, true);
  assert.equal(tightFactor, 0.515);
});
