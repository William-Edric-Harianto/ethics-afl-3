import { NextFunction, Request, Response } from 'express';
import { z } from 'zod';
import { ErrorResponse } from '../models/error.response';
import { toIngredientResponse } from '../models/ingredient.response';
import { ingredientService as service } from '../services/ingredient.service';
import { idFrom } from '../utils/params';
import { emptyBody } from '../validations/common.validation';
import { createIngredient, updateIngredient } from '../validations/ingredient.validation';

export async function list(req: Request, res: Response, next: NextFunction) {
  const body = emptyBody.safeParse(req.body);
  if (!body.success) {
    return res.status(400).json({ error: z.prettifyError(body.error) } satisfies ErrorResponse);
  }
  const search = typeof req.query.search === 'string' ? req.query.search : undefined;
  try {
    const items = await service.list(search);
    return res.json(items.map(toIngredientResponse));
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
    const item = await service.get(id);
    if (!item) {
      return res.status(404).json({ error: 'Ingredient not found' } satisfies ErrorResponse);
    }
    return res.json(toIngredientResponse(item));
  } catch (error) {
    return next(error);
  }
}

export async function create(req: Request, res: Response, next: NextFunction) {
  const input = createIngredient.safeParse(req.body);
  if (!input.success) {
    return res.status(400).json({ error: z.prettifyError(input.error) } satisfies ErrorResponse);
  }
  try {
    const created = await service.create(input.data);
    return res.status(201).json(toIngredientResponse(created));
  } catch (error) {
    return next(error);
  }
}

export async function update(req: Request, res: Response, next: NextFunction) {
  const id = idFrom(req);
  if (id === null) {
    return res.status(400).json({ error: 'id must be a UUID' } satisfies ErrorResponse);
  }
  const input = updateIngredient.safeParse(req.body);
  if (!input.success) {
    return res.status(400).json({ error: z.prettifyError(input.error) } satisfies ErrorResponse);
  }
  try {
    const updated = await service.update(id, input.data);
    return res.json(toIngredientResponse(updated));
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
    await service.remove(id);
    return res.status(204).end();
  } catch (error) {
    return next(error);
  }
}
