#!/usr/bin/env bash
# Despliegue del backend (Service Java + Gateway Node) a Cloud Run.
# NO SE EJECUTA AUTOMÁTICAMENTE — requiere que el usuario:
#   1. Tenga gcloud CLI autenticado (`gcloud auth login`)
#   2. Haya creado el proyecto GCP y habilitado Cloud Run, Artifact Registry, Firestore
#   3. Reemplace las variables de la sección CONFIG de abajo
#
# Uso: bash deploy/deploy-backend.sh

set -euo pipefail

# ====== CONFIG (reemplazar antes de ejecutar) ======
PROJECT_ID="examen-ia-gapsi-518117"   # tu proyecto GCP
REGION="us-central1"
SERVICE_JAVA_NAME="task-manager-service"
GATEWAY_NAME="task-manager-gateway"
GOOGLE_CLIENT_ID="90450759479-orpfsoca36v87k4j2s3lq3bp09k6ju96.apps.googleusercontent.com"
CORS_ALLOWED_ORIGINS="https://TU-FRONT.web.app"
AR_REPO="${REGION}-docker.pkg.dev/${PROJECT_ID}/task-manager"
# =====================================================

echo "== 1. Build y deploy del Service Java (URL no publicada; sin IAM/VPC — ver deploy/DECISION-exposicion-service-java.md) =="
gcloud builds submit sources/service-java \
  --tag "gcr.io/${PROJECT_ID}/${SERVICE_JAVA_NAME}" \
  --project "${PROJECT_ID}"

gcloud run deploy "${SERVICE_JAVA_NAME}" \
  --image "gcr.io/${PROJECT_ID}/${SERVICE_JAVA_NAME}" \
  --region "${REGION}" \
  --project "${PROJECT_ID}" \
  --allow-unauthenticated \
  --set-env-vars "GCP_PROJECT_ID=${PROJECT_ID}"

SERVICE_URL=$(gcloud run services describe "${SERVICE_JAVA_NAME}" \
  --region "${REGION}" --project "${PROJECT_ID}" --format="value(status.url)")
echo "Service Java desplegado en: ${SERVICE_URL}"

echo "== 2. Build y deploy del Gateway Node (público) =="
gcloud builds submit sources/gateway-node \
  --tag "${AR_REPO}/${GATEWAY_NAME}" \
  --project "${PROJECT_ID}"

gcloud run deploy "${GATEWAY_NAME}" \
  --image "${AR_REPO}/${GATEWAY_NAME}" \
  --region "${REGION}" \
  --project "${PROJECT_ID}" \
  --allow-unauthenticated \
  --set-env-vars "GOOGLE_CLIENT_ID=${GOOGLE_CLIENT_ID},SERVICE_BASE_URL=${SERVICE_URL},CORS_ALLOWED_ORIGINS=${CORS_ALLOWED_ORIGINS}"

GATEWAY_URL=$(gcloud run services describe "${GATEWAY_NAME}" \
  --region "${REGION}" --project "${PROJECT_ID}" --format="value(status.url)")
echo "Gateway desplegado en: ${GATEWAY_URL}"
echo "Actualiza /oas/openapi.yaml (servers:) y el .env del front con esta URL."
