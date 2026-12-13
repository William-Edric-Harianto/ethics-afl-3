import { NextFunction, Request, Response } from 'express';
import { z } from 'zod';
import { ErrorResponse } from '../models/error.response';
import { calculatorService } from '../services/calculator.service';
import { calculateCustomInput, calculateRecipeInput } from '../validations/calculator.validation';

export async function calculateRecipe(req: Request, res: Response, next: NextFunction) {
  const input = calculateRecipeInput.safeParse(req.body);
  if (!input.success) {
    return res.status(400).json({ error: z.prettifyError(input.error) } satisfies ErrorResponse);
  }
  try {
    const result = await calculatorService.calculateRecipe(input.data);
    return res.json(result);
  } catch (error) {
    return next(error);
  }
}

export async function calculateCustom(req: Request, res: Response, next: NextFunction) {
  const input = calculateCustomInput.safeParse(req.body);
  if (!input.success) {
    return res.status(400).json({ error: z.prettifyError(input.error) } satisfies ErrorResponse);
  }
  try {
    const result = await calculatorService.calculateCustom(input.data);
    return res.json(result);
  } catch (error) {
    return next(error);
  }
}
