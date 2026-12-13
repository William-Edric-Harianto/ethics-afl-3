import { Prisma } from '@prisma/client';
import { NextFunction, Request, Response } from 'express';
import { z } from 'zod';
import { ErrorResponse } from '../models/error.response';
import { toUserResponse } from '../models/user.response';
import { userService } from '../services/user.service';
import { emptyBody } from '../validations/common.validation';
import { updateUser } from '../validations/user.validation';

export async function getMe(req: Request, res: Response, next: NextFunction) {
  const body = emptyBody.safeParse(req.body);
  if (!body.success) {
    return res.status(400).json({ error: z.prettifyError(body.error) } satisfies ErrorResponse);
  }
  try {
    const user = await userService.getProfile(res.locals.userId);
    if (!user) {
      return res.status(404).json({ error: 'User not found' } satisfies ErrorResponse);
    }
    return res.json(toUserResponse(user));
  } catch (error) {
    return next(error);
  }
}

export async function updateMe(req: Request, res: Response, next: NextFunction) {
  const input = updateUser.safeParse(req.body);
  if (!input.success) {
    return res.status(400).json({ error: z.prettifyError(input.error) } satisfies ErrorResponse);
  }
  try {
    const updated = await userService.updateProfile(res.locals.userId, input.data);
    return res.json(toUserResponse(updated));
  } catch (error) {
    if (error instanceof Prisma.PrismaClientKnownRequestError && error.code === 'P2002') {
      return res.status(409).json({ error: 'Username is already registered' } satisfies ErrorResponse);
    }
    return next(error);
  }
}
