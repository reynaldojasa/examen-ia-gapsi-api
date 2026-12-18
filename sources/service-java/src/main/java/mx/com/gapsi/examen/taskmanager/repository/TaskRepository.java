package mx.com.gapsi.examen.taskmanager.repository;

import mx.com.gapsi.examen.taskmanager.model.Task;
import mx.com.gapsi.examen.taskmanager.model.TaskPage;

import java.util.Optional;

/**
 * Patrón: Repository.
 * Aísla la lógica de negocio (TaskService) del detalle de acceso a datos
 * (Firestore hoy; podría cambiar de motor sin tocar TaskService).
 * Facilita además tests con una implementación en memoria (mock).
 */
public interface TaskRepository {

    TaskPage findByUser(String userId, int limit, String cursor);

    Optional<Task> findByIdAndUser(String taskId, String userId);

    Task create(Task task);

    Task update(Task task);

    void deleteByIdAndUser(String taskId, String userId);
}
