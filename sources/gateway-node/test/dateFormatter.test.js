const test = require('node:test');
const assert = require('node:assert/strict');
const { toDisplayDate, toDisplayTime } = require('../src/utils/dateFormatter');

test('toDisplayDate formatea a dd-mmm-yy', () => {
  const date = new Date(2026, 11, 18); // 18 de diciembre de 2026 (mes 0-indexed)
  assert.equal(toDisplayDate(date), '18-dic-26');
});

test('toDisplayTime formatea a hh:mm con ceros a la izquierda', () => {
  const date = new Date(2026, 11, 18, 9, 5);
  assert.equal(toDisplayTime(date), '09:05');
});

test('acepta strings ISO además de Date', () => {
  assert.equal(toDisplayDate('2026-01-05T00:00:00'), '05-ene-26');
});
