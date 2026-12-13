import { NextFunction, Request, Response } from 'express';
import { z } from 'zod';
import { toCustomMealResponse } from '../models/custom-meal.response';
import { ErrorResponse } from '../models/error.response';
import { customMealService as service } from '../services/custom-meal.service';
import { idFrom } from '../utils/params';
import { emptyBody } from '../validations/common.validation';
import { createCustomMeal, updateCustomMeal } from '../validations/custom-meal.validation';

export async function list(req: Request, res: Response, next: NextFunction) {
  const body = emptyBody.safeParse(req.body);
  if (!body.success) {
    return res.status(400).json({ error: z.prettifyError(body.error) } satisfies ErrorResponse);
  }
  try {
    const meals = await service.list(res.locals.userId);
    return res.json(meals.map(toCustomMealResponse));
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
    const meal = await service.get(res.locals.userId, id);
    if (!meal) {
      return res.status(404).json({ error: 'Custom meal not found' } satisfies ErrorResponse);
    }
    return res.json(toCustomMealResponse(meal));
  } catch (error) {
    return next(error);
  }
}

export async function create(req: Request, res: Response, next: NextFunction) {
  const input = createCustomMeal.safeParse(req.body);
  if (!input.success) {
    return res.status(400).json({ error: z.prettifyError(input.error) } satisfies ErrorResponse);
  }
  try {
    const created = await service.create(input.data);
    return res.status(201).json(toCustomMealResponse(created));
  } catch (error) {
    return next(error);
  }
}

export async function update(req: Request, res: Response, next: NextFunction) {
  const id = idFrom(req);
  if (id === null) {
    return res.status(400).json({ error: 'id must be a UUID' } satisfies ErrorResponse);
  }
  const input = updateCustomMeal.safeParse(req.body);
  if (!input.success) {
    return res.status(400).json({ error: z.prettifyError(input.error) } satisfies ErrorResponse);
  }
  try {
    const updated = await service.update(res.locals.userId, id, input.data);
    return res.json(toCustomMealResponse(updated));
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
