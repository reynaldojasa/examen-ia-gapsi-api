/** Configuración centralizada del Gateway, leída una sola vez al arrancar. */
require('dotenv').config();

const config = {
  port: parseInt(process.env.PORT || '3000', 10),
  googleClientId: process.env.GOOGLE_CLIENT_ID || '',
  serviceBaseUrl: process.env.SERVICE_BASE_URL || 'http://localhost:8081',
  corsAllowedOrigins: (process.env.CORS_ALLOWED_ORIGINS || 'http://localhost:5173')
    .split(',')
    .map((origin) => origin.trim())
    .filter(Boolean),
};

module.exports = config;
