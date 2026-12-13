import { Router } from 'express';
import * as controller from '../controllers/calculator.controller';

const router = Router();
router.post('/recipe', controller.calculateRecipe);
router.post('/custom', controller.calculateCustom);

export default router;
