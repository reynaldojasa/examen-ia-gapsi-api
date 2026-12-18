/**
 * Patrón: Chain of Responsibility (último eslabón).
 * Manejador de errores centralizado de Express. Traduce errores del Adapter
 * (llamadas al Service) y errores inesperados a respuestas consistentes con
 * el esquema `Error` de /oas/openapi.yaml.
 */
function errorHandler(err, req, res, next) { // eslint-disable-line no-unused-vars
  if (err.isServiceError) {
    return res.status(err.status || 502).json({
      code: err.code || 'SERVICE_ERROR',
      message: err.message || 'Error al comunicarse con el servicio interno',
    });
  }

  // eslint-disable-next-line no-console
  console.error('Error no controlado:', err);
  return res.status(500).json({ code: 'INTERNAL_ERROR', message: 'Error interno del gateway' });
}

module.exports = errorHandler;
