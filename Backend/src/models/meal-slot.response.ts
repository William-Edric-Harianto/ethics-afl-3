import { MealSlot } from '@prisma/client';

export interface MealSlotResponse {
  id: string;
  name: string;
  createdAt: Date;
  updatedAt: Date;
}

export function toMealSlotResponse(slot: MealSlot): MealSlotResponse {
  return {
    id: slot.id,
    name: slot.name,
    createdAt: slot.createdAt,
    updatedAt: slot.updatedAt,
  };
}
