import { NextFunction, Request, Response } from 'express';
import { z } from 'zod';
import { ErrorResponse } from '../models/error.response';
import { toRecipeResponse } from '../models/recipe.response';
import { recipeService as service } from '../services/recipe.service';
import { idFrom } from '../utils/params';
import { emptyBody } from '../validations/common.validation';
import { createRecipe, updateRecipe } from '../validations/recipe.validation';

export async function list(req: Request, res: Response, next: NextFunction) {
  const body = emptyBody.safeParse(req.body);
  if (!body.success) {
    return res.status(400).json({ error: z.prettifyError(body.error) } satisfies ErrorResponse);
  }
  const search = typeof req.query.search === 'string' ? req.query.search : undefined;
  try {
    const recipes = await service.list(search);
    return res.json(recipes.map(function mapRecipe(recipe) {
      return toRecipeResponse(recipe);
    }));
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
    const recipe = await service.get(id);
    if (!recipe) {
      return res.status(404).json({ error: 'Recipe not found' } satisfies ErrorResponse);
    }
    return res.json(toRecipeResponse(recipe));
  } catch (error) {
    return next(error);
  }
}

export async function create(req: Request, res: Response, next: NextFunction) {
  const input = createRecipe.safeParse(req.body);
  if (!input.success) {
    return res.status(400).json({ error: z.prettifyError(input.error) } satisfies ErrorResponse);
  }
  try {
    const created = await service.create(input.data);
    return res.status(201).json(toRecipeResponse(created));
  } catch (error) {
    return next(error);
  }
}

export async function update(req: Request, res: Response, next: NextFunction) {
  const id = idFrom(req);
  if (id === null) {
    return res.status(400).json({ error: 'id must be a UUID' } satisfies ErrorResponse);
  }
  const input = updateRecipe.safeParse(req.body);
  if (!input.success) {
    return res.status(400).json({ error: z.prettifyError(input.error) } satisfies ErrorResponse);
  }
  try {
    const updated = await service.update(id, input.data);
    return res.json(toRecipeResponse(updated));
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
