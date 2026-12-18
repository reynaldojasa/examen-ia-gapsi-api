# Agente Dev — Fase 4 (Gateway Node.js)

## Alcance
API Gateway público (`/sources/gateway-node/`): única puerta de entrada, valida el ID Token
de Google y orquesta llamadas al Service Java (Fase 3).

## Estructura
```
sources/gateway-node/
├── package.json        (express, google-auth-library, axios, cors, dotenv)
├── .env.example
└── src/
    ├── server.js / app.js
    ├── config.js
    ├── utils/dateFormatter.js        (ISO -> dd-mmm-yy / hh:mm)
    ├── middleware/requestLogger.js   (Chain of Responsibility: observa)
    ├── middleware/authMiddleware.js  (Chain of Responsibility: corta si no hay auth válida)
    ├── middleware/errorHandler.js    (Chain of Responsibility: último eslabón)
    ├── adapters/ServiceClientAdapter.js  (Adapter hacia el Service Java)
    └── routes/meRoutes.js, taskRoutes.js
```

## Patrones de diseño aplicados
- **Chain of Responsibility (middleware)**: `requestLogger → authMiddleware → rutas → errorHandler`.
  Cada eslabón decide si llama a `next()` (continúa) o corta la cadena (ej. `authMiddleware`
  devuelve 401 sin seguir si el token falta/es inválido).
- **Adapter**: `ServiceClientAdapter` aísla al resto del Gateway del transporte HTTP real hacia
  el Service Java (URL, headers `X-User-Id`, mapeo de errores) — si el Service cambiara de
  protocolo, solo esta clase se modifica.

## Reglas cumplidas
- "No permitir usuarios no autenticados": toda ruta bajo `/me` y `/tasks` pasa por `authMiddleware`
  antes de llegar a su handler (verificado abajo).
- Formato de fecha/hora exigido (`dd-mmm-yy`, `hh:mm`) se calcula en `taskRoutes.toPublicTask`
  antes de responder al front — el Service solo maneja ISO 8601 (separación de responsabilidades).

## Verificación realizada (real, no simulada)
```
GET /health          -> 200 {"status":"ok"}
GET /tasks (sin auth)-> 401 {"code":"UNAUTHORIZED", ...}
```
`npm install` completado (108 paquetes). Servidor arrancado localmente con `node src/server.js`
y probado con `curl`. No se probó aún la integración real contra el Service Java corriendo
(requiere Fase 6/entorno con credenciales GCP) ni contra un token de Google real (eso se hace
con Postman en Fase 5, QA, usando un token real del front).

## Pendiente
- Fase 5 (QA): colección Postman con token real, tests unitarios de middlewares/adapter con mocks.
- Fase 6: Dockerfile + despliegue en Cloud Run, variables de entorno reales.
