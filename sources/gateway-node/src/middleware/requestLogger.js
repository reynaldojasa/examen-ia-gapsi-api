/**
 * Patrón: Chain of Responsibility.
 * Primer eslabón de la cadena: registra cada request (método, ruta, status, duración)
 * y siempre continúa (`next()`) — no corta el flujo, solo observa.
 */
function requestLogger(req, res, next) {
  const startedAt = Date.now();
  res.on('finish', () => {
    const durationMs = Date.now() - startedAt;
    // eslint-disable-next-line no-console
    console.log(`[${new Date().toISOString()}] ${req.method} ${req.originalUrl} -> ${res.statusCode} (${durationMs}ms)`);
  });
  next();
}

module.exports = requestLogger;
