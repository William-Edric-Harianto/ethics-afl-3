import { Router } from 'express';
import * as controller from '../controllers/fridge.controller';

const router = Router();
router.get('/', controller.list);
router.get('/:id', controller.get);
router.post('/', controller.add);
router.patch('/:id', controller.update);
router.post('/:id/subtract', controller.subtract);
router.delete('/', controller.clearAll);
router.delete('/:id', controller.remove);

export default router;
