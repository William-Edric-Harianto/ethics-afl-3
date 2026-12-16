export const UNIT = {
  GRAM: 'gram',
  MILITER: 'militer',
} as const;

export type UnitValue = (typeof UNIT)[keyof typeof UNIT];

export const UNITS = [UNIT.GRAM, UNIT.MILITER] as const;

export const SEX = {
  MALE: 'MALE',
  FEMALE: 'FEMALE',
} as const;

export type SexValue = (typeof SEX)[keyof typeof SEX];

export const SEXES = [SEX.MALE, SEX.FEMALE] as const;
