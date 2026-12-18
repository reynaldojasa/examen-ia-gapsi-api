# Decisión de arquitectura — Exposición del Service Java en Cloud Run

## Contexto
Al revisar `deploy/deploy-backend.sh` antes del despliegue real se detectó un problema de fondo:

El script original (y la decisión de arquitectura de `docs/architecture.md`) planteaban desplegar
el Service Java con `--ingress internal` en Cloud Run, bajo la premisa de que solo el Gateway
podría alcanzarlo, nunca internet directamente. Al revisar el código real se encontraron dos
problemas que invalidan esa premisa tal como está implementada hoy:

1. **El Gateway nunca envía un ID-token de Google al llamar al Service**
   (`sources/gateway-node/src/adapters/ServiceClientAdapter.js` hace un `fetch` plano con solo
   el header `X-User-Id`, sin autenticación de servicio a servicio). Si el Service se desplegara
   con `--no-allow-unauthenticated` (IAM activado), Cloud Run respondería **403 Forbidden** a
   cualquier llamada del Gateway.
2. **`--ingress internal` por sí solo no resuelve la comunicación entre los dos Cloud Run.**
   Ese modo de ingress solo acepta tráfico que llega desde la VPC del proyecto (vía un
   *Serverless VPC Access Connector*). Una llamada normal del Gateway a la URL pública
   `https://...run.app` del Service sale por la red pública de internet, no por la VPC, así que
   `--ingress internal` la bloquearía igual, con o sin autenticación.

## Opciones evaluadas
1. **Simple (KISS):** quitar `--ingress internal` del Service Java y dejarlo accesible solo por
   su URL no publicada (misma categoría de "seguridad por oscuridad" que ya tiene el propio
   Gateway, que es la única puerta pensada para ser pública). Sin cambios de infraestructura.
2. **Correcta (producción real):** crear un *Serverless VPC Access Connector*, asociarlo a ambos
   servicios (`--vpc-connector`, `--vpc-egress=private-ranges-only`), mantener
   `--ingress internal` en el Service, e implementar en el Gateway la obtención de un ID-token
   real (vía el metadata server de GCP) para autenticar cada llamada al Service.

## Decisión
**Se eligió la opción 1 (simple).** El usuario decidió explícitamente **no invertir más
recursos/tokens de IA en resolver esto de la forma "correcta"** (conector VPC + IAM + ID-tokens
de servicio) para el alcance de este examen. Se documenta aquí la limitación de forma honesta en
vez de ocultarla.

## Qué cambia en el script
- `sources/deploy-backend.sh`: el Service Java se despliega con `--allow-unauthenticated` y
  **sin** `--ingress internal` (queda con el ingress por defecto, igual que el Gateway).
- `deploy/README.md`: se actualiza la sección "Notas de seguridad" para reflejar que ambos
  servicios quedan accesibles por URL pública no publicada, sin capa adicional de red/IAM entre
  ellos.

## Riesgo aceptado (documentado, no resuelto)
Cualquiera que obtenga la URL del Service Java (no publicada, pero no secreta) podría llamar
directamente a `/internal/tasks` **sin pasar por la verificación de Google SSO del Gateway**,
simplemente inventando un header `X-User-Id` con cualquier valor — el Service confía ciegamente
en ese header. Para el alcance de este examen (demo/evaluación, no producción real con datos
sensibles) se acepta este riesgo. Si en el futuro se quisiera cerrar esta brecha sin la
infraestructura VPC completa, la alternativa más barata sería un secreto compartido simple
(header `X-Internal-Secret` fijo entre Gateway y Service) — tampoco implementado, por la misma
decisión de no invertir más en esto ahora.
