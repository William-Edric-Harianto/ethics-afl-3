import { Router } from 'express';
import * as controller from '../controllers/meal-plan.controller';

const router = Router();
router.get('/', controller.list);
router.get('/:id', controller.get);
router.post('/', controller.create);
router.post('/generate', controller.generate);
router.patch('/:id/meals/:plannedMealId', controller.updateMeal);
router.post('/:id/meals/:plannedMealId/eat', controller.eatMeal);
router.delete('/:id', controller.remove);

export default router;
