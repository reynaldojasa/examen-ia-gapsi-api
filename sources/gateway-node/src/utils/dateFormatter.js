/**
 * Formatea fechas ISO (como las guarda/devuelve el Service) a los formatos
 * exactos exigidos por el examen: dd-mmm-yy y hh:mm.
 * KISS: sin librerías externas de fechas, suficiente con Intl nativo de Node.
 */

const MONTHS_ES = [
  'ene', 'feb', 'mar', 'abr', 'may', 'jun',
  'jul', 'ago', 'sep', 'oct', 'nov', 'dic',
];

function pad2(n) {
  return String(n).padStart(2, '0');
}

/** @param {string|Date} isoOrDate */
function toDisplayDate(isoOrDate) {
  const date = isoOrDate instanceof Date ? isoOrDate : new Date(isoOrDate);
  const day = pad2(date.getDate());
  const month = MONTHS_ES[date.getMonth()];
  const year = pad2(date.getFullYear() % 100);
  return `${day}-${month}-${year}`;
}

/** @param {string|Date} isoOrDate */
function toDisplayTime(isoOrDate) {
  const date = isoOrDate instanceof Date ? isoOrDate : new Date(isoOrDate);
  return `${pad2(date.getHours())}:${pad2(date.getMinutes())}`;
}

module.exports = { toDisplayDate, toDisplayTime };
