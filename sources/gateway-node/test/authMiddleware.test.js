const test = require('node:test');
const assert = require('node:assert/strict');
const authMiddleware = require('../src/middleware/authMiddleware');

function mockRes() {
  return {
    statusCode: null,
    body: null,
    status(code) {
      this.statusCode = code;
      return this;
    },
    json(payload) {
      this.body = payload;
      return this;
    },
  };
}

test('authMiddleware responde 401 si no hay header Authorization', async () => {
  const req = { headers: {} };
  const res = mockRes();
  let nextCalled = false;

  await authMiddleware(req, res, () => {
    nextCalled = true;
  });

  assert.equal(nextCalled, false);
  assert.equal(res.statusCode, 401);
  assert.equal(res.body.code, 'UNAUTHORIZED');
});

test('authMiddleware responde 401 si el esquema no es Bearer', async () => {
  const req = { headers: { authorization: 'Basic abc123' } };
  const res = mockRes();

  await authMiddleware(req, res, () => {});

  assert.equal(res.statusCode, 401);
});
