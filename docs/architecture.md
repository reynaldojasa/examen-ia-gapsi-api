# Arquitectura — Task Manager API (Fase 1, Agente ANA)

## 1. Vista general

```
┌─────────────┐  HTTPS + Google ID Token   ┌──────────────────────┐   HTTP interno (REST)   ┌────────────────────────┐   Firestore SDK   ┌───────────┐
│  React SPA  │ ─────────────────────────▶ │  Gateway (Node.js)   │ ───────────────────────▶ │ Service (Java/Spring)  │ ─────────────────▶ │ Firestore │
│  (Front)    │ ◀───────────────────────── │  Express + middleware│ ◀───────────────────────  │ Boot) - lógica negocio │ ◀───────────────── │   (GCP)   │
└─────────────┘        JSON                └──────────────────────┘        JSON              └────────────────────────┘                   └───────────┘
```

- **Gateway (Node.js)**: única puerta pública. Verifica el ID Token de Google, normaliza/formatea la respuesta (fechas `dd-mmm-yy` / `hh:mm`), y reenvía al Service.
- **Service (Java / Spring Boot)**: lógica de negocio y acceso a datos. No es accesible desde internet (solo recibe tráfico del Gateway, red interna de Cloud Run o `internal-only`).
- **Firestore**: persistencia. Una sola colección `tasks`.

Justificación KISS/YAGNI: sin colas de mensajería, sin caché, sin microservicios adicionales — dos servicios son el mínimo pedido por el enunciado (Gateway + Service) y son suficientes para el alcance.

## 2. Modelo de datos — `Task`

Colección Firestore: `tasks`

| Campo        | Tipo                | Notas |
|--------------|---------------------|-------|
| `id`         | string (doc id)     | Autogenerado por Firestore (`autoId`). El sistema lo define, nunca el cliente. |
| `title`      | string              | Requerido, máx. 200 chars |
| `description`| string              | Opcional, máx. 2000 chars |
| `completed`  | boolean             | Default `false` |
| `userId`     | string              | `sub` del token de Google — dueño de la tarea |
| `createdAt`  | timestamp (Firestore Timestamp / ISO 8601 interno) | Se **almacena en UTC ISO 8601**; el formateo a `dd-mmm-yy` / `hh:mm` ocurre en el Gateway antes de responder al Front (no se reformatea en BD — YAGNI) |

Índice compuesto necesario para paginación: `userId ASC, createdAt DESC` (orden estable para scroll infinito con cursor).

## 3. Estrategia de paginación (scroll infinito)

Cursor-based (no offset, por estabilidad ante inserciones concurrentes):

- Cliente llama `GET /tasks?limit=20` → respuesta incluye `nextCursor` (el `createdAt`+`id` del último elemento, codificado en base64).
- Siguiente página: `GET /tasks?limit=20&cursor=<nextCursor>`.
- `nextCursor = null` cuando no hay más páginas.

## 4. Autenticación

1. Front: Google Identity Services → obtiene `id_token` (JWT firmado por Google).
2. Front manda `Authorization: Bearer <id_token>` en cada request al Gateway.
3. Gateway: middleware verifica firma/expiración contra las llaves públicas de Google (`google-auth-library`), extrae `sub` (userId), `name`, `email`.
4. Gateway reenvía al Service un header interno simple `X-User-Id` (ya verificado) — el Service **confía en la red interna**, no reverifica el JWT de Google (evita duplicar lógica, YAGNI). La comunicación Gateway→Service se restringe por red (Cloud Run ingress "internal").
5. `GET /me` en el Gateway responde `name`/`email` directo del token decodificado, sin llamar al Service (no son datos de negocio).

## 5. Endpoints REST (resumen — contrato completo en `/oas/openapi.yaml`)

| Método | Ruta | Descripción |
|--------|------|-------------|
| GET | `/me` | Perfil del usuario autenticado (nombre, correo) |
| GET | `/tasks?limit=&cursor=` | Lista paginada de tareas del usuario |
| POST | `/tasks` | Crea tarea (`title`, `description`) |
| PATCH | `/tasks/{id}` | Actualiza (marcar completada / editar) |
| DELETE | `/tasks/{id}` | Elimina tarea |

Todas (excepto health-check) requieren `Authorization: Bearer <id_token>` y devuelven 401 si falta/expiró.

## 6. Patrones de diseño

### Gateway (Node.js)
1. **Chain of Responsibility (Middleware)**: pipeline `authMiddleware → validationMiddleware → errorHandler` sobre cada request de Express. Cada middleware decide si continúa la cadena o corta con un error.
2. **Adapter**: `ServiceClientAdapter` — clase que traduce las llamadas REST públicas a las llamadas HTTP internas hacia el Service Java, aislando al resto del Gateway de los detalles de transporte/URL del Service (si mañana cambia a gRPC, solo cambia el adapter).

### Service (Java / Spring Boot)
1. **Repository**: `TaskRepository` (interfaz) + `FirestoreTaskRepository` (implementación) — aísla la lógica de negocio (`TaskService`) del detalle de Firestore. Facilita tests con un repositorio en memoria (mock).
2. **Strategy**: `TaskValidationStrategy` — valida reglas de negocio al crear/actualizar una tarea (ej. título no vacío, longitud máxima); permite añadir nuevas reglas sin tocar `TaskService`.

Ambos se marcarán con comentarios `// Patrón: X` en el código fuente (Fase 3/4).

## 7. Formato de fecha/hora (requisito explícito)

- Almacenado: ISO 8601 UTC (`2026-12-18T15:42:00Z`).
- Expuesto por el Gateway: `createdDate: "18-dic-26"`, `createdTime: "15:42"` (timezone: se usa la zona del servidor Gateway por simplicidad — KISS; documentar en README como limitación conocida).
