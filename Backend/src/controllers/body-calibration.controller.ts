import { NextFunction, Request, Response } from 'express';
import { z } from 'zod';
import { toBodyCalibrationResponse } from '../models/body-calibration.response';
import { ErrorResponse } from '../models/error.response';
import { bodyCalibrationService as service } from '../services/body-calibration.service';
import { idFrom } from '../utils/params';
import {
  createBodyCalibration,
  updateBodyCalibration,
} from '../validations/body-calibration.validation';
import { emptyBody } from '../validations/common.validation';

export async function list(req: Request, res: Response, next: NextFunction) {
  const body = emptyBody.safeParse(req.body);
  if (!body.success) {
    return res.status(400).json({ error: z.prettifyError(body.error) } satisfies ErrorResponse);
  }
  try {
    const records = await service.list(res.locals.userId);
    return res.json(records.map(toBodyCalibrationResponse));
  } catch (error) {
    return next(error);
  }
}

export async function getLatest(req: Request, res: Response, next: NextFunction) {
  const body = emptyBody.safeParse(req.body);
  if (!body.success) {
    return res.status(400).json({ error: z.prettifyError(body.error) } satisfies ErrorResponse);
  }
  try {
    const latest = await service.getLatest(res.locals.userId);
    if (!latest) {
      return res.status(404).json({ error: 'Body calibration not found' } satisfies ErrorResponse);
    }
    return res.json(toBodyCalibrationResponse(latest));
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
    const record = await service.get(res.locals.userId, id);
    if (!record) {
      return res.status(404).json({ error: 'Body calibration not found' } satisfies ErrorResponse);
    }
    return res.json(toBodyCalibrationResponse(record));
  } catch (error) {
    return next(error);
  }
}

export async function create(req: Request, res: Response, next: NextFunction) {
  const input = createBodyCalibration.safeParse(req.body);
  if (!input.success) {
    return res.status(400).json({ error: z.prettifyError(input.error) } satisfies ErrorResponse);
  }
  try {
    const created = await service.create(res.locals.userId, input.data);
    return res.status(201).json(toBodyCalibrationResponse(created));
  } catch (error) {
    return next(error);
  }
}

export async function update(req: Request, res: Response, next: NextFunction) {
  const id = idFrom(req);
  if (id === null) {
    return res.status(400).json({ error: 'id must be a UUID' } satisfies ErrorResponse);
  }
  const input = updateBodyCalibration.safeParse(req.body);
  if (!input.success) {
    return res.status(400).json({ error: z.prettifyError(input.error) } satisfies ErrorResponse);
  }
  try {
    const updated = await service.update(res.locals.userId, id, input.data);
    return res.json(toBodyCalibrationResponse(updated));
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
