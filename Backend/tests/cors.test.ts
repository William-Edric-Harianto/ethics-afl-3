import { test } from 'node:test';
import assert from 'node:assert/strict';
import request from 'supertest';
import app from '../src/app';

test('preflight permits the specified methods and Bearer headers before authentication', async function preflight() {
  for (const method of ['GET', 'POST', 'PUT', 'PATCH', 'DELETE', 'QUERY', 'HEAD']) {
    const response = await request(app)
      .options('/fridge')
      .set('Origin', 'https://frontend.example')
      .set('Access-Control-Request-Method', method)
      .set('Access-Control-Request-Headers', 'authorization,content-type');

    assert.equal(response.status, 204);
    assert.equal(response.headers['access-control-allow-origin'], '*');
    assert.equal(response.headers['access-control-allow-methods'], 'GET,POST,PUT,PATCH,DELETE,QUERY');
    assert.equal(response.headers['access-control-allow-headers'], 'authorization,content-type');
    assert.equal(response.headers['access-control-allow-credentials'], undefined);
  }
});

test('CORS headers accompany authentication, validation, and not-found responses', async function errorResponses() {
  process.env.JWT_SECRET = 'cors-test-secret';
  const responses = [
    await request(app).get('/fridge').set('Origin', 'https://frontend.example'),
    await request(app).post('/auth/login').set('Origin', 'https://other.example').send({}),
    await request(app).get('/missing').set('Origin', 'https://frontend.example'),
  ];

  assert.deepEqual(
    responses.map(function status(response) {
      return response.status;
    }),
    [401, 400, 404],
  );
  for (const response of responses) {
    assert.equal(response.headers['access-control-allow-origin'], '*');
    assert.equal(response.headers['access-control-allow-credentials'], undefined);
  }
});

test('OpenAPI JSON endpoint serves valid SakuGizi specification', async function servesOpenApi() {
  const response = await request(app).get('/openapi.json');
  assert.equal(response.status, 200);
  assert.equal(response.body.openapi, '3.1.0');
  assert.equal(response.body.info.title, 'SakuGizi API');
  assert.ok(response.body.paths['/auth/register']);
  assert.ok(response.body.paths['/fridge']);
  assert.ok(response.body.paths['/meal-history']);
  assert.ok(response.body.paths['/meal-plans/generate']);
});
