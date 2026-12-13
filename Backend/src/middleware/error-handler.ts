import { Prisma } from '@prisma/client';
import { ErrorRequestHandler } from 'express';
import { HttpError } from '../errors/http-error';
import { ErrorResponse } from '../models/error.response';

export const errorHandler: ErrorRequestHandler = function errorHandler(error, _req, res, _next) {
  if (error instanceof HttpError) {
    res.status(error.statusCode).json({ error: error.message } satisfies ErrorResponse);
    return;
  }
  if (error instanceof Prisma.PrismaClientKnownRequestError) {
    if (error.code === 'P2025') {
      res.status(404).json({ error: 'Resource not found' } satisfies ErrorResponse);
      return;
    }
    if (error.code === 'P2002') {
      res.status(409).json({ error: 'Resource already exists' } satisfies ErrorResponse);
      return;
    }
    if (error.code === 'P2003') {
      res.status(400).json({ error: 'Referenced resource does not exist' } satisfies ErrorResponse);
      return;
    }
  }
  if (error instanceof SyntaxError && 'body' in error) {
    res.status(400).json({ error: 'Invalid JSON body' } satisfies ErrorResponse);
    return;
  }
  if (error?.type === 'entity.too.large') {
    res.status(413).json({ error: 'Request body is too large' } satisfies ErrorResponse);
    return;
  }
  console.error(error);
  res.status(500).json({ error: 'Internal server error' } satisfies ErrorResponse);
};
