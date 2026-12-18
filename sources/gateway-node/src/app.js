const express = require('express');
const cors = require('cors');
const config = require('./config');
const requestLogger = require('./middleware/requestLogger');
const authMiddleware = require('./middleware/authMiddleware');
const errorHandler = require('./middleware/errorHandler');
const meRoutes = require('./routes/meRoutes');
const taskRoutes = require('./routes/taskRoutes');

function buildApp() {
  const app = express();

  app.use(cors({ origin: config.corsAllowedOrigins }));
  app.use(express.json());

  // Cadena de responsabilidad: logger (observa) -> ... -> rutas -> errorHandler
  app.use(requestLogger);

  app.get('/health', (req, res) => res.json({ status: 'ok' }));

  // A partir de aquí, toda ruta requiere auth (examen: "no permitir usuarios no autenticados")
  app.use(authMiddleware);
  app.use('/me', meRoutes);
  app.use('/tasks', taskRoutes);

  app.use((req, res) => res.status(404).json({ code: 'NOT_FOUND', message: 'Ruta no encontrada' }));
  app.use(errorHandler);

  return app;
}

module.exports = buildApp;
