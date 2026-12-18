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

# Sembrar datos de ejemplo:
node seed.js            # crea 25 tareas para demo-user-001
node seed.js --clear    # borra las previas de ese usuario antes de sembrar
node seed.js --user otro-uid
```

Detalle de diseño en `../docs/firestore-data-model.md`.
