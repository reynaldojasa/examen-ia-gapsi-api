# Firestore — Estructura de datos (Fase 2, ANA)

## Colección: `tasks`

Firestore es NoSQL/schemaless: no hay DDL como en SQL. La "estructura" se define por:
1. Forma del documento (campos esperados, validados en el Service Java, no en la BD).
2. Índices compuestos necesarios para las queries.
3. Reglas de seguridad (Firestore Security Rules) — defensa en profundidad además del Gateway.

### Documento `tasks/{taskId}`
```json
{
  "title": "string",
  "description": "string",
  "completed": false,
  "userId": "string (sub del token de Google)",
  "createdAt": "Timestamp (UTC)"
}
```
`taskId` es el ID autogenerado del documento (Firestore `autoId()`) — cumple el requisito
"el id lo define el sistema".

### Índice compuesto requerido (paginación por cursor)
Query real: `where('userId','==', uid).orderBy('createdAt','desc')`
→ requiere índice compuesto `userId ASC + createdAt DESC`.
Definido en `firestore.indexes.json` (Fase 2, Dev) y desplegado con
`firebase deploy --only firestore:indexes`.

### Reglas de seguridad (Firestore Security Rules)
Con el Service accediendo vía Admin SDK (bypassa rules) y el Gateway como único punto de entrada,
las rules son una **segunda capa de defensa** (en caso de que, en una fase futura, el front
accediera directo a Firestore con SDK cliente — no es el caso de este examen, pero se documenta
como buena práctica):
- Un usuario solo puede leer/escribir documentos donde `resource.data.userId == request.auth.uid`.
- Ver `firestore.rules`.

## Datos semilla
`seed.js` crea ~25 tareas de ejemplo para un usuario de prueba (`userId = demo-user-001`),
con `createdAt` escalonado en el tiempo, para poder probar scroll infinito con `limit=10`
(resultando en 3 páginas).
