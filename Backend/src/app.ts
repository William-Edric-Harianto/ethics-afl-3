import path from 'node:path';
import cors from 'cors';
import express, { Request, Response } from 'express';
import swaggerUi from 'swagger-ui-express';
import { authenticate } from './middleware/auth';
import { errorHandler } from './middleware/error-handler';
import { ErrorResponse } from './models/error.response';
import { openApiDocument } from './openapi';
import authRoutes from './routes/auth.routes';
import bodyCalibrationRoutes from './routes/body-calibration.routes';
import calculatorRoutes from './routes/calculator.routes';
import customMealRoutes from './routes/custom-meal.routes';
import fridgeRoutes from './routes/fridge.routes';
import ingredientRoutes from './routes/ingredient.routes';
import mealHistoryRoutes from './routes/meal-history.routes';
import mealPlanRoutes from './routes/meal-plan.routes';
import mealSlotRoutes from './routes/meal-slot.routes';
import recipeRoutes from './routes/recipe.routes';
import unitRoutes from './routes/unit.routes';
import userRoutes from './routes/user.routes';

const app = express();

app.use(cors({
  methods: ['GET', 'POST', 'PUT', 'PATCH', 'DELETE', 'QUERY'],
}));
app.use(express.json());
app.use('/images', express.static(path.resolve(__dirname, '../public/images')));

app.get('/openapi.json', function openApiJson(_req: Request, res: Response) {
  res.json(openApiDocument);
});
app.use('/docs', swaggerUi.serve, swaggerUi.setup(openApiDocument));

app.use('/auth', authRoutes);
app.use('/units', unitRoutes);
app.use('/meal-slots', mealSlotRoutes);
app.use('/ingredients', ingredientRoutes);
app.use('/recipes', recipeRoutes);
app.use('/calculator', calculatorRoutes);

app.use('/users', authenticate, userRoutes);
app.use('/body-calibrations', authenticate, bodyCalibrationRoutes);
app.use('/fridge', authenticate, fridgeRoutes);
app.use('/custom-meals', authenticate, customMealRoutes);
app.use('/meal-history', authenticate, mealHistoryRoutes);
app.use('/meal-plans', authenticate, mealPlanRoutes);

app.use(function notFound(_req: Request, res: Response) {
  res.status(404).json({ error: 'Route not found' } satisfies ErrorResponse);
});

app.use(errorHandler);

export default app;
