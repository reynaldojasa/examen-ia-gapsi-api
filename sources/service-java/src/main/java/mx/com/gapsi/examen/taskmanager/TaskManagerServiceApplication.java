package mx.com.gapsi.examen.taskmanager;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Punto de entrada del Service (lógica de negocio + acceso a Firestore).
 * Solo debe ser alcanzable desde el Gateway Node.js (red interna en Cloud Run).
 */
@SpringBootApplication
public class TaskManagerServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(TaskManagerServiceApplication.class, args);
    }
}
