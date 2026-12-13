import { NextFunction, Request, Response } from 'express';
import { z } from 'zod';
import { ErrorResponse } from '../models/error.response';
import { toFridgeEntryResponse, toFridgeListResponse } from '../models/fridge.response';
import { fridgeService as service } from '../services/fridge.service';
import { idFrom } from '../utils/params';
import { emptyBody } from '../validations/common.validation';
import {
  addFridgeItem,
  subtractFridgeItem,
  updateFridgeItem,
} from '../validations/fridge.validation';

export async function list(req: Request, res: Response, next: NextFunction) {
  const body = emptyBody.safeParse(req.body);
  if (!body.success) {
    return res.status(400).json({ error: z.prettifyError(body.error) } satisfies ErrorResponse);
  }
  const search = typeof req.query.search === 'string' ? req.query.search : undefined;
  try {
    const entries = await service.list(res.locals.userId, search);
    return res.json(toFridgeListResponse(entries));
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
      return res.status(404).json({ error: 'Fridge item not found' } satisfies ErrorResponse);
    }
    return res.json(toFridgeEntryResponse(entry));
  } catch (error) {
    return next(error);
  }
}

export async function add(req: Request, res: Response, next: NextFunction) {
  const input = addFridgeItem.safeParse(req.body);
  if (!input.success) {
    return res.status(400).json({ error: z.prettifyError(input.error) } satisfies ErrorResponse);
  }
  try {
    const saved = await service.add(res.locals.userId, input.data);
    return res.status(201).json(toFridgeEntryResponse(saved));
  } catch (error) {
    return next(error);
  }
}

export async function update(req: Request, res: Response, next: NextFunction) {
  const id = idFrom(req);
  if (id === null) {
    return res.status(400).json({ error: 'id must be a UUID' } satisfies ErrorResponse);
  }
  const input = updateFridgeItem.safeParse(req.body);
  if (!input.success) {
    return res.status(400).json({ error: z.prettifyError(input.error) } satisfies ErrorResponse);
  }
  try {
    const updated = await service.update(res.locals.userId, id, input.data);
    return res.json(toFridgeEntryResponse(updated));
  } catch (error) {
    return next(error);
  }
}

export async function subtract(req: Request, res: Response, next: NextFunction) {
  const id = idFrom(req);
  if (id === null) {
    return res.status(400).json({ error: 'id must be a UUID' } satisfies ErrorResponse);
  }
  const input = subtractFridgeItem.safeParse(req.body);
  if (!input.success) {
    return res.status(400).json({ error: z.prettifyError(input.error) } satisfies ErrorResponse);
  }
  try {
    const remaining = await service.subtract(res.locals.userId, id, input.data.amount);
    if (!remaining) {
      return res.status(204).end();
    }
    return res.json(toFridgeEntryResponse(remaining));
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

export async function clearAll(req: Request, res: Response, next: NextFunction) {
  const body = emptyBody.safeParse(req.body);
  if (!body.success) {
    return res.status(400).json({ error: z.prettifyError(body.error) } satisfies ErrorResponse);
  }
  try {
    await service.clearAll(res.locals.userId);
    return res.status(204).end();
  } catch (error) {
    return next(error);
  }
}
