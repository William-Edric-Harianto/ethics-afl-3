import { UnitValue } from '../constants/enums';

export { UNIT, UNITS } from '../constants/enums';
export type UnitResponse = UnitValue;

export function toUnitResponse(unit: UnitValue): UnitResponse {
  return unit;
}
