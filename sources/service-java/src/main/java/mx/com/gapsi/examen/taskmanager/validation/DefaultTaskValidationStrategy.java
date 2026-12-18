package mx.com.gapsi.examen.taskmanager.validation;

import mx.com.gapsi.examen.taskmanager.exception.InvalidTaskException;
import org.springframework.stereotype.Component;

/**
 * Implementación por defecto (Strategy concreta) de las reglas de negocio del examen:
 * título obligatorio, longitudes máximas razonables.
 */
@Component
public class DefaultTaskValidationStrategy implements TaskValidationStrategy {

    private static final int TITLE_MAX_LENGTH = 200;
    private static final int DESCRIPTION_MAX_LENGTH = 2000;

    @Override
    public void validate(String title, String description) {
        if (title == null || title.isBlank()) {
            throw new InvalidTaskException("El título es obligatorio");
        }
        if (title.length() > TITLE_MAX_LENGTH) {
            throw new InvalidTaskException("El título excede " + TITLE_MAX_LENGTH + " caracteres");
        }
        if (description != null && description.length() > DESCRIPTION_MAX_LENGTH) {
            throw new InvalidTaskException("La descripción excede " + DESCRIPTION_MAX_LENGTH + " caracteres");
        }
    }
}
