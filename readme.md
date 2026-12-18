# Task Manager API — examen-ia-gapsi-api

Backend del examen práctico GAPSI (Task Manager / To-Do List): API Gateway (Node.js) +
Service de lógica de negocio (Java/Spring Boot) + Firestore (GCP).

## Arquitectura
Ver `docs/architecture.md` y `docs/firestore-data-model.md` para el detalle completo.

```
Front (React) --HTTPS/Bearer Google ID Token--> Gateway (Node.js) --REST interno--> Service (Java) --> Firestore
```

## Estructura del repositorio
```
.
├── docs/                   # Arquitectura y modelo de datos (ANA)
├── oas/openapi.yaml        # Contrato REST público (Fase 1)
├── scripts-db/             # Índices, reglas y seed de Firestore (Fase 2)
├── sources/
│   ├── gateway-node/        # API Gateway público (Fase 4)
│   └── service-java/        # Service de negocio (Fase 3)
├── ia/                      # Evidencia de los agentes ANA/Dev/QA por fase
└── readme.md                # Este archivo
```

## Requisitos previos
- Node.js ≥ 20
- Java 21 + Maven
- Cuenta GCP con Firestore habilitado (para ejecución real contra la nube)
- `gcloud` CLI (para `gcloud auth application-default login`) y opcionalmente Firebase CLI

## Cómo correr en local

### 1. Base de datos (Firestore)
```bash
cd scripts-db
npm install
gcloud auth application-default login
# Desplegar índice + reglas (requiere firebase.json en el proyecto GCP):
firebase deploy --only firestore:indexes,firestore:rules
node seed.js   # crea 25 tareas de ejemplo para demo-user-001
```
Detalle en `scripts-db/README.md`.

### 2. Service (Java/Spring Boot)
```bash
cd sources/service-java
export GOOGLE_APPLICATION_CREDENTIALS=/ruta/a/tu/service-account.json   # o ADC
export GCP_PROJECT_ID=tu-proyecto-gcp
mvn spring-boot:run
# Queda escuchando en http://localhost:8081
```
Tests: `mvn test` (13 tests, JUnit 5 + Mockito).

### 3. Gateway (Node.js)
```bash
cd sources/gateway-node
cp .env.example .env     # completar GOOGLE_CLIENT_ID real
npm install
npm run dev
# Queda escuchando en http://localhost:3000
```
Tests: `npm test` (7 tests, `node:test`).

### 4. Probar
```bash
curl http://localhost:3000/health
# Resto de endpoints requieren Authorization: Bearer <id_token real de Google>
# Ver colección Postman: sources/gateway-node/test/postman/TaskManager.postman_collection.json
```

## Variables de entorno
| Servicio | Variable | Descripción |
|---|---|---|
| Gateway | `PORT` | Puerto HTTP (default 3000) |
| Gateway | `GOOGLE_CLIENT_ID` | Client ID de Google OAuth (mismo que usa el front) |
| Gateway | `SERVICE_BASE_URL` | URL del Service Java |
| Gateway | `CORS_ALLOWED_ORIGINS` | Orígenes permitidos (coma-separados) |
| Service | `GCP_PROJECT_ID` | Proyecto de Firestore |
| Service | `GOOGLE_APPLICATION_CREDENTIALS` | Service account JSON (solo en local; en Cloud Run se usa la identidad del servicio) |

## Despliegue
**Pendiente** (diferido por decisión del usuario): Service → Cloud Run, Gateway → Cloud Run/App
Engine, con variables de entorno de producción y la URL real reemplazando los placeholders de
`/oas/openapi.yaml` (`servers:`). Ver Fase 6 en `../plan.md` (carpeta `Examen/` del proyecto).

## Patrones de diseño aplicados
- **Repository** y **Strategy** en el Service Java (`sources/service-java/.../repository`,
  `.../validation`).
- **Chain of Responsibility (middleware)** y **Adapter** en el Gateway Node.js
  (`sources/gateway-node/src/middleware`, `.../adapters`).

## Metodología de desarrollo
Desarrollado siguiendo **BMad** con 2+ agentes IA (ANA – Analyst/Architect, Dev, QA), uno por
fase. Evidencia completa (prompts, decisiones, resultados de tests) en `/ia/*.md`.
La especificación OpenAPI se generó con metodología **VibeCoding** (prompt → generación →
revisión contra checklist de requisitos → ajuste), documentado en `ia/ana-fase1.md`.

## Pruebas
| Capa | Herramienta | Resultado |
|---|---|---|
| Service (Java) | JUnit 5 + Mockito | 13/13 passed |
| Gateway (Node.js) | `node:test` | 7/7 passed |
| Contrato | Postman (manual) | Colección en `sources/gateway-node/test/postman/` |

## Licencia / uso
Proyecto desarrollado exclusivamente para el examen práctico de GAPSI.
