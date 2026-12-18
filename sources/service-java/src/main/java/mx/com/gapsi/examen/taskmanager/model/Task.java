package mx.com.gapsi.examen.taskmanager.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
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

    // Fix QA (bug: "NaN-undefined-NaN · NaN:NaN" en el front): Jackson serializaba este
    // Timestamp crudo como {"seconds":..,"nanos":..}. @JsonIgnore evita eso; Firestore sigue
    // leyendo/escribiendo este getter/setter igual (usa su propio mapeo por reflexión, no Jackson).
    @JsonIgnore
    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    /** Expone createdAt como ISO-8601 bajo la clave "createdAt" para el contrato de la API. */
    @JsonProperty("createdAt")
    public String getCreatedAtIso() {
        return createdAt != null ? createdAt.toDate().toInstant().toString() : null;
    }
}
