import { Router } from 'express';
import * as controller from '../controllers/body-calibration.controller';

const router = Router();
router.get('/', controller.list);
router.get('/latest', controller.getLatest);
router.get('/:id', controller.get);
router.post('/', controller.create);
router.patch('/:id', controller.update);
router.delete('/', controller.clearAll);
router.delete('/:id', controller.remove);

export default router;
