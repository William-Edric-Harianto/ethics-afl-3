import { NextFunction, Request, Response } from 'express';
import { z } from 'zod';
import { ErrorResponse } from '../models/error.response';
import { toMealHistoryResponse } from '../models/meal-history.response';
import { mealHistoryService as service } from '../services/meal-history.service';
import { idFrom } from '../utils/params';
import { emptyBody } from '../validations/common.validation';
import {
  createMealHistory,
  mealHistoryListQuery,
  mealHistorySummaryQuery,
  updateMealHistory,
} from '../validations/meal-history.validation';

export async function list(req: Request, res: Response, next: NextFunction) {
  const body = emptyBody.safeParse(req.body);
  if (!body.success) {
    return res.status(400).json({ error: z.prettifyError(body.error) } satisfies ErrorResponse);
  }
  const query = mealHistoryListQuery.safeParse(req.query);
  if (!query.success) {
    return res.status(400).json({ error: z.prettifyError(query.error) } satisfies ErrorResponse);
  }
  try {
    const entries = await service.list(res.locals.userId, query.data);
    return res.json(entries.map(toMealHistoryResponse));
  } catch (error) {
    return next(error);
  }
}

export async function summary(req: Request, res: Response, next: NextFunction) {
  const body = emptyBody.safeParse(req.body);
  if (!body.success) {
    return res.status(400).json({ error: z.prettifyError(body.error) } satisfies ErrorResponse);
  }
  const query = mealHistorySummaryQuery.safeParse(req.query);
  if (!query.success) {
    return res.status(400).json({ error: z.prettifyError(query.error) } satisfies ErrorResponse);
  }
  try {
    const report = await service.summary(res.locals.userId, query.data);
    return res.json(report);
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
    const entry = await service.get(res.locals.userId, id);
    if (!entry) {
      return res.status(404).json({ error: 'Meal history entry not found' } satisfies ErrorResponse);
    }
    return res.json(toMealHistoryResponse(entry));
  } catch (error) {
    return next(error);
  }
}

export async function create(req: Request, res: Response, next: NextFunction) {
  const input = createMealHistory.safeParse(req.body);
  if (!input.success) {
    return res.status(400).json({ error: z.prettifyError(input.error) } satisfies ErrorResponse);
  }
  try {
    const created = await service.create(res.locals.userId, input.data);
    return res.status(201).json(toMealHistoryResponse(created));
  } catch (error) {
    return next(error);
  }
}

export async function update(req: Request, res: Response, next: NextFunction) {
  const id = idFrom(req);
  if (id === null) {
    return res.status(400).json({ error: 'id must be a UUID' } satisfies ErrorResponse);
  }
  const input = updateMealHistory.safeParse(req.body);
  if (!input.success) {
    return res.status(400).json({ error: z.prettifyError(input.error) } satisfies ErrorResponse);
  }
  try {
    const updated = await service.update(res.locals.userId, id, input.data);
    return res.json(toMealHistoryResponse(updated));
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
