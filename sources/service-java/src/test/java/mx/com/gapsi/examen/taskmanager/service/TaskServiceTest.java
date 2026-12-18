package mx.com.gapsi.examen.taskmanager.service;

import com.google.cloud.Timestamp;
import mx.com.gapsi.examen.taskmanager.exception.InvalidTaskException;
import mx.com.gapsi.examen.taskmanager.exception.TaskNotFoundException;
import mx.com.gapsi.examen.taskmanager.model.Task;
import mx.com.gapsi.examen.taskmanager.model.TaskPage;
import mx.com.gapsi.examen.taskmanager.repository.TaskRepository;
import mx.com.gapsi.examen.taskmanager.validation.DefaultTaskValidationStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * Tests unitarios de TaskService (Fase 5, QA).
 * El repositorio se mockea (gracias al patrón Repository de Fase 3) para no
 * depender de Firestore real; la estrategia de validación usa la implementación
 * real por defecto, ya que es la regla de negocio que queremos verificar también.
 */
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    private TaskService taskService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        taskService = new TaskService(taskRepository, new DefaultTaskValidationStrategy());
    }

    @Test
    void list_delegaAlRepositorioConLimiteValido() {
        TaskPage expected = new TaskPage(List.of(), null);
        when(taskRepository.findByUser("user-1", 10, null)).thenReturn(expected);

        TaskPage result = taskService.list("user-1", 10, null);

        assertSame(expected, result);
        verify(taskRepository).findByUser("user-1", 10, null);
    }

    @Test
    void list_limiteCeroOnegativo_seNormalizaA20() {
        taskService.list("user-1", 0, null);
        verify(taskRepository).findByUser("user-1", 20, null);
    }

    @Test
    void list_limiteMayorA100_seNormalizaA20() {
        taskService.list("user-1", 500, null);
        verify(taskRepository).findByUser("user-1", 20, null);
    }

    @Test
    void create_conTituloValido_persisteYDevuelveLaTarea() {
        when(taskRepository.create(any(Task.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Task created = taskService.create("user-1", "Comprar leche", "2 litros");

        assertEquals("user-1", created.getUserId());
        assertEquals("Comprar leche", created.getTitle());
        assertFalse(created.isCompleted());
        verify(taskRepository).create(any(Task.class));
    }

    @Test
    void create_conTituloVacio_lanzaInvalidTaskException() {
        assertThrows(InvalidTaskException.class, () -> taskService.create("user-1", "  ", "desc"));
        verify(taskRepository, never()).create(any());
    }

    @Test
    void create_conTituloDemasiadoLargo_lanzaInvalidTaskException() {
        String tituloLargo = "a".repeat(201);
        assertThrows(InvalidTaskException.class, () -> taskService.create("user-1", tituloLargo, null));
    }

    @Test
    void update_marcaCompletada_sinTocarOtrosCampos() {
        Task existing = new Task("task-1", "Original", "desc", false, "user-1", Timestamp.now());
        when(taskRepository.findByIdAndUser("task-1", "user-1")).thenReturn(Optional.of(existing));
        when(taskRepository.update(any(Task.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Task updated = taskService.update("user-1", "task-1", null, null, true);

        assertTrue(updated.isCompleted());
        assertEquals("Original", updated.getTitle());
    }

    @Test
    void update_tareaInexistente_lanzaTaskNotFoundException() {
        when(taskRepository.findByIdAndUser(eq("task-x"), eq("user-1"))).thenReturn(Optional.empty());

        assertThrows(TaskNotFoundException.class,
                () -> taskService.update("user-1", "task-x", null, null, true));
    }

    @Test
    void delete_tareaDeOtroUsuario_lanzaTaskNotFoundException() {
        when(taskRepository.findByIdAndUser("task-1", "user-2")).thenReturn(Optional.empty());

        assertThrows(TaskNotFoundException.class, () -> taskService.delete("user-2", "task-1"));
        verify(taskRepository, never()).deleteByIdAndUser(any(), any());
    }

    @Test
    void delete_tareaPropia_eliminaCorrectamente() {
        Task existing = new Task("task-1", "T", "D", false, "user-1", Timestamp.now());
        when(taskRepository.findByIdAndUser("task-1", "user-1")).thenReturn(Optional.of(existing));

        taskService.delete("user-1", "task-1");

        verify(taskRepository).deleteByIdAndUser("task-1", "user-1");
    }
}
