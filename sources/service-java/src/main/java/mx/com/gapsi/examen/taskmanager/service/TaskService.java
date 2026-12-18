package mx.com.gapsi.examen.taskmanager.service;

import com.google.cloud.Timestamp;
import mx.com.gapsi.examen.taskmanager.exception.TaskNotFoundException;
import mx.com.gapsi.examen.taskmanager.model.Task;
import mx.com.gapsi.examen.taskmanager.model.TaskPage;
import mx.com.gapsi.examen.taskmanager.repository.TaskRepository;
import mx.com.gapsi.examen.taskmanager.validation.TaskValidationStrategy;
import org.springframework.stereotype.Service;

/**
 * Lógica de negocio de Task. Depende de abstracciones (Repository, Strategy),
 * no de Firestore directamente — facilita pruebas unitarias con mocks.
 */
@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final TaskValidationStrategy validationStrategy;

    public TaskService(TaskRepository taskRepository, TaskValidationStrategy validationStrategy) {
        this.taskRepository = taskRepository;
        this.validationStrategy = validationStrategy;
    }

    public TaskPage list(String userId, int limit, String cursor) {
        int safeLimit = (limit <= 0 || limit > 100) ? 20 : limit;
        return taskRepository.findByUser(userId, safeLimit, cursor);
    }

    public Task create(String userId, String title, String description) {
        validationStrategy.validate(title, description);
        Task task = new Task(null, title, description, false, userId, Timestamp.now());
        return taskRepository.create(task);
    }

    public Task update(String userId, String taskId, String title, String description, Boolean completed) {
        Task existing = taskRepository.findByIdAndUser(taskId, userId)
                .orElseThrow(() -> new TaskNotFoundException("Tarea no encontrada: " + taskId));

        String newTitle = (title != null) ? title : existing.getTitle();
        String newDescription = (description != null) ? description : existing.getDescription();
        if (title != null) {
            validationStrategy.validate(newTitle, newDescription);
        }

        existing.setTitle(newTitle);
        existing.setDescription(newDescription);
        if (completed != null) {
            existing.setCompleted(completed);
        }
        return taskRepository.update(existing);
    }

    public void delete(String userId, String taskId) {
        taskRepository.findByIdAndUser(taskId, userId)
                .orElseThrow(() -> new TaskNotFoundException("Tarea no encontrada: " + taskId));
        taskRepository.deleteByIdAndUser(taskId, userId);
    }
}
