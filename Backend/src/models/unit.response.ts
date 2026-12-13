import { Unit } from '@prisma/client';

export interface UnitResponse {
  id: string;
  name: string;
  createdAt: Date;
  updatedAt: Date;
}

export function toUnitResponse(unit: Unit): UnitResponse {
  return {
    id: unit.id,
    name: unit.name,
    createdAt: unit.createdAt,
    updatedAt: unit.updatedAt,
  };
}
