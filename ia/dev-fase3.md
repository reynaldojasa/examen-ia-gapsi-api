# Agente Dev — Fase 3 (Service Java/Spring Boot)

## Alcance
Implementación del Service interno (lógica de negocio + Firestore), siguiendo el diseño de
Fase 1 (ANA): `/sources/service-java/`.

## Estructura
```
sources/service-java/
├── pom.xml                 (Spring Boot 3.3, Java 21, google-cloud-firestore)
├── src/main/resources/application.yml
└── src/main/java/mx/com/gapsi/examen/taskmanager/
    ├── TaskManagerServiceApplication.java
    ├── config/FirestoreConfig.java        (Application Default Credentials)
    ├── model/Task.java, TaskPage.java
    ├── repository/TaskRepository.java     (interfaz — patrón Repository)
    ├── repository/FirestoreTaskRepository.java  (impl. con cursor de paginación)
    ├── validation/TaskValidationStrategy.java   (interfaz — patrón Strategy)
    ├── validation/DefaultTaskValidationStrategy.java
    ├── service/TaskService.java           (lógica de negocio, depende de abstracciones)
    ├── dto/TaskCreateRequest.java, TaskUpdateRequest.java
    ├── controller/TaskController.java     (REST interno /internal/tasks)
    └── exception/InvalidTaskException.java, TaskNotFoundException.java, GlobalExceptionHandler.java
```

## Patrones de diseño aplicados (comentados en el código con `// Patrón: X`)
- **Repository** (`TaskRepository` / `FirestoreTaskRepository`): `TaskService` depende de la
  interfaz, no de Firestore directamente — permite sustituir el motor de datos o mockear en tests.
- **Strategy** (`TaskValidationStrategy` / `DefaultTaskValidationStrategy`): las reglas de
  validación de una tarea están encapsuladas y son intercambiables sin tocar `TaskService`.

## Decisiones técnicas
- API interna en `/internal/tasks`, consumida solo por el Gateway (no expuesta a internet) —
  autenticación por header `X-User-Id` ya verificado por el Gateway (ver `docs/architecture.md`).
- Paginación por cursor implementada con `startAfter` + codificación base64 del timestamp —
  evita exponer detalles de Firestore al cliente del cursor.
- `GlobalExceptionHandler` traduce excepciones de negocio al esquema `Error` del contrato OpenAPI.
- Scripts/archivos todos por debajo del límite de 400 líneas (el más largo, 136 líneas).

## Verificación realizada
- `mvn -DskipTests compile` ejecutado localmente (Java 21 + Maven instalados vía Homebrew) →
  **compiló sin errores**. No se corrieron tests unitarios todavía (eso es Fase 5, QA) ni se
  desplegó (Fase 6).

## Pendiente para fases siguientes
- Fase 4: Gateway Node.js que consuma este Service.
- Fase 5 (QA): tests unitarios de `TaskService`/`FirestoreTaskRepository` con mocks.
- Fase 6: Dockerfile + despliegue en Cloud Run.
