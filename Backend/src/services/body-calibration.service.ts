import type { z } from 'zod';
import { HttpError } from '../errors/http-error';
import { prisma } from '../prisma';
import {
  calculateBmr,
  calculateTdeeActual,
  calculateTdeeEstimate,
} from '../utils/nutrition';
import { calculateAge } from '../utils/params';
import type {
  createBodyCalibration,
  updateBodyCalibration,
} from '../validations/body-calibration.validation';

export const bodyCalibrationService = {
  list(userId: string) {
    return prisma.bodyCalibration.findMany({
      where: { userId },
      orderBy: [{ lastUpdated: 'desc' }, { createdAt: 'desc' }],
    });
  },
  getLatest(userId: string) {
    return prisma.bodyCalibration.findFirst({
      where: { userId },
      orderBy: [{ lastUpdated: 'desc' }, { createdAt: 'desc' }],
    });
  },
  get(userId: string, id: string) {
    return prisma.bodyCalibration.findFirst({ where: { id, userId } });
  },
  async create(userId: string, input: z.infer<typeof createBodyCalibration>) {
    const user = await prisma.user.findUnique({
      where: { id: userId },
      select: { birthday: true, sex: true },
    });
    if (!user) {
      throw new HttpError(404, 'User not found');
    }

    const age = calculateAge(user.birthday);
    const bmrEstimate = calculateBmr({
      sex: user.sex,
      age,
      weight: input.weight,
      height: input.height,
    });
    const tdeeEstimate = calculateTdeeEstimate(bmrEstimate, input.activityLevel);
    const tdeeActual = input.tdeeActual !== undefined
      ? Math.max(800, Math.round(input.tdeeActual))
      : calculateTdeeActual(tdeeEstimate, input.tdeeCalibration ?? 0);

    return prisma.bodyCalibration.create({
      data: {
        height: input.height,
        weight: input.weight,
        activityLevel: input.activityLevel,
        bmrEstimate,
        tdeeEstimate,
        tdeeActual,
        targetGoal: input.targetGoal,
        lastUpdated: new Date(),
        userId,
      },
    });
  },
  async update(userId: string, id: string, input: z.infer<typeof updateBodyCalibration>) {
    const [existing, user] = await Promise.all([
      prisma.bodyCalibration.findFirst({ where: { id, userId } }),
      prisma.user.findUnique({ where: { id: userId }, select: { birthday: true, sex: true } }),
    ]);
    if (!existing) {
      throw new HttpError(404, 'Body calibration not found');
    }
    if (!user) {
      throw new HttpError(404, 'User not found');
    }

    const age = calculateAge(user.birthday);
    const height = input.height ?? existing.height;
    const weight = input.weight ?? existing.weight;
    const activityLevel = input.activityLevel ?? existing.activityLevel;
    const targetGoal = input.targetGoal ?? existing.targetGoal;

    const bmrEstimate = calculateBmr({ sex: user.sex, age, weight, height });
    const tdeeEstimate = calculateTdeeEstimate(bmrEstimate, activityLevel);

    let tdeeActual: number;
    if (input.tdeeActual !== undefined) {
      tdeeActual = Math.max(800, Math.round(input.tdeeActual));
    } else if (input.tdeeCalibration !== undefined) {
      tdeeActual = calculateTdeeActual(tdeeEstimate, input.tdeeCalibration);
    } else {
      const previousOffset = existing.tdeeActual - existing.tdeeEstimate;
      tdeeActual = calculateTdeeActual(tdeeEstimate, previousOffset);
    }

    return prisma.bodyCalibration.update({
      where: { id: existing.id },
      data: {
        height,
        weight,
        activityLevel,
        bmrEstimate,
        tdeeEstimate,
        tdeeActual,
        targetGoal,
        lastUpdated: new Date(),
      },
    });
  },
  async remove(userId: string, id: string) {
    const existing = await prisma.bodyCalibration.findFirst({ where: { id, userId } });
    if (!existing) {
      throw new HttpError(404, 'Body calibration not found');
    }
    return prisma.bodyCalibration.delete({ where: { id: existing.id } });
  },
  clearAll(userId: string) {
    return prisma.bodyCalibration.deleteMany({ where: { userId } });
  },
};
