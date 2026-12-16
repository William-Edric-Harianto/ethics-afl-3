import { Request } from 'express';
import { z } from 'zod';

export function idFrom(req: Request, paramName = 'id'): string | null {
  const parsed = z.uuid().safeParse(req.params[paramName]);
  if (!parsed.success) {
    return null;
  }
  return parsed.data;
}

export function roundOne(value: number): number {
  return Math.round(value * 10) / 10;
}

export function roundTwo(value: number): number {
  return Math.round(value * 100) / 100;
}

export function bigIntToNumber(value: bigint | number): number {
  return Number(value);
}

export function parseDateOnlyUtc(dateStr: string): Date {
  return new Date(`${dateStr}T00:00:00.000Z`);
}

export function formatDateOnlyUtc(date: Date): string {
  return date.toISOString().slice(0, 10);
}

export function addUtcDays(date: Date, days: number): Date {
  const result = new Date(date.getTime());
  result.setUTCDate(result.getUTCDate() + days);
  return result;
}

export function calculateAge(birthday: Date, referenceDate: Date = new Date()): number {
  let age = referenceDate.getUTCFullYear() - birthday.getUTCFullYear();
  const monthDiff = referenceDate.getUTCMonth() - birthday.getUTCMonth();
  if (monthDiff < 0 || (monthDiff === 0 && referenceDate.getUTCDate() < birthday.getUTCDate())) {
    age -= 1;
  }
  return age;
}
