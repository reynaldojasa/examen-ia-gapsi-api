# Multi-stage build: compila con Maven y corre con un JRE ligero.
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
# Cachea dependencias en una capa separada
RUN mvn -q -B dependency:go-offline || true
COPY src ./src
RUN mvn -q -B -DskipTests package

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar

# En Cloud Run, PORT lo inyecta la plataforma; application.yml usa 8081 por
# defecto para desarrollo local, pero el runtime respeta $PORT si se mapea.
ENV JAVA_OPTS=""
EXPOSE 8081
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -Dserver.port=${PORT:-8081} -jar app.jar"]
