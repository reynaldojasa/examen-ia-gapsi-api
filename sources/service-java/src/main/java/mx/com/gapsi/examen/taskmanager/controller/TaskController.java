package mx.com.gapsi.examen.taskmanager.controller;

import jakarta.validation.Valid;
import mx.com.gapsi.examen.taskmanager.dto.TaskCreateRequest;
import mx.com.gapsi.examen.taskmanager.dto.TaskUpdateRequest;
import mx.com.gapsi.examen.taskmanager.model.Task;
import mx.com.gapsi.examen.taskmanager.model.TaskPage;
import mx.com.gapsi.examen.taskmanager.service.TaskService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * API REST interna, consumida únicamente por el Gateway Node.js (no expuesta a internet).
 * El Gateway ya verificó el ID Token de Google; aquí se recibe el userId vía header
 * `X-User-Id` y se confía en él (red interna, ver docs/architecture.md).
 */
@RestController
@RequestMapping("/internal/tasks")
public class TaskController {

    private static final String USER_ID_HEADER = "X-User-Id";

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @GetMapping
    public TaskPage list(@RequestHeader(USER_ID_HEADER) String userId,
                          @RequestParam(defaultValue = "20") int limit,
                          @RequestParam(required = false) String cursor) {
        return taskService.list(userId, limit, cursor);
    }

    @PostMapping
    public ResponseEntity<Task> create(@RequestHeader(USER_ID_HEADER) String userId,
                                        @Valid @RequestBody TaskCreateRequest request) {
        Task created = taskService.create(userId, request.getTitle(), request.getDescription());
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PatchMapping("/{id}")
    public Task update(@RequestHeader(USER_ID_HEADER) String userId,
                        @PathVariable("id") String taskId,
                        @Valid @RequestBody TaskUpdateRequest request) {
        return taskService.update(userId, taskId, request.getTitle(),
                request.getDescription(), request.getCompleted());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@RequestHeader(USER_ID_HEADER) String userId,
                                        @PathVariable("id") String taskId) {
        taskService.delete(userId, taskId);
        return ResponseEntity.noContent().build();
    }
}
