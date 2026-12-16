import { test } from 'node:test';
import assert from 'node:assert/strict';
import bcrypt from 'bcryptjs';
import { prisma } from '../src/prisma';
import { authService } from '../src/services/auth.service';

test('password hashing verifies all bytes and upgrades legacy hashes', async function verifyAndUpgradePasswordHashes() {
  let user = { id: '11111111-1111-4111-8111-111111111111', username: 'nadia_sehat', passwordHash: '' };
  prisma.user.create = (async function createUser({ data }: { data: Partial<typeof user> }) {
    user = { ...user, ...data };
    return user;
  }) as unknown as typeof prisma.user.create;
  prisma.user.findUnique = (async function findUser() {
    return user;
  }) as unknown as typeof prisma.user.findUnique;
  prisma.user.updateMany = (async function updateUsers({ data }: { data: Partial<typeof user> }) {
    user = { ...user, ...data };
    return { count: 1 };
  }) as unknown as typeof prisma.user.updateMany;

  for (const password of ['x'.repeat(72) + 'original', '🔑'.repeat(100), 'a'.repeat(10000)]) {
    await authService.register({
      username: user.username,
      password,
      birthday: '2003-05-15',
      sex: 'FEMALE',
    });
    assert.ok(user.passwordHash.startsWith('sha256:$2'));
    assert.ok(await authService.login(user.username, password));
    assert.equal(await authService.login(user.username, password + 'different'), null);
  }

  user.passwordHash = await bcrypt.hash('oldpassword', 10);
  assert.equal(await authService.login(user.username, 'wrongpassword'), null);
  assert.ok(await authService.login(user.username, 'oldpassword'));
  assert.ok(user.passwordHash.startsWith('sha256:$2'));
  assert.ok(await authService.login(user.username, 'oldpassword'));

  user.passwordHash = await bcrypt.hash('x'.repeat(72), 10);
  assert.equal(await authService.login(user.username, 'x'.repeat(72) + 'other'), null);
  assert.ok(user.passwordHash.startsWith('$2'));
});
