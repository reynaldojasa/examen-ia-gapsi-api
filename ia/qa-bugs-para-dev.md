# Tareas para Dev — Fix de hallazgos QA (sesión de prueba en navegador real)

Origen: QA probó la app en Chrome real (login Google real) el 2026-12-18. Hallazgos completos
en el chat; aquí solo las tareas accionables para Dev.

---

## TAREA 1 — Fecha/hora de creación muestran `NaN-undefined-NaN · NaN:NaN` [BLOQUEANTE, peso 5]

### Sintoma observado
- `POST /tasks` (201) y `PATCH /tasks/{id}` (200) del Gateway devuelven:
  ```json
  { "createdDate": "NaN-undefined-NaN", "createdTime": "NaN:NaN" }
  ```
- Se reproduce en el 100% de las tareas (nuevas y existentes).

### Causa raíz confirmada
`curl` directo al Service (`GET /internal/tasks`) muestra que `createdAt` llega como:
```json
"createdAt": { "seconds": 1797619301, "nanos": 194000000 }
```
Es el objeto `com.google.cloud.Timestamp` **serializado crudo por Jackson** (getters `getSeconds()`/
`getNanos()`), no un string ISO-8601 como asume el contrato (`docs/architecture.md` §2 y
`oas/openapi.yaml`). El Gateway (`sources/gateway-node/src/utils/dateFormatter.js`) hace
`new Date(objeto)` → `Invalid Date` → todos los campos dan `NaN`.

### Dónde corregir
`sources/service-java/src/main/java/mx/com/gapsi/examen/taskmanager/model/Task.java`

### Qué hacer
1. Mantener el campo interno `createdAt` (tipo `com.google.cloud.Timestamp`) para que Firestore
   siga pudiendo leerlo/escribirlo igual (el mapeo de Firestore usa reflexión propia, no Jackson
   — no se ve afectado por anotaciones Jackson).
2. Anotar `getCreatedAt()` con `@JsonIgnore` para que Jackson deje de serializarlo tal cual.
3. Agregar un método nuevo que exponga la fecha en ISO-8601, anotado para que Jackson lo
   serialice bajo la clave `"createdAt"`:
   ```java
   @JsonIgnore
   public Timestamp getCreatedAt() { ... }  // ya existe, solo agregar @JsonIgnore

   @JsonProperty("createdAt")
   public String getCreatedAtIso() {
       return createdAt != null ? createdAt.toDate().toInstant().toString() : null;
   }
   ```
4. Verificar que `TaskPage`/`TaskController` no dependan de la forma anterior del JSON (no deberían,
   usan el objeto `Task` directo).
5. **Prueba de verificación (no es opcional):**
   - `mvn test` sigue en verde (13/13).
   - `curl http://localhost:8081/internal/tasks?limit=3 -H "X-User-Id: demo-user-001"` debe
     mostrar `"createdAt": "2026-12-18T..."` (ISO), no `{seconds,nanos}`.
   - Repetir la prueba end-to-end desde el navegador (crear una tarea) y confirmar que
     `createdDate`/`createdTime` ya no son `NaN`.

---

## TAREA 2 — Header roto en vista móvil (375px) [peso 4, requisito de header]

### Síntoma observado
Captura en viewport 375×700:
- El título "Task Manager" se parte en 2 líneas y se monta/aprieta contra el bloque de
  nombre+correo del usuario.
- El botón de logout queda **parcialmente cortado fuera del viewport** (solo se ve un fragmento
  en el borde derecho) — inaccesible al tacto en un celular real.

### Dónde corregir
`sources/app/src/components/Header.jsx`

### Qué hacer
1. Evitar que el bloque nombre+correo empuje al botón de logout fuera de pantalla:
   - Al contenedor del botón de logout agregar `shrink-0` para que nunca se comprima/desplace.
   - Al bloque de nombre+correo agregar `min-w-0` + `truncate` (con un `max-width` razonable,
     p. ej. `max-w-[140px] sm:max-w-none`) para que el texto largo trunque en vez de desbordar.
2. Evitar que el título "Task Manager" compita por espacio en pantallas angostas:
   - Ocultarlo bajo `sm:` (p. ej. `hidden sm:block`) o reducir su tamaño de fuente en móvil,
     manteniendo visible el ícono.
3. **Prueba de verificación:**
   - Repetir la captura en 375×700 (Chrome DevTools device toolbar o `Emulation.setDeviceMetricsOverride`
     si se usa el mismo método de QA) y confirmar: título no se parte en 2 líneas que choquen con
     el bloque de usuario, botón de logout 100% visible y clickeable dentro del viewport.
   - Repetir en un viewport normal (≥768px) para confirmar que no se rompió el layout de escritorio.
   - Correr `npm run test` (Vitest) — debe seguir en 8/8; si se agrega un test de Header, sumar
     al conteo.

---

## Pendiente de decisión (NO es tarea de Dev todavía)
- **Observación QA**: la sesión se pierde por completo al recargar la página (comportamiento
  intencional documentado en `ia/spec-frontend.md` §6, por seguridad). Evaluar con el usuario si
  se acepta así para la entrega o si se prefiere persistir el token (p. ej. `sessionStorage`).
  No tocar sin decisión explícita.
