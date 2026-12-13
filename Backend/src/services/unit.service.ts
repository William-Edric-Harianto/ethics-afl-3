import { prisma } from '../prisma';

export const unitService = {
  list() {
    return prisma.unit.findMany({ orderBy: [{ name: 'asc' }, { id: 'asc' }] });
  },
};
