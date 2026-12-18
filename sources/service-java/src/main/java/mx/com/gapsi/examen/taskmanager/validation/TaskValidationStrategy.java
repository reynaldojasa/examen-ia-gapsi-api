package mx.com.gapsi.examen.taskmanager.validation;

/**
 * Patrón: Strategy.
 * Permite añadir/cambiar reglas de validación de una tarea sin tocar TaskService.
 */
public interface TaskValidationStrategy {

    /**
     * @throws mx.com.gapsi.examen.taskmanager.exception.InvalidTaskException si la tarea no es válida
     */
    void validate(String title, String description);
}
