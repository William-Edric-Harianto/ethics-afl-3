import { UNITS, UnitValue } from '../constants/enums';

export const unitService = {
  list(): UnitValue[] {
    return [...UNITS];
  },
};
