import { NextFunction, Request, Response } from 'express';
import { z } from 'zod';
import { ErrorResponse } from '../models/error.response';
import { toMealHistoryResponse } from '../models/meal-history.response';
import { toMealPlanResponse, toPlannedMealResponse } from '../models/meal-plan.response';
import { fridgeService } from '../services/fridge.service';
import { mealPlanService as service } from '../services/meal-plan.service';
import { idFrom } from '../utils/params';
import { emptyBody } from '../validations/common.validation';
import {
  createMealPlan,
  eatPlannedMeal,
  generateMealPlan,
  updatePlannedMeal,
} from '../validations/meal-plan.validation';

export async function list(req: Request, res: Response, next: NextFunction) {
  const body = emptyBody.safeParse(req.body);
  if (!body.success) {
    return res.status(400).json({ error: z.prettifyError(body.error) } satisfies ErrorResponse);
  }
  try {
    const [plans, availability] = await Promise.all([
      service.list(res.locals.userId),
      fridgeService.getAvailabilityMap(res.locals.userId),
    ]);
    return res.json(plans.map(function mapPlan(plan) {
      return toMealPlanResponse(plan, availability);
    }));
  } catch (error) {
    return next(error);
  }
}

export async function get(req: Request, res: Response, next: NextFunction) {
  const body = emptyBody.safeParse(req.body);
  if (!body.success) {
    return res.status(400).json({ error: z.prettifyError(body.error) } satisfies ErrorResponse);
  }
  const id = idFrom(req);
  if (id === null) {
    return res.status(400).json({ error: 'id must be a UUID' } satisfies ErrorResponse);
  }
  try {
    const [plan, availability] = await Promise.all([
      service.get(res.locals.userId, id),
      fridgeService.getAvailabilityMap(res.locals.userId),
    ]);
    if (!plan) {
      return res.status(404).json({ error: 'Meal plan not found' } satisfies ErrorResponse);
    }
    return res.json(toMealPlanResponse(plan, availability));
  } catch (error) {
    return next(error);
  }
}

export async function create(req: Request, res: Response, next: NextFunction) {
  const input = createMealPlan.safeParse(req.body);
  if (!input.success) {
    return res.status(400).json({ error: z.prettifyError(input.error) } satisfies ErrorResponse);
  }
  try {
    const [created, availability] = await Promise.all([
      service.create(res.locals.userId, input.data),
      fridgeService.getAvailabilityMap(res.locals.userId),
    ]);
    return res.status(201).json(toMealPlanResponse(created, availability));
  } catch (error) {
    return next(error);
  }
}

export async function generate(req: Request, res: Response, next: NextFunction) {
  const input = generateMealPlan.safeParse(req.body);
  if (!input.success) {
    return res.status(400).json({ error: z.prettifyError(input.error) } satisfies ErrorResponse);
  }
  try {
    const [created, availability] = await Promise.all([
      service.generate(res.locals.userId, input.data),
      fridgeService.getAvailabilityMap(res.locals.userId),
    ]);
    return res.status(201).json(toMealPlanResponse(created, availability));
  } catch (error) {
    return next(error);
  }
}

export async function updateMeal(req: Request, res: Response, next: NextFunction) {
  const planId = idFrom(req, 'id');
  if (planId === null) {
    return res.status(400).json({ error: 'id must be a UUID' } satisfies ErrorResponse);
  }
  const plannedMealId = idFrom(req, 'plannedMealId');
  if (plannedMealId === null) {
    return res.status(400).json({ error: 'plannedMealId must be a UUID' } satisfies ErrorResponse);
  }
  const input = updatePlannedMeal.safeParse(req.body);
  if (!input.success) {
    return res.status(400).json({ error: z.prettifyError(input.error) } satisfies ErrorResponse);
  }
  try {
    const [updated, availability] = await Promise.all([
      service.updatePlannedMeal(res.locals.userId, planId, plannedMealId, input.data),
      fridgeService.getAvailabilityMap(res.locals.userId),
    ]);
    return res.json(toPlannedMealResponse(updated, availability));
  } catch (error) {
    return next(error);
  }
}

export async function eatMeal(req: Request, res: Response, next: NextFunction) {
  const planId = idFrom(req, 'id');
  if (planId === null) {
    return res.status(400).json({ error: 'id must be a UUID' } satisfies ErrorResponse);
  }
  const plannedMealId = idFrom(req, 'plannedMealId');
  if (plannedMealId === null) {
    return res.status(400).json({ error: 'plannedMealId must be a UUID' } satisfies ErrorResponse);
  }
  const input = eatPlannedMeal.safeParse(req.body);
  if (!input.success) {
    return res.status(400).json({ error: z.prettifyError(input.error) } satisfies ErrorResponse);
  }
  try {
    const result = await service.eatPlannedMeal(res.locals.userId, planId, plannedMealId, input.data);
    const availability = await fridgeService.getAvailabilityMap(res.locals.userId);
    return res.json({
      plannedMeal: toPlannedMealResponse(result.plannedMeal, availability),
      mealHistory: toMealHistoryResponse(result.mealHistory),
    });
  } catch (error) {
    return next(error);
  }
}

export async function remove(req: Request, res: Response, next: NextFunction) {
  const body = emptyBody.safeParse(req.body);
  if (!body.success) {
    return res.status(400).json({ error: z.prettifyError(body.error) } satisfies ErrorResponse);
  }
  const id = idFrom(req);
  if (id === null) {
    return res.status(400).json({ error: 'id must be a UUID' } satisfies ErrorResponse);
  }
  try {
    await service.remove(res.locals.userId, id);
    return res.status(204).end();
  } catch (error) {
    return next(error);
  }
}
