import { test } from 'node:test';
import assert from 'node:assert/strict';
import { randomUUID } from 'node:crypto';
import request from 'supertest';
import app from '../src/app';
import { UNIT, UNITS } from '../src/constants/enums';
import { prisma } from '../src/prisma';

process.env.JWT_SECRET = 'test-secret';

test('PostgreSQL enforces ownership across profile, calibration, fridge, custom meals, history, and meal plans', { skip: process.env.RUN_DB_TESTS !== '1' }, async function enforceDbOwnership() {
  const suffix = randomUUID().replace(/-/g, '').slice(0, 12);
  const usernames = [`u1_${suffix}`, `u2_${suffix}`];
  let createdSlotId: string | undefined;
  let createdIngredientId: string | undefined;
  let createdRecipeId: string | undefined;
  let createdCustomMealId: string | undefined;

  const today = new Date();
  const birthdayYear = today.getUTCFullYear() - 21;
  const birthday21 = `${birthdayYear}-01-01`;

  try {
    const unitsRes = await request(app).get('/units');
    assert.equal(unitsRes.status, 200);
    assert.deepEqual(unitsRes.body, [...UNITS]);

    const first = await request(app).post('/auth/register').send({
      username: usernames[0],
      password: 'password123',
      birthday: birthday21,
      sex: 'FEMALE',
      budget: 50000,
    });
    const second = await request(app).post('/auth/register').send({
      username: usernames[1],
      password: 'password123',
      birthday: birthday21,
      sex: 'MALE',
      budget: 40000,
    });
    assert.equal(first.status, 201);
    assert.equal(second.status, 201);
    const owner = `Bearer ${first.body.accessToken}`;
    const other = `Bearer ${second.body.accessToken}`;

    const slot = await prisma.mealSlot.upsert({ where: { name: 'Sarapan' }, update: {}, create: { name: 'Sarapan' } });
    createdSlotId = slot.id;

    const ingredient = await prisma.ingredient.create({
      data: {
        name: `Test Chicken ${suffix}`,
        price: 5500n,
        calorie: 165,
        protein: 31,
        carbs: 0,
        fat: 4,
        grams: 100,
        milliliters: 0,
      },
    });
    createdIngredientId = ingredient.id;

    const recipe = await prisma.recipe.create({
      data: {
        name: `Test Dish ${suffix}`,
        recipeIngredients: {
          create: [{ ingredientId: ingredient.id, unit: UNIT.GRAM, quantity: 100 }],
        },
      },
    });
    createdRecipeId = recipe.id;

    // Profile check
    const me = await request(app).get('/users/me').set('Authorization', owner);
    assert.equal(me.status, 200);
    assert.equal(me.body.budget, 50000);
    assert.equal(me.body.birthday, birthday21);
    assert.equal(me.body.sex, 'FEMALE');
    assert.equal(me.body.age, 21);

    // Body calibration (computes BMR from user.birthday + user.sex)
    const cal = await request(app).post('/body-calibrations').set('Authorization', owner).send({
      height: 162,
      weight: 55,
      activityLevel: 1.55,
      targetGoal: 'Turun Berat Badan',
      tdeeCalibration: 50,
    });
    assert.equal(cal.status, 201);
    assert.equal(cal.body.bmrEstimate, 1297);
    assert.equal((await request(app).get(`/body-calibrations/${cal.body.id}`).set('Authorization', other)).status, 404);

    // Fridge add, merge, subtract (direct user -> fridge_item, unit enum)
    const added = await request(app).post('/fridge').set('Authorization', owner).send({
      ingredientId: ingredient.id,
      unit: UNIT.GRAM,
      quantity: 200,
    });
    assert.equal(added.status, 201);
    assert.equal(added.body.unit, 'gram');
    const merged = await request(app).post('/fridge').set('Authorization', owner).send({
      ingredientId: ingredient.id,
      unit: UNIT.GRAM,
      quantity: 100,
    });
    assert.equal(merged.status, 201);
    assert.equal(merged.body.id, added.body.id);
    assert.equal(merged.body.quantity, 300);
    assert.equal((await request(app).get(`/fridge/${added.body.id}`).set('Authorization', other)).status, 404);

    // Inline custom meal logged to meal_history
    const history = await request(app).post('/meal-history').set('Authorization', owner).send({
      mealSlotId: slot.id,
      customMeal: {
        name: `My Mix ${suffix}`,
        ingredients: [{ ingredientId: ingredient.id, unit: UNIT.GRAM, quantity: 100 }],
      },
    });
    assert.equal(history.status, 201);
    assert.ok(history.body.customMealId);
    createdCustomMealId = history.body.customMealId;
    assert.equal((await request(app).get(`/meal-history/${history.body.id}`).set('Authorization', other)).status, 404);

    // Meal plan create + eat with FIFO fridge deduction
    const plan = await request(app).post('/meal-plans').set('Authorization', owner).send({
      plannedMeals: [{
        recipeId: recipe.id,
        mealSlotId: slot.id,
        date: '2026-12-09',
        portionScaling: 1,
      }],
    });
    assert.equal(plan.status, 201);
    const plannedMealId = plan.body.plannedMeals[0].id;
    const eaten = await request(app)
      .post(`/meal-plans/${plan.body.id}/meals/${plannedMealId}/eat`)
      .set('Authorization', owner)
      .send({ deductFridge: true });
    assert.equal(eaten.status, 200);
    assert.equal(eaten.body.plannedMeal.isEaten, true);

    const fridgeAfter = await request(app).get('/fridge').set('Authorization', owner);
    assert.equal(fridgeAfter.body.items[0].quantity, 200);
  } finally {
    await prisma.user.deleteMany({ where: { username: { in: usernames } } });
    if (createdCustomMealId) {
      await prisma.customMeal.deleteMany({ where: { id: createdCustomMealId } });
    }
    if (createdRecipeId) {
      await prisma.recipe.deleteMany({ where: { id: createdRecipeId } });
    }
    if (createdIngredientId) {
      await prisma.ingredient.deleteMany({ where: { id: createdIngredientId } });
    }
    void createdSlotId;
    await prisma.$disconnect();
  }
});
