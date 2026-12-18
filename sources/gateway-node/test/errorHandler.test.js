const test = require('node:test');
const assert = require('node:assert/strict');
const errorHandler = require('../src/middleware/errorHandler');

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

test('errorHandler traduce isServiceError a su status/code propios', () => {
  const err = new Error('Tarea no encontrada');
  err.isServiceError = true;
  err.status = 404;
  err.code = 'TASK_NOT_FOUND';

  const res = mockRes();
  errorHandler(err, {}, res, () => {});

  assert.equal(res.statusCode, 404);
  assert.deepEqual(res.body, { code: 'TASK_NOT_FOUND', message: 'Tarea no encontrada' });
});

test('errorHandler devuelve 500 genérico para errores no controlados', () => {
  const originalError = console.error;
  console.error = () => {}; // silenciar log esperado en el test
  const res = mockRes();
  errorHandler(new Error('boom'), {}, res, () => {});
  console.error = originalError;

  assert.equal(res.statusCode, 500);
  assert.equal(res.body.code, 'INTERNAL_ERROR');
});
