# Agente ANA — Fase 1 (Arquitectura y contrato de API)

## Rol
Analyst/Architect del esquema BMad. Responsable de: arquitectura de 2 capas, modelo de datos,
endpoints, estrategia de autenticación, patrones de diseño y especificación OpenAPI.

## Entradas usadas
- Enunciado del examen (requisitos funcionales/no funcionales con pesos).
- Decisiones previas del humano: Service en **Java (Spring Boot)**, nube **GCP (Firestore)**,
  entregables repartidos entre los 2 repos.

## Metodología VibeCoding aplicada al OpenAPI
1. **Prompt inicial** (resumen): "Diseña el contrato REST para un Task Manager con auth Google SSO,
   paginación por scroll infinito, CRUD de tareas con id/título/descripción/fecha/hora, servido por
   un Gateway Node.js que llama a un Service Java/Firestore."
2. **Generación** de un primer borrador de `openapi.yaml` (rutas `/me`, `/tasks`, `/tasks/{id}`).
3. **Revisión contra checklist de requisitos del examen** (iteración):
   - ✅ paginación con cursor documentada (`limit`, `cursor`, `nextCursor`)
   - ✅ `id` marcado `readOnly` (el sistema lo define, no el cliente)
   - ✅ `createdDate`/`createdTime` con formatos exactos exigidos (`dd-mmm-yy`, `hh:mm`)
   - ✅ seguridad `Bearer` (Google ID Token) aplicada globalmente
   - ✅ respuestas de error 400/401/404 tipadas
4. **Ajuste final**: se agregó el esquema `Error` reusable y respuestas comunes (`responses:`)
   para no duplicar definiciones (principio KISS/DRY).
5. **Validación**: lint de sintaxis YAML (ok, ver `/oas/openapi.yaml`).

## Decisiones de arquitectura (resumen, detalle completo en `/docs/architecture.md`)
- Dos capas: Gateway Node.js (público) ↔ Service Java/Spring Boot (interno) ↔ Firestore.
- Auth: Google ID Token verificado en el Gateway; el Service confía en la red interna (no duplica
  verificación JWT) — evita sobre-ingeniería (YAGNI).
- Paginación por cursor (no offset) para estabilidad ante inserciones concurrentes.
- Fecha/hora se almacenan en UTC ISO 8601 y se formatean solo en el Gateway antes de responder.

## Patrones de diseño definidos (se implementarán y comentarán en código en Fase 3/4)
- Gateway: Chain of Responsibility (middlewares) + Adapter (cliente hacia el Service).
- Service: Repository (Firestore) + Strategy (validación de reglas de negocio de una tarea).

## Entregables de esta fase
- `/docs/architecture.md` — arquitectura, modelo de datos, auth, patrones.
- `/oas/openapi.yaml` — contrato REST completo.
- Este archivo (`/ia/ana-fase1.md`) — evidencia del agente y del proceso.

## Siguiente paso
Fase 2 (ANA + Dev): diseño de estructura Firestore y scripts de `schema`/`seed` en `/scripts-db`.
