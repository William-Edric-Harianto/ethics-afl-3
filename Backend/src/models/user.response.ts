import { BodyCalibration, Sex, User } from '@prisma/client';
import { bigIntToNumber, calculateAge, formatDateOnlyUtc } from '../utils/params';
import { BodyCalibrationResponse, toBodyCalibrationResponse } from './body-calibration.response';

export interface UserResponse {
  id: string;
  username: string;
  budget: number;
  birthday: string;
  sex: Sex;
  age: number;
  latestCalibration: BodyCalibrationResponse | null;
  createdAt: Date;
  updatedAt: Date;
}

export function toUserResponse(
  user: User & { bodyCalibrations?: BodyCalibration[] },
): UserResponse {
  const latest = user.bodyCalibrations && user.bodyCalibrations.length > 0
    ? toBodyCalibrationResponse(user.bodyCalibrations[0])
    : null;
  return {
    id: user.id,
    username: user.username,
    budget: bigIntToNumber(user.budget),
    birthday: formatDateOnlyUtc(user.birthday),
    sex: user.sex,
    age: calculateAge(user.birthday),
    latestCalibration: latest,
    createdAt: user.createdAt,
    updatedAt: user.updatedAt,
  };
}
