import { Prisma } from '@prisma/client';
import type { z } from 'zod';
import { prisma } from '../prisma';
import { parseDateOnlyUtc } from '../utils/params';
import type { updateUser } from '../validations/user.validation';
import { hashPassword } from './auth.service';

export const userService = {
  getProfile(userId: string) {
    return prisma.user.findUnique({
      where: { id: userId },
      include: {
        bodyCalibrations: {
          orderBy: [{ lastUpdated: 'desc' }, { createdAt: 'desc' }],
          take: 1,
        },
      },
    });
  },
  async updateProfile(userId: string, input: z.infer<typeof updateUser>) {
    const data: Prisma.UserUpdateInput = {};
    if (input.username !== undefined) {
      data.username = input.username;
    }
    if (input.password !== undefined) {
      data.passwordHash = await hashPassword(input.password);
    }
    if (input.budget !== undefined) {
      data.budget = BigInt(input.budget);
    }
    if (input.birthday !== undefined) {
      data.birthday = parseDateOnlyUtc(input.birthday);
    }
    if (input.sex !== undefined) {
      data.sex = input.sex;
    }
    return prisma.user.update({
      where: { id: userId },
      data,
      include: {
        bodyCalibrations: {
          orderBy: [{ lastUpdated: 'desc' }, { createdAt: 'desc' }],
          take: 1,
        },
      },
    });
  },
};
