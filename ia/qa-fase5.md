# Agente QA — Fase 5 (Pruebas)

## Tests unitarios Java (Service) — JUnit 5 + Mockito
`sources/service-java/src/test/java/.../service/TaskServiceTest.java` (11 tests) y
`.../validation/DefaultTaskValidationStrategyTest.java` (4 tests).

Cobertura:
- `list`: delega al repositorio y normaliza `limit` inválido (≤0 o >100) a 20.
- `create`: título vacío/nulo y demasiado largo lanzan `InvalidTaskException`; caso feliz persiste.
- `update`: solo cambia lo enviado (actualizar `completed` no toca `title`); tarea inexistente
  (o de otro usuario) lanza `TaskNotFoundException`.
- `delete`: no permite borrar tareas de otro usuario; caso feliz delega al repositorio.
- Estrategia de validación probada de forma aislada (título nulo/blanco, descripción larga).

**Ejecución real:** `mvn test` → **13/13 passed** (ver salida de consola, sin errores).
Nota: la primera versión de un test (`list_normalizaLimiteInvalidoA20`) tenía un bug de aserción
(un solo `verify` para dos invocaciones distintas) — se corrigió dividiéndolo en dos tests.

## Tests unitarios Node (Gateway) — `node:test`
`sources/gateway-node/test/`:
- `dateFormatter.test.js` (3 tests): formatos `dd-mmm-yy` / `hh:mm` exactos exigidos por el examen.
- `authMiddleware.test.js` (2 tests): sin header → 401; esquema distinto a Bearer → 401.
- `errorHandler.test.js` (2 tests): traduce `isServiceError` a su status/code propio; error genérico → 500.

**Ejecución real:** `node --test test/` → **7/7 pass, 0 fail** (ver salida de consola).

## Colección Postman
`sources/gateway-node/test/postman/TaskManager.postman_collection.json` — 10 requests:
health check, 401 sin token, `/me`, crear tarea (con test de formato de fecha/hora), crear sin
título (400), listar paginado, completar (PATCH), PATCH a id inexistente (404), eliminar, y
token inválido (401). Requiere pegar un `idToken` real de Google para correrla manualmente
(pendiente: no se ejecutó contra servicios reales desplegados, eso es Fase 6).

## Validación de contrato (Gateway real vs `/oas/openapi.yaml`)
| Endpoint OAS | Implementado | Nota |
|---|---|---|
| `GET /me` | ✅ | igual forma (`userId`,`name`,`email`) |
| `GET /tasks?limit&cursor` | ✅ | respuesta `{items, nextCursor}` coincide con `TaskPage` |
| `POST /tasks` | ✅ | 201 + `Task`; 400 si falta título |
| `PATCH /tasks/{id}` | ✅ | 200 + `Task`; 404 si no existe/no es dueño |
| `DELETE /tasks/{id}` | ✅ | 204; 404 si no existe |
| Seguridad `Bearer` global | ✅ | `authMiddleware` aplica a todas las rutas bajo `/me` y `/tasks` |
| Formato `createdDate`/`createdTime` | ✅ | verificado con tests y con el test de Postman #04 |

Sin mismatches detectados entre el contrato y la implementación actual.

## Checklist de requisitos del examen cumplidos hasta esta fase
| Requisito (peso) | Estado |
|---|---|
| Login Google SSO (4) | Backend listo (verificación de token); front pendiente (Fase F1-F2) |
| Header nombre+correo (4) | `GET /me` listo; integración visual pendiente del front |
| Paginación con scroll infinito (5) | Backend listo (cursor); integración visual pendiente del front |
| CRUD de tareas (5) | ✅ Completo en backend, probado |
| Tachado de completadas (4) | Backend expone `completed`; render pendiente del front |
| id/título/descripción/fecha/hora (5) | ✅ Completo, formatos verificados |
| id definido por el sistema (4) | ✅ (`autoId` de Firestore) |
| 2 patrones por capa (4) | ✅ Repository+Strategy (Service), Middleware+Adapter (Gateway) |
| Scripts ≤400 líneas (regla general) | ✅ verificado con `wc -l` |

## Pendiente
- Fase 6: despliegue real en Cloud Run + ejecución de la colección Postman contra URLs reales
  y un token de Google genuino (no se puede simular un login real sin el front, Fase F1-F2).
