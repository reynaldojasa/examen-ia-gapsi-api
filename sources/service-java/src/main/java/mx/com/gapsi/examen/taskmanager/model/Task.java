package mx.com.gapsi.examen.taskmanager.model;

import com.google.cloud.Timestamp;

/**
 * Entidad de dominio Task. Mapea el documento de la colección `tasks` en Firestore.
 */
public class Task {

    private String id;
    private String title;
    private String description;
    private boolean completed;
    private String userId;
    private Timestamp createdAt;

    public Task() {
        // Requerido por el mapeo automático de Firestore (toObject)
    }

    public Task(String id, String title, String description, boolean completed,
                String userId, Timestamp createdAt) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.completed = completed;
        this.userId = userId;
        this.createdAt = createdAt;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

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

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }
}
