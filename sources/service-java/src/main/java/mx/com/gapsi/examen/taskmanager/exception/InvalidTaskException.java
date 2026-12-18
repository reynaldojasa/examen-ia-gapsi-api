package mx.com.gapsi.examen.taskmanager.exception;

/** Error de negocio: tarea con datos inválidos (título vacío, demasiado largo, etc.). */
public class InvalidTaskException extends RuntimeException {
    public InvalidTaskException(String message) {
        super(message);
    }
}
