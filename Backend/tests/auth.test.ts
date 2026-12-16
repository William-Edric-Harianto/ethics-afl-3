import { test } from 'node:test';
import assert from 'node:assert/strict';
import request from 'supertest';
import jwt from 'jsonwebtoken';
import { Prisma, Sex } from '@prisma/client';
import app from '../src/app';
import { authService, RegisterInput } from '../src/services/auth.service';
import { fridgeService } from '../src/services/fridge.service';
import { parseDateOnlyUtc } from '../src/utils/params';

process.env.JWT_SECRET = 'test-secret';
const userId = '11111111-1111-4111-8111-111111111111';

test('registration and login validate username credentials and issue one-hour access tokens', async function validateCredentialsAndTokens(t) {
  let saved: {
    id: string;
    username: string;
    passwordHash: string;
    budget: bigint;
    birthday: Date;
    sex: Sex;
    createdAt: Date;
    updatedAt: Date;
  } | undefined;

  t.mock.method(authService, 'register', async function register(input: RegisterInput) {
    if (saved) {
      throw new Prisma.PrismaClientKnownRequestError('duplicate', { code: 'P2002', clientVersion: 'test' });
    }
    assert.equal(input.password, 'secret123');
    saved = {
      id: userId,
      username: input.username,
      passwordHash: 'hash',
      budget: BigInt(input.budget ?? 50000),
      birthday: parseDateOnlyUtc(input.birthday),
      sex: input.sex,
      createdAt: new Date(),
      updatedAt: new Date(),
    };
    return saved;
  });

  t.mock.method(authService, 'login', async function login(username: string, password: string) {
    if (username === saved?.username && password === 'secret123') {
      return saved;
    }
    return null;
  });

  const registered = await request(app)
    .post('/auth/register')
    .send({
      username: ' Rani_Sehat ',
      password: 'secret123',
      birthday: '2005-05-10',
      sex: 'FEMALE',
      budget: 45000,
    });
  assert.equal(registered.status, 201);
  assert.equal(saved?.username, 'rani_sehat');
  assert.equal(saved?.sex, 'FEMALE');
  assert.equal(saved?.budget, 45000n);
  assert.deepEqual(Object.keys(registered.body), ['accessToken']);

  const payload = jwt.verify(registered.body.accessToken, 'test-secret') as jwt.JwtPayload;
  assert.equal(payload.sub, userId);
  assert.equal(payload.exp! - payload.iat!, 3600);

  assert.equal((await request(app).post('/auth/register').send({
    username: 'rani_sehat',
    password: 'secret123',
    birthday: '2005-05-10',
    sex: 'FEMALE',
  })).status, 409);
  assert.equal((await request(app).post('/auth/login').send({ username: 'rani_sehat', password: 'wrong' })).status, 401);

  const loggedIn = await request(app)
    .post('/auth/login')
    .send({ username: 'RANI_SEHAT', password: 'secret123' });
  assert.equal(loggedIn.status, 200);
  assert.deepEqual(Object.keys(loggedIn.body), ['accessToken']);

  for (const badBody of [
    {},
    { username: 'ab', password: 'secret123', birthday: '2005-05-10', sex: 'FEMALE' },
    { username: 'bad user!', password: 'secret123', birthday: '2005-05-10', sex: 'FEMALE' },
    { username: 'rani_sehat', password: '12345', birthday: '2005-05-10', sex: 'FEMALE' },
    { username: 'rani_sehat', password: 'secret123', sex: 'FEMALE' },
    { username: 'rani_sehat', password: 'secret123', birthday: '2005-05-10' },
    { username: 'rani_sehat', password: 'secret123', birthday: '2099-01-01', sex: 'FEMALE' },
    { username: 'rani_sehat', password: 'secret123', birthday: '2005-05-10', sex: 'OTHER' },
    { username: 'rani_sehat', password: 'secret123', birthday: '2005-05-10', sex: 'FEMALE', budget: -100 },
    { username: 'rani_sehat', password: 'secret123', birthday: '2005-05-10', sex: 'FEMALE', budget: 12.5 },
    { username: 'rani_sehat', password: 'secret123', birthday: '2005-05-10', sex: 'FEMALE', extra: true },
  ]) {
    assert.equal((await request(app).post('/auth/register').send(badBody)).status, 400);
  }

  for (const badBody of [
    {},
    { username: 'ab', password: 'secret123' },
    { username: 'rani_sehat', password: '' },
    { username: 'rani_sehat', password: 'secret123', extra: true },
  ]) {
    assert.equal((await request(app).post('/auth/login').send(badBody)).status, 400);
  }
});

test('protected routes reject missing, tampered, expired, and non-expiring tokens', async function rejectInvalidTokens(t) {
  const listFridge = t.mock.method(fridgeService, 'list', async function list() {
    return [];
  });
  const expired = jwt.sign({}, 'test-secret', { subject: userId, expiresIn: -1 });
  const noExpiry = jwt.sign({}, 'test-secret', { subject: userId });
  const invalidSubject = jwt.sign({}, 'test-secret', { subject: '1', expiresIn: '1h' });
  const wrongSecret = jwt.sign({}, 'wrong-secret', { subject: userId, expiresIn: '1h' });

  for (const path of ['/users/me', '/body-calibrations', '/fridge', '/custom-meals', '/meal-history', '/meal-plans']) {
    assert.equal((await request(app).get(path)).status, 401);
  }

  for (const token of [expired, noExpiry, wrongSecret, invalidSubject, 'invalid']) {
    assert.equal((await request(app).get('/fridge').set('Authorization', `Bearer ${token}`)).status, 401);
  }
  assert.equal(listFridge.mock.calls.length, 0);
});
