package mx.com.gapsi.examen.taskmanager.exception;

/** Error de negocio: la tarea no existe o no pertenece al usuario que la solicita. */
public class TaskNotFoundException extends RuntimeException {
    public TaskNotFoundException(String message) {
        super(message);
    }
}
