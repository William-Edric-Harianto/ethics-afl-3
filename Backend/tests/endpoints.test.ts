import { test } from 'node:test';
import assert from 'node:assert/strict';
import request from 'supertest';
import { Sex } from '@prisma/client';
import app from '../src/app';
import { UNIT, UNITS } from '../src/constants/enums';
import { HttpError } from '../src/errors/http-error';
import { authService } from '../src/services/auth.service';
import { bodyCalibrationService } from '../src/services/body-calibration.service';
import { calculatorService } from '../src/services/calculator.service';
import { customMealService } from '../src/services/custom-meal.service';
import { fridgeService } from '../src/services/fridge.service';
import { ingredientService } from '../src/services/ingredient.service';
import { mealHistoryService } from '../src/services/meal-history.service';
import { mealPlanService } from '../src/services/meal-plan.service';
import { mealSlotService } from '../src/services/meal-slot.service';
import { recipeService } from '../src/services/recipe.service';
import { userService } from '../src/services/user.service';
import { parseDateOnlyUtc } from '../src/utils/params';

process.env.JWT_SECRET = 'test-secret';

const userId = '11111111-1111-4111-8111-111111111111';
const slotSarapanId = '33333333-3333-4333-8333-333333333333';
const ingredientId = '44444444-4444-4444-8444-444444444444';
const recipeId = '55555555-5555-4555-8555-555555555555';
const customMealId = '66666666-6666-4666-8666-666666666666';
const fridgeItemId = '88888888-8888-4888-8888-888888888888';
const calibrationId = '99999999-9999-4999-8999-999999999999';
const planId = 'aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaaa';
const plannedMealId = 'bbbbbbbb-bbbb-4bbb-8bbb-bbbbbbbbbbbb';
const historyId = 'cccccccc-cccc-4ccc-8ccc-cccccccccccc';
const recipeIngId = 'dddddddd-dddd-4ddd-8ddd-dddddddddddd';

const now = new Date('2026-12-09T07:30:00.000Z');
const authorization = `Bearer ${authService.token(userId)}`;

const sampleSlot = { id: slotSarapanId, name: 'Sarapan', createdAt: now, updatedAt: now };
const sampleIngredient = {
  id: ingredientId,
  name: 'Dada ayam',
  price: 5500n,
  protein: 31,
  calorie: 165,
  fat: 4,
  carbs: 0,
  grams: 100,
  milliliters: 0,
  imagePath: 'chicken',
  createdAt: now,
  updatedAt: now,
};
const sampleRecipeLine = {
  id: recipeIngId,
  quantity: 100,
  unit: UNIT.GRAM,
  ingredientId,
  recipeId,
  customMealId: null,
  createdAt: now,
  updatedAt: now,
  ingredient: sampleIngredient,
};
const sampleRecipe = {
  id: recipeId,
  name: 'Ayam Panggang',
  imagePath: 'chicken',
  createdAt: now,
  updatedAt: now,
  recipeIngredients: [sampleRecipeLine],
};
const sampleCustomMeal = {
  id: customMealId,
  name: 'Omelet Ayam',
  createdAt: now,
  updatedAt: now,
  recipeIngredients: [{ ...sampleRecipeLine, recipeId: null, customMealId }],
};

test('public reference, ingredient, recipe, and calculator endpoints work without authentication', async function testPublicEndpoints(t) {
  t.mock.method(mealSlotService, 'list', async function list() {
    return [sampleSlot];
  });
  t.mock.method(ingredientService, 'list', async function list() {
    return [sampleIngredient];
  });
  t.mock.method(recipeService, 'list', async function list() {
    return [sampleRecipe];
  });
  t.mock.method(calculatorService, 'calculateCustom', async function calculateCustom() {
    return {
      name: 'Racikan Bahan (1 item)',
      portionScaling: 1,
      items: [{
        ingredientId,
        ingredientName: 'Dada ayam',
        unit: UNIT.GRAM,
        quantity: 200,
        calories: 330,
        protein: 62,
        carbs: 0,
        fat: 8,
        estimatedPrice: 11000,
      }],
      nutrition: {
        calories: 330,
        protein: 62,
        carbs: 0,
        fat: 8,
        estimatedPrice: 11000,
        macroEnergyShare: { carbsPercent: 0, proteinPercent: 78, fatPercent: 22 },
      },
    };
  });

  const unitsRes = await request(app).get('/units');
  assert.equal(unitsRes.status, 200);
  assert.deepEqual(unitsRes.body, [...UNITS]);

  const slotsRes = await request(app).get('/meal-slots');
  assert.equal(slotsRes.status, 200);
  assert.equal(slotsRes.body[0].name, 'Sarapan');

  const ingRes = await request(app).get('/ingredients?search=ayam');
  assert.equal(ingRes.status, 200);
  assert.equal(ingRes.body[0].price, 5500);

  const recRes = await request(app).get('/recipes');
  assert.equal(recRes.status, 200);
  assert.equal(recRes.body[0].nutrition.calories, 165);
  assert.equal(recRes.body[0].ingredients[0].unit, 'gram');

  const calcRes = await request(app).post('/calculator/custom').send({
    items: [{ ingredientId, unit: 'gram', quantity: 200 }],
  });
  assert.equal(calcRes.status, 200);
  assert.equal(calcRes.body.nutrition.calories, 330);

  // Mutations on ingredients and recipes still require auth
  assert.equal((await request(app).post('/ingredients').send({ name: 'Test', price: 100, protein: 1, calorie: 10, fat: 0, carbs: 1, grams: 100 })).status, 401);
  assert.equal((await request(app).post('/recipes').send({ name: 'Test', ingredients: [{ ingredientId, unit: 'gram', quantity: 100 }] })).status, 401);
});

test('user profile and body calibration endpoints return computed metrics and validate inputs', async function testProfileAndCalibration(t) {
  const calibration = {
    id: calibrationId,
    height: 162,
    weight: 55,
    activityLevel: 1.55,
    bmrEstimate: 1297,
    tdeeEstimate: 2010,
    tdeeActual: 2060,
    targetGoal: 'Turun Berat Badan',
    lastUpdated: now,
    userId,
    createdAt: now,
    updatedAt: now,
  };

  t.mock.method(userService, 'getProfile', async function getProfile() {
    return {
      id: userId,
      username: 'nadia_sehat',
      passwordHash: 'secret-should-not-leak',
      budget: 50000n,
      birthday: parseDateOnlyUtc('2005-05-10'),
      sex: 'FEMALE' as Sex,
      createdAt: now,
      updatedAt: now,
      bodyCalibrations: [calibration],
    };
  });
  t.mock.method(userService, 'updateProfile', async function updateProfile(
    _uid: string,
    data: { username?: string; budget?: number; birthday?: string; sex?: Sex },
  ) {
    return {
      id: userId,
      username: data.username ?? 'nadia_sehat',
      passwordHash: 'secret-should-not-leak',
      budget: BigInt(data.budget ?? 50000),
      birthday: data.birthday ? parseDateOnlyUtc(data.birthday) : parseDateOnlyUtc('2005-05-10'),
      sex: data.sex ?? ('FEMALE' as Sex),
      createdAt: now,
      updatedAt: now,
      bodyCalibrations: [calibration],
    };
  });
  t.mock.method(bodyCalibrationService, 'create', async function create() {
    return calibration;
  });
  t.mock.method(bodyCalibrationService, 'clearAll', async function clearAll() {
    return { count: 1 };
  });

  const profileRes = await request(app).get('/users/me').set('Authorization', authorization);
  assert.equal(profileRes.status, 200);
  assert.equal(profileRes.body.username, 'nadia_sehat');
  assert.equal(profileRes.body.budget, 50000);
  assert.equal(profileRes.body.birthday, '2005-05-10');
  assert.equal(profileRes.body.sex, 'FEMALE');
  assert.equal(profileRes.body.passwordHash, undefined);
  assert.equal(profileRes.body.latestCalibration.suggestedGoalKcal, 1560);

  const patchProfile = await request(app).patch('/users/me').set('Authorization', authorization).send({
    budget: 35000,
    birthday: '2004-03-15',
    sex: 'MALE',
  });
  assert.equal(patchProfile.status, 200);
  assert.equal(patchProfile.body.budget, 35000);
  assert.equal(patchProfile.body.birthday, '2004-03-15');
  assert.equal(patchProfile.body.sex, 'MALE');

  const createdCal = await request(app).post('/body-calibrations').set('Authorization', authorization).send({
    height: 162,
    weight: 55,
    activityLevel: 1.55,
    targetGoal: 'Turun Berat Badan',
    tdeeCalibration: 50,
  });
  assert.equal(createdCal.status, 201);
  assert.equal(createdCal.body.bmrEstimate, 1297);
  assert.equal(createdCal.body.macroTargets.carbsGrams, 195);

  // Out-of-range height or removed fields (age/sex) rejected
  assert.equal((await request(app).post('/body-calibrations').set('Authorization', authorization).send({
    height: 50,
    weight: 55,
    activityLevel: 1.55,
    targetGoal: 'Turun Berat Badan',
  })).status, 400);
  assert.equal((await request(app).post('/body-calibrations').set('Authorization', authorization).send({
    age: 21,
    sex: 'FEMALE',
    height: 162,
    weight: 55,
    activityLevel: 1.55,
    targetGoal: 'Turun Berat Badan',
  })).status, 400);

  assert.equal((await request(app).delete('/body-calibrations').set('Authorization', authorization)).status, 204);
});

test('fridge endpoints calculate valuation, subtract stock, and clear fridge', async function testFridgeEndpoints(t) {
  const entry = {
    id: fridgeItemId,
    userId,
    quantity: 500,
    unit: UNIT.GRAM,
    ingredientId,
    createdAt: now,
    updatedAt: now,
    ingredient: sampleIngredient,
  };

  t.mock.method(fridgeService, 'list', async function list() {
    return [entry];
  });
  t.mock.method(fridgeService, 'add', async function add() {
    return entry;
  });
  t.mock.method(fridgeService, 'subtract', async function subtract(_uid: string, _id: string, amount: number) {
    if (amount >= 500) {
      return null;
    }
    return {
      ...entry,
      quantity: 500 - amount,
    };
  });
  t.mock.method(fridgeService, 'clearAll', async function clearAll() {});

  const listRes = await request(app).get('/fridge').set('Authorization', authorization);
  assert.equal(listRes.status, 200);
  assert.equal(listRes.body.totalItems, 1);
  assert.equal(listRes.body.totalEstimatedValue, 27500);
  assert.equal(listRes.body.items[0].unit, 'gram');

  const addRes = await request(app).post('/fridge').set('Authorization', authorization).send({
    ingredientId,
    unit: 'gram',
    quantity: 500,
  });
  assert.equal(addRes.status, 201);
  assert.equal(addRes.body.estimatedPrice, 27500);

  // Invalid unit rejected
  assert.equal((await request(app).post('/fridge').set('Authorization', authorization).send({
    ingredientId,
    unit: 'kilogram',
    quantity: 500,
  })).status, 400);

  const partialSub = await request(app).post(`/fridge/${fridgeItemId}/subtract`).set('Authorization', authorization).send({ amount: 100 });
  assert.equal(partialSub.status, 200);
  assert.equal(partialSub.body.quantity, 400);

  const fullSub = await request(app).post(`/fridge/${fridgeItemId}/subtract`).set('Authorization', authorization).send({ amount: 500 });
  assert.equal(fullSub.status, 204);

  assert.equal((await request(app).delete('/fridge').set('Authorization', authorization)).status, 204);
});

test('custom meals, meal history, and meal plan eat flow validate input and enforce errors cleanly', async function testMealsAndPlans(t) {
  const historyEntry = {
    id: historyId,
    userId,
    eatenAt: now,
    mealSlotId: slotSarapanId,
    recipeId: null,
    customMealId,
    createdAt: now,
    updatedAt: now,
    mealSlot: sampleSlot,
    recipe: null,
    customMeal: sampleCustomMeal,
  };

  const plannedMeal = {
    id: plannedMealId,
    mealPlanId: planId,
    recipeId,
    mealSlotId: slotSarapanId,
    date: new Date('2026-12-09T00:00:00.000Z'),
    portionScaling: 1,
    isEaten: false,
    createdAt: now,
    updatedAt: now,
    mealSlot: sampleSlot,
    recipe: sampleRecipe,
  };

  const mealPlan = {
    id: planId,
    userId,
    createdAt: now,
    updatedAt: now,
    plannedMeals: [plannedMeal],
  };

  t.mock.method(customMealService, 'create', async function create() {
    return sampleCustomMeal;
  });
  t.mock.method(mealHistoryService, 'create', async function create() {
    return historyEntry;
  });
  t.mock.method(fridgeService, 'getAvailabilityMap', async function getMap() {
    return new Map([[`${ingredientId}:${UNIT.GRAM}`, 500]]);
  });
  t.mock.method(mealPlanService, 'generate', async function generate() {
    return mealPlan;
  });
  t.mock.method(mealPlanService, 'eatPlannedMeal', async function eat(_uid: string, _pid: string, mid: string) {
    if (mid !== plannedMealId) {
      throw new HttpError(409, 'Planned meal has already been logged');
    }
    return {
      plannedMeal: { ...plannedMeal, isEaten: true },
      mealHistory: { ...historyEntry, customMealId: null, customMeal: null, recipeId, recipe: sampleRecipe },
    };
  });

  const cmRes = await request(app).post('/custom-meals').set('Authorization', authorization).send({
    name: 'Omelet Ayam',
    ingredients: [{ ingredientId, unit: 'gram', quantity: 100 }],
  });
  assert.equal(cmRes.status, 201);
  assert.equal(cmRes.body.nutrition.calories, 165);

  // Inline customMeal logged straight to meal_history
  const logRes = await request(app).post('/meal-history').set('Authorization', authorization).send({
    mealSlotId: slotSarapanId,
    customMeal: {
      name: 'Omelet Ayam',
      ingredients: [{ ingredientId, unit: 'gram', quantity: 100 }],
    },
  });
  assert.equal(logRes.status, 201);
  assert.equal(logRes.body.customMealId, customMealId);

  // Reject providing both recipeId and customMealId
  assert.equal((await request(app).post('/meal-history').set('Authorization', authorization).send({
    mealSlotId: slotSarapanId,
    recipeId,
    customMealId,
  })).status, 400);

  const genPlanRes = await request(app).post('/meal-plans/generate').set('Authorization', authorization).send({
    horizon: 'ONE_DAY',
    useBudget: true,
    prioritizeFridge: true,
  });
  assert.equal(genPlanRes.status, 201);
  assert.equal(genPlanRes.body.plannedMeals[0].missingIngredients.length, 0);

  const eatRes = await request(app)
    .post(`/meal-plans/${planId}/meals/${plannedMealId}/eat`)
    .set('Authorization', authorization)
    .send({ deductFridge: true });
  assert.equal(eatRes.status, 200);
  assert.equal(eatRes.body.plannedMeal.isEaten, true);
  assert.equal(eatRes.body.mealHistory.recipeId, recipeId);

  // Already eaten returns 409
  const alreadyEaten = await request(app)
    .post(`/meal-plans/${planId}/meals/${historyId}/eat`)
    .set('Authorization', authorization)
    .send({});
  assert.equal(alreadyEaten.status, 409);

  // Malformed JSON, invalid UUID, oversized payload, missing route, and unexpected error
  assert.equal((await request(app).post('/fridge').set('Authorization', authorization).set('Content-Type', 'application/json').send('{')).status, 400);
  assert.equal((await request(app).get('/fridge/not-a-uuid').set('Authorization', authorization)).status, 400);
  assert.equal((await request(app).post('/custom-meals').set('Authorization', authorization).send({ name: 'x'.repeat(110000), ingredients: [] })).status, 413);
  assert.equal((await request(app).get('/does-not-exist')).status, 404);
});

test('unexpected service errors return 500 without exposing internals', async function handleUnexpectedError(t) {
  const error = new Error('private database details');
  t.mock.method(fridgeService, 'list', async function failList() {
    throw error;
  });
  const log = t.mock.method(console, 'error', function suppressErrorLog() {});
  const response = await request(app).get('/fridge').set('Authorization', authorization);
  assert.equal(response.status, 500);
  assert.deepEqual(response.body, { error: 'Internal server error' });
  assert.equal(log.mock.calls[0].arguments[0], error);
});
