# Agente Dev — Fix de hallazgos QA (ver `qa-bugs-para-dev.md`)

## TAREA 1 — NaN en fecha/hora (CORREGIDO)
Archivo: `sources/service-java/.../model/Task.java`
- `@JsonIgnore` en `getCreatedAt()` (el Timestamp crudo ya no se serializa).
- Nuevo `getCreatedAtIso()` con `@JsonProperty("createdAt")`: expone ISO-8601
  (`createdAt.toDate().toInstant().toString()`).
- Firestore no se ve afectado (mapea por reflexión propia, no por anotaciones Jackson).

**Verificación real:**
- `mvn test` → 13/13 passed (sin regresiones).
- `curl .../internal/tasks` → `"createdAt":"2026-12-18T18:41:41.194Z"` (antes: `{seconds,nanos}`).
- Prueba end-to-end en Chrome real (mismo método de QA, CDP + login real): el front ahora
  muestra `18-dic-26 · 12:43` en vez de `NaN-undefined-NaN · NaN:NaN`.

## TAREA 2 — Header roto en móvil (CORREGIDO)
Archivo: `sources/app/src/components/Header.jsx`
- Botón de logout: `shrink-0` (nunca se comprime ni se empuja fuera del viewport).
- Bloque nombre+correo: `min-w-0` + `truncate max-w-[140px] sm:max-w-none`.
- Título "Task Manager": `hidden sm:block` (se oculta en pantallas angostas, queda el ícono).

**Verificación real:**
- `npm run build` sin errores, `npm run test` → 8/8 passed (sin regresiones).
- Captura real en 375×700 (mismo Chrome/CDP de QA): nombre/correo truncados, botón de logout
  100% visible y clickeable, sin elementos cortados del viewport.

## Pendiente (no tocado, requiere decisión del usuario)
- Persistencia de sesión al recargar — ver `qa-bugs-para-dev.md`, sección "Pendiente de decisión".
