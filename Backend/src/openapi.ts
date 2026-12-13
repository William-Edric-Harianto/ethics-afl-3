import { z } from 'zod';
import { createDocument } from 'zod-openapi';
import { credentials, registration } from './validations/auth.validation';
import {
  createBodyCalibration,
  updateBodyCalibration,
} from './validations/body-calibration.validation';
import {
  calculateCustomInput,
  calculateRecipeInput,
} from './validations/calculator.validation';
import { createCustomMeal, updateCustomMeal } from './validations/custom-meal.validation';
import {
  addFridgeItem,
  subtractFridgeItem,
  updateFridgeItem,
} from './validations/fridge.validation';
import { createIngredient, updateIngredient } from './validations/ingredient.validation';
import {
  createMealHistory,
  mealHistoryListQuery,
  mealHistorySummaryQuery,
  updateMealHistory,
} from './validations/meal-history.validation';
import {
  createMealPlan,
  eatPlannedMeal,
  generateMealPlan,
  updatePlannedMeal,
} from './validations/meal-plan.validation';
import { createRecipe, updateRecipe } from './validations/recipe.validation';
import { updateUser } from './validations/user.validation';

const authResponse = z.object({ accessToken: z.string() }).meta({ id: 'AuthResponse' });
const errorResponse = z.object({ error: z.string() }).meta({ id: 'ErrorResponse' });

const unitResponse = z.object({
  id: z.uuid(),
  name: z.string(),
  createdAt: z.iso.datetime(),
  updatedAt: z.iso.datetime(),
}).meta({ id: 'Unit' });

const mealSlotResponse = z.object({
  id: z.uuid(),
  name: z.string(),
  createdAt: z.iso.datetime(),
  updatedAt: z.iso.datetime(),
}).meta({ id: 'MealSlot' });

const macroTargetsResponse = z.object({
  goalKcal: z.number(),
  carbsGrams: z.number(),
  proteinGrams: z.number(),
  fatGrams: z.number(),
}).meta({ id: 'MacroTargets' });

const macroEnergyShareResponse = z.object({
  carbsPercent: z.number(),
  proteinPercent: z.number(),
  fatPercent: z.number(),
}).meta({ id: 'MacroEnergyShare' });

const nutritionSummaryResponse = z.object({
  calories: z.number(),
  protein: z.number(),
  carbs: z.number(),
  fat: z.number(),
  estimatedPrice: z.number(),
  macroEnergyShare: macroEnergyShareResponse,
}).meta({ id: 'NutritionSummary' });

const bodyCalibrationResponse = z.object({
  id: z.uuid(),
  age: z.number().int(),
  height: z.number(),
  weight: z.number(),
  sex: z.enum(['MALE', 'FEMALE']),
  activityLevel: z.number(),
  tdeeEstimate: z.number(),
  tdeeActual: z.number(),
  bmrEstimate: z.number(),
  targetGoal: z.string(),
  suggestedGoalKcal: z.number(),
  macroTargets: macroTargetsResponse,
  lastUpdated: z.iso.datetime(),
  userId: z.uuid(),
  createdAt: z.iso.datetime(),
  updatedAt: z.iso.datetime(),
}).meta({ id: 'BodyCalibration' });

const userResponse = z.object({
  id: z.uuid(),
  username: z.string(),
  budget: z.number(),
  latestCalibration: bodyCalibrationResponse.nullable(),
  createdAt: z.iso.datetime(),
  updatedAt: z.iso.datetime(),
}).meta({ id: 'UserProfile' });

const ingredientResponse = z.object({
  id: z.uuid(),
  name: z.string(),
  price: z.number(),
  protein: z.number(),
  calorie: z.number(),
  fat: z.number(),
  carbs: z.number(),
  grams: z.number(),
  milliliters: z.number(),
  imagePath: z.string().nullable(),
  createdAt: z.iso.datetime(),
  updatedAt: z.iso.datetime(),
}).meta({ id: 'Ingredient' });

const fridgeEntryResponse = z.object({
  id: z.uuid(),
  fridgeItemId: z.uuid(),
  userId: z.uuid(),
  quantity: z.number(),
  unitId: z.uuid(),
  ingredientId: z.uuid(),
  unit: unitResponse,
  ingredient: ingredientResponse,
  estimatedPrice: z.number(),
  createdAt: z.iso.datetime(),
  updatedAt: z.iso.datetime(),
}).meta({ id: 'FridgeEntry' });

const fridgeListResponse = z.object({
  items: z.array(fridgeEntryResponse),
  totalItems: z.number().int(),
  totalEstimatedValue: z.number(),
}).meta({ id: 'FridgeList' });

const recipeIngredientResponse = z.object({
  id: z.uuid(),
  quantity: z.number(),
  unitId: z.uuid(),
  ingredientId: z.uuid(),
  unit: unitResponse,
  ingredient: ingredientResponse,
  calories: z.number(),
  protein: z.number(),
  carbs: z.number(),
  fat: z.number(),
  estimatedPrice: z.number(),
}).meta({ id: 'RecipeIngredient' });

const recipeResponse = z.object({
  id: z.uuid(),
  name: z.string(),
  imagePath: z.string().nullable(),
  ingredients: z.array(recipeIngredientResponse),
  nutrition: nutritionSummaryResponse,
  createdAt: z.iso.datetime(),
  updatedAt: z.iso.datetime(),
}).meta({ id: 'Recipe' });

const customMealResponse = z.object({
  id: z.uuid(),
  name: z.string(),
  ingredients: z.array(recipeIngredientResponse),
  nutrition: nutritionSummaryResponse,
  createdAt: z.iso.datetime(),
  updatedAt: z.iso.datetime(),
}).meta({ id: 'CustomMeal' });

const calculatorItemResponse = z.object({
  ingredientId: z.uuid(),
  ingredientName: z.string(),
  unitId: z.uuid(),
  unitName: z.string(),
  quantity: z.number(),
  calories: z.number(),
  protein: z.number(),
  carbs: z.number(),
  fat: z.number(),
  estimatedPrice: z.number(),
}).meta({ id: 'CalculatorItem' });

const calculatorResultResponse = z.object({
  name: z.string(),
  portionScaling: z.number(),
  items: z.array(calculatorItemResponse),
  nutrition: nutritionSummaryResponse,
}).meta({ id: 'CalculatorResult' });

const mealHistoryResponse = z.object({
  id: z.uuid(),
  userId: z.uuid(),
  eatenAt: z.iso.datetime(),
  mealSlotId: z.uuid(),
  mealSlot: mealSlotResponse,
  recipeId: z.uuid().nullable(),
  customMealId: z.uuid().nullable(),
  recipe: recipeResponse.nullable(),
  customMeal: customMealResponse.nullable(),
  nutrition: nutritionSummaryResponse,
  createdAt: z.iso.datetime(),
  updatedAt: z.iso.datetime(),
}).meta({ id: 'MealHistory' });

const mealHistorySummaryResponse = z.object({
  period: z.enum(['daily', 'weekly', 'monthly']),
  startDate: z.string(),
  endDate: z.string(),
  daysCount: z.number().int(),
  averageCalories: z.number(),
  averageProtein: z.number(),
  averageCarbs: z.number(),
  averageFat: z.number(),
  totalCalories: z.number(),
  totalProtein: z.number(),
  totalCarbs: z.number(),
  totalFat: z.number(),
  targets: macroTargetsResponse,
  dailyBreakdown: z.array(z.object({
    date: z.string(),
    calories: z.number(),
    protein: z.number(),
    carbs: z.number(),
    fat: z.number(),
    mealCount: z.number().int(),
  })),
}).meta({ id: 'MealHistorySummary' });

const missingIngredientResponse = z.object({
  ingredientId: z.uuid(),
  ingredientName: z.string(),
  unitId: z.uuid(),
  unitName: z.string(),
  requiredQuantity: z.number(),
  availableQuantity: z.number(),
  missingQuantity: z.number(),
}).meta({ id: 'MissingIngredient' });

const plannedMealResponse = z.object({
  id: z.uuid(),
  mealPlanId: z.uuid(),
  recipeId: z.uuid(),
  mealSlotId: z.uuid(),
  date: z.string(),
  portionScaling: z.number(),
  isEaten: z.boolean(),
  mealSlot: mealSlotResponse,
  recipe: recipeResponse,
  nutrition: nutritionSummaryResponse,
  missingIngredients: z.array(missingIngredientResponse),
  createdAt: z.iso.datetime(),
  updatedAt: z.iso.datetime(),
}).meta({ id: 'PlannedMeal' });

const mealPlanResponse = z.object({
  id: z.uuid(),
  userId: z.uuid(),
  plannedMeals: z.array(plannedMealResponse),
  totalCalories: z.number(),
  totalEstimatedPrice: z.number(),
  createdAt: z.iso.datetime(),
  updatedAt: z.iso.datetime(),
}).meta({ id: 'MealPlan' });

const eatPlannedMealResponse = z.object({
  plannedMeal: plannedMealResponse,
  mealHistory: mealHistoryResponse,
}).meta({ id: 'EatPlannedMealResponse' });

function json(schema: z.ZodType, description: string) {
  return {
    description,
    content: { 'application/json': { schema } },
  };
}

function error(description: string) {
  return json(errorResponse, description);
}

function body(schema: z.ZodType, required = true) {
  return { required, content: { 'application/json': { schema } } };
}

const idParam = z.object({ id: z.uuid().meta({ description: 'Resource UUID' }) });
const plannedMealParams = z.object({
  id: z.uuid().meta({ description: 'Meal plan UUID' }),
  plannedMealId: z.uuid().meta({ description: 'Planned meal UUID' }),
});
const searchQuery = z.object({ search: z.string().optional() });
const secured = [{ bearerAuth: [] }];
const unauthorized = error('Missing, invalid, or expired access token');
const notFound = error('Resource not found');

export const openApiDocument = createDocument({
  openapi: '3.1.0',
  info: {
    title: 'SakuGizi API',
    version: '1.0.0',
    description: 'REST API for SakuGizi nutrition tracking, body calibration (BMR/TDEE), fridge inventory, custom meals, and budget-aware meal planning. Send the JWT returned by `/auth/register` or `/auth/login` as `Authorization: Bearer <accessToken>` on protected endpoints.',
  },
  tags: [
    { name: 'Auth' },
    { name: 'Users' },
    { name: 'Reference' },
    { name: 'Calculator' },
    { name: 'Body Calibrations' },
    { name: 'Ingredients' },
    { name: 'Fridge' },
    { name: 'Recipes' },
    { name: 'Custom Meals' },
    { name: 'Meal History' },
    { name: 'Meal Plans' },
  ],
  components: {
    securitySchemes: { bearerAuth: { type: 'http', scheme: 'bearer', bearerFormat: 'JWT' } },
  },
  paths: {
    '/auth/register': {
      post: {
        tags: ['Auth'],
        summary: 'Register a new user account',
        requestBody: body(registration),
        responses: {
          201: json(authResponse, 'Account created'),
          400: error('Invalid input'),
          409: error('Username is already registered'),
        },
      },
    },
    '/auth/login': {
      post: {
        tags: ['Auth'],
        summary: 'Log in with username and password',
        requestBody: body(credentials),
        responses: {
          200: json(authResponse, 'Logged in'),
          400: error('Invalid input'),
          401: error('Invalid username or password'),
        },
      },
    },
    '/users/me': {
      get: {
        tags: ['Users'],
        summary: 'Get authenticated user profile and budget',
        security: secured,
        responses: {
          200: json(userResponse, 'Current user profile'),
          401: unauthorized,
          404: notFound,
        },
      },
      patch: {
        tags: ['Users'],
        summary: 'Update username, password, or daily budget',
        security: secured,
        requestBody: body(updateUser),
        responses: {
          200: json(userResponse, 'Updated user profile'),
          400: error('Invalid input'),
          401: unauthorized,
          409: error('Username is already registered'),
        },
      },
    },
    '/units': {
      get: {
        tags: ['Reference'],
        summary: 'List measurement units (gram, militer)',
        responses: {
          200: json(z.array(unitResponse), 'Units'),
        },
      },
    },
    '/meal-slots': {
      get: {
        tags: ['Reference'],
        summary: 'List meal slots (Sarapan, Makan Siang, Makan Malam, Camilan)',
        responses: {
          200: json(z.array(mealSlotResponse), 'Meal slots'),
        },
      },
    },
    '/calculator/recipe': {
      post: {
        tags: ['Calculator'],
        summary: 'Calculate scaled nutrition for a catalog recipe (public / Guest Mode)',
        requestBody: body(calculateRecipeInput),
        responses: {
          200: json(calculatorResultResponse, 'Calculated nutrition breakdown'),
          400: error('Invalid input'),
          404: notFound,
        },
      },
    },
    '/calculator/custom': {
      post: {
        tags: ['Calculator'],
        summary: 'Calculate nutrition for a custom Racik Bahan ingredient list (public / Guest Mode)',
        requestBody: body(calculateCustomInput),
        responses: {
          200: json(calculatorResultResponse, 'Calculated nutrition breakdown'),
          400: error('Invalid input or incompatible unit'),
        },
      },
    },
    '/body-calibrations': {
      get: {
        tags: ['Body Calibrations'],
        summary: 'List your body calibration history',
        security: secured,
        responses: {
          200: json(z.array(bodyCalibrationResponse), 'Body calibration records'),
          401: unauthorized,
        },
      },
      post: {
        tags: ['Body Calibrations'],
        summary: 'Create a body calibration record (computes Mifflin-St Jeor BMR and TDEE)',
        security: secured,
        requestBody: body(createBodyCalibration),
        responses: {
          201: json(bodyCalibrationResponse, 'Body calibration created'),
          400: error('Invalid input'),
          401: unauthorized,
        },
      },
      delete: {
        tags: ['Body Calibrations'],
        summary: 'Delete all of your body calibration records',
        security: secured,
        responses: {
          204: { description: 'Body calibration history cleared' },
          401: unauthorized,
        },
      },
    },
    '/body-calibrations/latest': {
      get: {
        tags: ['Body Calibrations'],
        summary: 'Get your latest body calibration record',
        security: secured,
        responses: {
          200: json(bodyCalibrationResponse, 'Latest body calibration'),
          401: unauthorized,
          404: notFound,
        },
      },
    },
    '/body-calibrations/{id}': {
      get: {
        tags: ['Body Calibrations'],
        summary: 'Get a body calibration record by ID',
        security: secured,
        requestParams: { path: idParam },
        responses: {
          200: json(bodyCalibrationResponse, 'Body calibration'),
          400: error('id must be a UUID'),
          401: unauthorized,
          404: notFound,
        },
      },
      patch: {
        tags: ['Body Calibrations'],
        summary: 'Update a body calibration record',
        security: secured,
        requestParams: { path: idParam },
        requestBody: body(updateBodyCalibration),
        responses: {
          200: json(bodyCalibrationResponse, 'Updated body calibration'),
          400: error('Invalid id or input'),
          401: unauthorized,
          404: notFound,
        },
      },
      delete: {
        tags: ['Body Calibrations'],
        summary: 'Delete a body calibration record',
        security: secured,
        requestParams: { path: idParam },
        responses: {
          204: { description: 'Body calibration deleted' },
          400: error('id must be a UUID'),
          401: unauthorized,
          404: notFound,
        },
      },
    },
    '/ingredients': {
      get: {
        tags: ['Ingredients'],
        summary: 'List or search ingredients (public)',
        requestParams: { query: searchQuery },
        responses: {
          200: json(z.array(ingredientResponse), 'Ingredients'),
        },
      },
      post: {
        tags: ['Ingredients'],
        summary: 'Create an ingredient',
        security: secured,
        requestBody: body(createIngredient),
        responses: {
          201: json(ingredientResponse, 'Ingredient created'),
          400: error('Invalid input'),
          401: unauthorized,
          409: error('Ingredient already exists'),
        },
      },
    },
    '/ingredients/{id}': {
      get: {
        tags: ['Ingredients'],
        summary: 'Get an ingredient by ID (public)',
        requestParams: { path: idParam },
        responses: {
          200: json(ingredientResponse, 'Ingredient'),
          400: error('id must be a UUID'),
          404: notFound,
        },
      },
      patch: {
        tags: ['Ingredients'],
        summary: 'Update an ingredient',
        security: secured,
        requestParams: { path: idParam },
        requestBody: body(updateIngredient),
        responses: {
          200: json(ingredientResponse, 'Ingredient updated'),
          400: error('Invalid id or input'),
          401: unauthorized,
          404: notFound,
        },
      },
      delete: {
        tags: ['Ingredients'],
        summary: 'Delete an ingredient',
        security: secured,
        requestParams: { path: idParam },
        responses: {
          204: { description: 'Ingredient deleted' },
          400: error('id must be a UUID'),
          401: unauthorized,
          404: notFound,
        },
      },
    },
    '/fridge': {
      get: {
        tags: ['Fridge'],
        summary: 'List your fridge inventory and total valuation',
        security: secured,
        requestParams: { query: searchQuery },
        responses: {
          200: json(fridgeListResponse, 'Fridge items and valuation'),
          401: unauthorized,
        },
      },
      post: {
        tags: ['Fridge'],
        summary: 'Add an ingredient to your fridge (merges if same ingredient and unit already exist)',
        security: secured,
        requestBody: body(addFridgeItem),
        responses: {
          201: json(fridgeEntryResponse, 'Fridge item added or merged'),
          400: error('Invalid input or unit mismatch'),
          401: unauthorized,
        },
      },
      delete: {
        tags: ['Fridge'],
        summary: 'Clear all items in your fridge (Kosongkan Kulkas)',
        security: secured,
        responses: {
          204: { description: 'Fridge cleared' },
          401: unauthorized,
        },
      },
    },
    '/fridge/{id}': {
      get: {
        tags: ['Fridge'],
        summary: 'Get a fridge entry by ID',
        security: secured,
        requestParams: { path: idParam },
        responses: {
          200: json(fridgeEntryResponse, 'Fridge entry'),
          400: error('id must be a UUID'),
          401: unauthorized,
          404: notFound,
        },
      },
      patch: {
        tags: ['Fridge'],
        summary: 'Update quantity or unit of a fridge entry',
        security: secured,
        requestParams: { path: idParam },
        requestBody: body(updateFridgeItem),
        responses: {
          200: json(fridgeEntryResponse, 'Fridge entry updated'),
          400: error('Invalid id or input'),
          401: unauthorized,
          404: notFound,
        },
      },
      delete: {
        tags: ['Fridge'],
        summary: 'Remove a single fridge entry',
        security: secured,
        requestParams: { path: idParam },
        responses: {
          204: { description: 'Fridge entry removed' },
          400: error('id must be a UUID'),
          401: unauthorized,
          404: notFound,
        },
      },
    },
    '/fridge/{id}/subtract': {
      post: {
        tags: ['Fridge'],
        summary: 'Subtract stock quantity from a fridge entry (removes entry if quantity reaches 0)',
        security: secured,
        requestParams: { path: idParam },
        requestBody: body(subtractFridgeItem),
        responses: {
          200: json(fridgeEntryResponse, 'Updated fridge entry with remaining stock'),
          204: { description: 'Fridge entry depleted and removed' },
          400: error('Invalid amount or exceeds available stock'),
          401: unauthorized,
          404: notFound,
        },
      },
    },
    '/recipes': {
      get: {
        tags: ['Recipes'],
        summary: 'List or search recipes with computed nutrition (public)',
        requestParams: { query: searchQuery },
        responses: {
          200: json(z.array(recipeResponse), 'Recipes'),
        },
      },
      post: {
        tags: ['Recipes'],
        summary: 'Create a recipe',
        security: secured,
        requestBody: body(createRecipe),
        responses: {
          201: json(recipeResponse, 'Recipe created'),
          400: error('Invalid input'),
          401: unauthorized,
        },
      },
    },
    '/recipes/{id}': {
      get: {
        tags: ['Recipes'],
        summary: 'Get a recipe by ID (public)',
        requestParams: { path: idParam },
        responses: {
          200: json(recipeResponse, 'Recipe'),
          400: error('id must be a UUID'),
          404: notFound,
        },
      },
      patch: {
        tags: ['Recipes'],
        summary: 'Update a recipe',
        security: secured,
        requestParams: { path: idParam },
        requestBody: body(updateRecipe),
        responses: {
          200: json(recipeResponse, 'Recipe updated'),
          400: error('Invalid id or input'),
          401: unauthorized,
          404: notFound,
        },
      },
      delete: {
        tags: ['Recipes'],
        summary: 'Delete a recipe',
        security: secured,
        requestParams: { path: idParam },
        responses: {
          204: { description: 'Recipe deleted' },
          400: error('id must be a UUID'),
          401: unauthorized,
          404: notFound,
        },
      },
    },
    '/custom-meals': {
      get: {
        tags: ['Custom Meals'],
        summary: 'List your logged custom meals',
        security: secured,
        responses: {
          200: json(z.array(customMealResponse), 'Custom meals'),
          401: unauthorized,
        },
      },
      post: {
        tags: ['Custom Meals'],
        summary: 'Create a custom meal from ingredients (Racik Bahan)',
        security: secured,
        requestBody: body(createCustomMeal),
        responses: {
          201: json(customMealResponse, 'Custom meal created'),
          400: error('Invalid input'),
          401: unauthorized,
        },
      },
    },
    '/custom-meals/{id}': {
      get: {
        tags: ['Custom Meals'],
        summary: 'Get a custom meal by ID',
        security: secured,
        requestParams: { path: idParam },
        responses: {
          200: json(customMealResponse, 'Custom meal'),
          400: error('id must be a UUID'),
          401: unauthorized,
          404: notFound,
        },
      },
      patch: {
        tags: ['Custom Meals'],
        summary: 'Update a custom meal',
        security: secured,
        requestParams: { path: idParam },
        requestBody: body(updateCustomMeal),
        responses: {
          200: json(customMealResponse, 'Custom meal updated'),
          400: error('Invalid id or input'),
          401: unauthorized,
          404: notFound,
        },
      },
      delete: {
        tags: ['Custom Meals'],
        summary: 'Delete a custom meal',
        security: secured,
        requestParams: { path: idParam },
        responses: {
          204: { description: 'Custom meal deleted' },
          400: error('id must be a UUID'),
          401: unauthorized,
          404: notFound,
        },
      },
    },
    '/meal-history': {
      get: {
        tags: ['Meal History'],
        summary: 'List your meal history filtered by date, date range, or meal slot',
        security: secured,
        requestParams: { query: mealHistoryListQuery },
        responses: {
          200: json(z.array(mealHistoryResponse), 'Meal history entries'),
          400: error('Invalid query parameters'),
          401: unauthorized,
        },
      },
      post: {
        tags: ['Meal History'],
        summary: 'Log a recipe, existing custom meal, or inline custom meal to your meal history',
        security: secured,
        requestBody: body(createMealHistory),
        responses: {
          201: json(mealHistoryResponse, 'Meal logged'),
          400: error('Invalid input'),
          401: unauthorized,
        },
      },
    },
    '/meal-history/summary': {
      get: {
        tags: ['Meal History'],
        summary: 'Get daily, weekly (7-day), or monthly (30-day) nutrition trends and macro targets',
        security: secured,
        requestParams: { query: mealHistorySummaryQuery },
        responses: {
          200: json(mealHistorySummaryResponse, 'Nutrition summary'),
          400: error('Invalid query parameters'),
          401: unauthorized,
        },
      },
    },
    '/meal-history/{id}': {
      get: {
        tags: ['Meal History'],
        summary: 'Get a meal history entry by ID',
        security: secured,
        requestParams: { path: idParam },
        responses: {
          200: json(mealHistoryResponse, 'Meal history entry'),
          400: error('id must be a UUID'),
          401: unauthorized,
          404: notFound,
        },
      },
      patch: {
        tags: ['Meal History'],
        summary: 'Update a meal history entry',
        security: secured,
        requestParams: { path: idParam },
        requestBody: body(updateMealHistory),
        responses: {
          200: json(mealHistoryResponse, 'Meal history entry updated'),
          400: error('Invalid id or input'),
          401: unauthorized,
          404: notFound,
        },
      },
      delete: {
        tags: ['Meal History'],
        summary: 'Delete a meal history entry',
        security: secured,
        requestParams: { path: idParam },
        responses: {
          204: { description: 'Meal history entry deleted' },
          400: error('id must be a UUID'),
          401: unauthorized,
          404: notFound,
        },
      },
    },
    '/meal-plans': {
      get: {
        tags: ['Meal Plans'],
        summary: 'List your meal plans with scaled nutrition and fridge missing-ingredient status',
        security: secured,
        responses: {
          200: json(z.array(mealPlanResponse), 'Meal plans'),
          401: unauthorized,
        },
      },
      post: {
        tags: ['Meal Plans'],
        summary: 'Create a meal plan manually',
        security: secured,
        requestBody: body(createMealPlan),
        responses: {
          201: json(mealPlanResponse, 'Meal plan created'),
          400: error('Invalid input'),
          401: unauthorized,
        },
      },
    },
    '/meal-plans/generate': {
      post: {
        tags: ['Meal Plans'],
        summary: 'Auto-generate a scaled meal plan based on calorie target, budget, and fridge stock',
        security: secured,
        requestBody: body(generateMealPlan),
        responses: {
          201: json(mealPlanResponse, 'Generated meal plan'),
          400: error('Invalid input or missing recipes'),
          401: unauthorized,
        },
      },
    },
    '/meal-plans/{id}': {
      get: {
        tags: ['Meal Plans'],
        summary: 'Get a meal plan by ID',
        security: secured,
        requestParams: { path: idParam },
        responses: {
          200: json(mealPlanResponse, 'Meal plan'),
          400: error('id must be a UUID'),
          401: unauthorized,
          404: notFound,
        },
      },
      delete: {
        tags: ['Meal Plans'],
        summary: 'Delete a meal plan and its planned meals',
        security: secured,
        requestParams: { path: idParam },
        responses: {
          204: { description: 'Meal plan deleted' },
          400: error('id must be a UUID'),
          401: unauthorized,
          404: notFound,
        },
      },
    },
    '/meal-plans/{id}/meals/{plannedMealId}': {
      patch: {
        tags: ['Meal Plans'],
        summary: 'Swap recipe or adjust portion scaling, date, or meal slot on a planned meal',
        security: secured,
        requestParams: { path: plannedMealParams },
        requestBody: body(updatePlannedMeal),
        responses: {
          200: json(plannedMealResponse, 'Updated planned meal'),
          400: error('Invalid id or input'),
          401: unauthorized,
          404: notFound,
          409: error('Cannot modify an already eaten planned meal'),
        },
      },
    },
    '/meal-plans/{id}/meals/{plannedMealId}/eat': {
      post: {
        tags: ['Meal Plans'],
        summary: 'Mark a planned meal as eaten (Catat Dimakan), log it to meal history, and optionally deduct fridge stock FIFO',
        security: secured,
        requestParams: { path: plannedMealParams },
        requestBody: body(eatPlannedMeal, false),
        responses: {
          200: json(eatPlannedMealResponse, 'Planned meal logged to meal history'),
          400: error('Invalid input or insufficient fridge stock'),
          401: unauthorized,
          404: notFound,
          409: error('Planned meal has already been logged'),
        },
      },
    },
  },
});
