import { Router } from 'express';
import * as controller from '../controllers/meal-slot.controller';

const router = Router();
router.get('/', controller.list);

export default router;
