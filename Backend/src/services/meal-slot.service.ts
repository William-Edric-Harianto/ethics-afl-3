import { prisma } from '../prisma';

export const mealSlotService = {
  list() {
    return prisma.mealSlot.findMany({ orderBy: [{ createdAt: 'asc' }, { id: 'asc' }] });
  },
};
