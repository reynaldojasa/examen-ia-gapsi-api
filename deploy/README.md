# Despliegue — Backend (pendiente de ejecutar)

Dockerfiles ya construidos y verificados localmente:
- `sources/service-java/Dockerfile` → `docker build` exitoso, imagen `task-manager-service`.
- `sources/gateway-node/Dockerfile` → `docker build` exitoso, imagen `task-manager-gateway`,
  contenedor arrancado y `GET /health` respondió `200 {"status":"ok"}`.

El Service Java no se pudo levantar en un contenedor local sin credenciales reales de GCP
(`GoogleCredentials.getApplicationDefault()` falla sin ellas) — se validó solo que compila y
empaqueta correctamente. Verificación funcional completa pendiente del despliegue real.

## Pasos para desplegar (cuando haya cuenta/credenciales GCP)
1. `gcloud auth login` + `gcloud config set project <tu-proyecto>`
2. Habilitar APIs: Cloud Run, Cloud Build, Firestore, Artifact Registry/Container Registry.
3. Crear la base de datos Firestore (modo nativo) en el proyecto.
4. Crear credenciales OAuth 2.0 (Client ID) — usar el mismo para `GOOGLE_CLIENT_ID` (backend)
   y `VITE_GOOGLE_CLIENT_ID` (front).
5. Editar las variables en `deploy/deploy-backend.sh` (sección CONFIG).
6. Ejecutar: `bash deploy/deploy-backend.sh`
   - Construye y publica la imagen del Service Java (URL no publicada, sin IAM/VPC —
     ver `deploy/DECISION-exposicion-service-java.md` para el porqué).
   - Construye y publica la imagen del Gateway (público, `--allow-unauthenticated`
     a nivel de Cloud Run; la autenticación real de usuarios la sigue haciendo el
     middleware de Google SSO dentro de la app).
7. Desplegar índices/reglas de Firestore y datos semilla: ver `scripts-db/README.md`.
8. Actualizar `/oas/openapi.yaml` (`servers:`) con la URL real del Gateway.
9. Pasar la URL del Gateway al frontend (`VITE_API_BASE_URL`) antes de desplegarlo (Fase F4).

## Notas de seguridad
- **Decisión documentada en `deploy/DECISION-exposicion-service-java.md`**: el Service Java
  ya NO se despliega con `--ingress internal` (se detectó que, sin un conector VPC, esa
  restricción habría bloqueado también al Gateway). Ambos servicios quedan con URL pública
  "no publicada" (misma categoría de protección que el propio Gateway). El Gateway sigue
  siendo la única puerta pensada para usuarios reales; el Service confía en el header
  `X-User-Id` sin verificarlo — riesgo aceptado para el alcance de este examen, no para producción.
- El Gateway es el único componente pensado para usuarios reales; toda request sin
  `Authorization: Bearer` válido recibe 401 antes de tocar el Service (ver `authMiddleware.js`).
