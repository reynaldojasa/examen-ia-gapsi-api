# /scripts-db — Estructura y datos de Firestore

Firestore es NoSQL (sin DDL); la "estructura" se compone de:

| Archivo | Propósito |
|---|---|
| `firestore.indexes.json` | Índice compuesto `userId + createdAt` requerido para la paginación |
| `firestore.rules` | Reglas de seguridad (defensa en profundidad) |
| `seed.js` | Script de datos semilla (25 tareas de ejemplo) |

## Cómo ejecutar

```bash
cd scripts-db
npm install

# Autenticarse contra el proyecto GCP (una sola vez por máquina):
gcloud auth application-default login

# Desplegar índice + reglas (requiere Firebase CLI y firebase.json en la raíz del proyecto GCP):
firebase deploy --only firestore:indexes,firestore:rules

# Sembrar datos de ejemplo (requiere indicar el proyecto si no hay firebase.json/gcloud config set):
export GOOGLE_CLOUD_PROJECT=tu-proyecto-gcp
node seed.js            # crea 25 tareas para demo-user-001
node seed.js --clear    # borra las previas de ese usuario antes de sembrar
node seed.js --user otro-uid
```

## ⚠️ Troubleshooting: "Error interno del servicio" al listar tareas (500)
Si el Gateway/Service responde 500 al hacer `GET /tasks`, la causa casi siempre es que
**el índice compuesto no está desplegado todavía** en el proyecto real de Firestore —
Firestore lo exige para cualquier query con `where(userId==) + orderBy(createdAt)`.

Síntoma en el log del Service (antes solo visible si `GlobalExceptionHandler` loguea la
excepción, corregido en el código): `FAILED_PRECONDITION: The query requires an index`,
con un link directo para crearlo desde la consola de Firebase.

Dos formas de resolverlo:
1. **Recomendada**: `firebase deploy --only firestore:indexes` (usa `firestore.indexes.json`
   de esta carpeta) — requiere `firebase.json`/`.firebaserc` apuntando al proyecto real.
2. **Alternativa rápida**: abrir el link que trae el propio mensaje de error de Firestore
   (crea el índice exacto que la query necesita, sin tocar archivos).

El índice tarda uno o varios minutos en pasar de `CREATING` a `READY` — hasta entonces,
las consultas seguirán fallando con el mismo error (o uno similar: "index is currently
building and cannot be used yet").

Recuerda también exportar `GCP_PROJECT_ID` (Service Java) y `GOOGLE_CLOUD_PROJECT` (scripts
Node de esta carpeta) apuntando a tu proyecto real — el `application.yml` trae un placeholder
genérico (`examen-ia-gapsi`) que no es un proyecto real.

Detalle de diseño en `../docs/firestore-data-model.md`.
