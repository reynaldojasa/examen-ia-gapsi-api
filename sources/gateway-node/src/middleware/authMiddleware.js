/**
 * Patrón: Chain of Responsibility.
 * Middleware de autenticación: verifica el ID Token de Google (Bearer) y, si es
 * válido, adjunta `req.user = { userId, name, email }` y pasa al siguiente
 * eslabón de la cadena (`next()`). Si no es válido, corta la cadena con 401.
 */
const { OAuth2Client } = require('google-auth-library');
const config = require('../config');

const client = new OAuth2Client(config.googleClientId);

function extractBearerToken(req) {
  const header = req.headers.authorization || '';
  const [scheme, token] = header.split(' ');
  if (scheme !== 'Bearer' || !token) return null;
  return token;
}

async function authMiddleware(req, res, next) {
  const token = extractBearerToken(req);
  if (!token) {
    return res.status(401).json({ code: 'UNAUTHORIZED', message: 'Falta el header Authorization: Bearer <token>' });
  }

  try {
    const ticket = await client.verifyIdToken({
      idToken: token,
      audience: config.googleClientId,
    });
    const payload = ticket.getPayload();

    req.user = {
      userId: payload.sub,
      name: payload.name,
      email: payload.email,
    };

    return next(); // continúa la cadena hacia el siguiente middleware/ruta
  } catch (err) {
    return res.status(401).json({ code: 'UNAUTHORIZED', message: 'Token inválido o expirado' });
  }
}

module.exports = authMiddleware;
