package mx.com.gapsi.examen.taskmanager.validation;

import mx.com.gapsi.examen.taskmanager.exception.InvalidTaskException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Tests de la estrategia de validación por defecto (patrón Strategy). */
class DefaultTaskValidationStrategyTest {

    private final DefaultTaskValidationStrategy strategy = new DefaultTaskValidationStrategy();

    @Test
    void tituloValido_noLanzaExcepcion() {
        assertDoesNotThrow(() -> strategy.validate("Tarea válida", "descripción corta"));
    }

    @Test
    void tituloNulo_lanzaInvalidTaskException() {
        assertThrows(InvalidTaskException.class, () -> strategy.validate(null, "desc"));
    }

    @Test
    void tituloEnBlanco_lanzaInvalidTaskException() {
        assertThrows(InvalidTaskException.class, () -> strategy.validate("   ", "desc"));
    }

    @Test
    void descripcionDemasiadoLarga_lanzaInvalidTaskException() {
        String descripcionLarga = "x".repeat(2001);
        assertThrows(InvalidTaskException.class, () -> strategy.validate("Titulo", descripcionLarga));
    }
}
