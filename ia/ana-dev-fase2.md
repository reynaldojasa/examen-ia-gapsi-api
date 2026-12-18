# Agentes ANA + Dev — Fase 2 (Base de datos Firestore)

## ANA — diseño
- Firestore es schemaless: la "estructura" se traduce en forma de documento + índice compuesto
  + reglas de seguridad, documentado en `/docs/firestore-data-model.md`.
- Índice requerido: `userId ASC, createdAt DESC` (soporta `where(userId==) + orderBy(createdAt desc)`
  usado en la paginación por cursor definida en Fase 1).
- Reglas de seguridad como defensa en profundidad (el Service usa Admin SDK y las ignora, pero
  documentan la intención de aislamiento por usuario si en el futuro hay acceso directo desde el front).

## Dev — implementación
- `scripts-db/firestore.indexes.json` — definición del índice compuesto (deploy vía Firebase CLI).
- `scripts-db/firestore.rules` — reglas de seguridad.
- `scripts-db/seed.js` (113 líneas, bajo el límite de 400) — genera 25 tareas de ejemplo para
  `demo-user-001`, con `createdAt` escalonado cada ~37 min para poder probar 3 páginas de scroll
  infinito con `limit=10`; 1 de cada 4 tareas queda marcada `completed=true` para validar el
  tachado visual en el front.
- `scripts-db/package.json` — única dependencia `firebase-admin`.
- `scripts-db/README.md` — instrucciones de ejecución (`npm install`, auth, deploy de índice/rules,
  `node seed.js`).

## Por qué no se usó DynamoDB/SQL
Ya decidido en Fase 0: GCP + Firestore. Un script de "schema" tradicional (DDL) no aplica;
se sustituyó por configuración declarativa de índices/rules, que es el equivalente real en Firestore.

## Siguiente paso
Fase 3 (Dev): implementación del Service en Java/Spring Boot (Repository + Strategy, según
lo definido en Fase 1).
