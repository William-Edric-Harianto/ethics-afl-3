import { NextFunction, Request, Response } from 'express';
import { z } from 'zod';
import { ErrorResponse } from '../models/error.response';
import { toUnitResponse } from '../models/unit.response';
import { unitService } from '../services/unit.service';
import { emptyBody } from '../validations/common.validation';

export async function list(req: Request, res: Response, next: NextFunction) {
  const body = emptyBody.safeParse(req.body);
  if (!body.success) {
    return res.status(400).json({ error: z.prettifyError(body.error) } satisfies ErrorResponse);
  }
  try {
    const units = await unitService.list();
    return res.json(units.map(toUnitResponse));
  } catch (error) {
    return next(error);
  }
}
