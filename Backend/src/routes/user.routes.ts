import { Router } from 'express';
import * as controller from '../controllers/user.controller';

const router = Router();
router.get('/me', controller.getMe);
router.patch('/me', controller.updateMe);

export default router;
