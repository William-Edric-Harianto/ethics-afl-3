import { Router } from 'express';
import * as controller from '../controllers/ingredient.controller';
import { authenticate } from '../middleware/auth';

const router = Router();
router.get('/', controller.list);
router.get('/:id', controller.get);
router.post('/', authenticate, controller.create);
router.patch('/:id', authenticate, controller.update);
router.delete('/:id', authenticate, controller.remove);

export default router;
