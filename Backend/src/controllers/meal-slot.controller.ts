import { NextFunction, Request, Response } from 'express';
import { z } from 'zod';
import { ErrorResponse } from '../models/error.response';
import { toMealSlotResponse } from '../models/meal-slot.response';
import { mealSlotService } from '../services/meal-slot.service';
import { emptyBody } from '../validations/common.validation';

export async function list(req: Request, res: Response, next: NextFunction) {
  const body = emptyBody.safeParse(req.body);
  if (!body.success) {
    return res.status(400).json({ error: z.prettifyError(body.error) } satisfies ErrorResponse);
  }
  try {
    const slots = await mealSlotService.list();
    return res.json(slots.map(toMealSlotResponse));
  } catch (error) {
    return next(error);
  }
}
