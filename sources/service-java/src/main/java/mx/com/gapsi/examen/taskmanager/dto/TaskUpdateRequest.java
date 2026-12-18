package mx.com.gapsi.examen.taskmanager.dto;

import jakarta.validation.constraints.Size;

/** Payload de actualización de tarea: todos los campos son opcionales (PATCH parcial). */
public class TaskUpdateRequest {

    @Size(max = 200)
    private String title;

    @Size(max = 2000)
    private String description;

    private Boolean completed;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Boolean getCompleted() {
        return completed;
    }

    public void setCompleted(Boolean completed) {
        this.completed = completed;
    }
}
