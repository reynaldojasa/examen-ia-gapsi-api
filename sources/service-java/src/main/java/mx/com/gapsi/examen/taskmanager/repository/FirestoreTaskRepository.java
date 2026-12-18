package mx.com.gapsi.examen.taskmanager.repository;

import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.*;
import mx.com.gapsi.examen.taskmanager.model.Task;
import mx.com.gapsi.examen.taskmanager.model.TaskPage;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ExecutionException;
import java.nio.charset.StandardCharsets;

/**
 * Implementación del patrón Repository usando el SDK de Firestore (Admin).
 * Única clase que conoce el detalle de Firestore (queries, colección, cursor).
 */
@Repository
public class FirestoreTaskRepository implements TaskRepository {

    private static final String COLLECTION = "tasks";

    private final Firestore firestore;

    public FirestoreTaskRepository(Firestore firestore) {
        this.firestore = firestore;
    }

    @Override
    public TaskPage findByUser(String userId, int limit, String cursor) {
        try {
            Query query = firestore.collection(COLLECTION)
                    .whereEqualTo("userId", userId)
                    .orderBy("createdAt", Query.Direction.DESCENDING)
                    .limit(limit + 1); // pedimos 1 extra para saber si hay siguiente página

            if (cursor != null && !cursor.isBlank()) {
                query = query.startAfter(decodeCursorTimestamp(cursor));
            }

            List<QueryDocumentSnapshot> docs = query.get().get().getDocuments();

            boolean hasMore = docs.size() > limit;
            List<QueryDocumentSnapshot> page = hasMore ? docs.subList(0, limit) : docs;

            List<Task> items = new ArrayList<>();
            for (QueryDocumentSnapshot doc : page) {
                items.add(toTask(doc));
            }

            String nextCursor = null;
            if (hasMore && !page.isEmpty()) {
                QueryDocumentSnapshot last = page.get(page.size() - 1);
                nextCursor = encodeCursorTimestamp(last.getTimestamp("createdAt"));
            }

            return new TaskPage(items, nextCursor);
        } catch (InterruptedException | ExecutionException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Error consultando Firestore", e);
        }
    }

    @Override
    public Optional<Task> findByIdAndUser(String taskId, String userId) {
        try {
            DocumentSnapshot doc = firestore.collection(COLLECTION).document(taskId).get().get();
            if (!doc.exists()) return Optional.empty();
            Task task = toTask(doc);
            if (!userId.equals(task.getUserId())) return Optional.empty(); // no es dueño
            return Optional.of(task);
        } catch (InterruptedException | ExecutionException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Error consultando Firestore", e);
        }
    }

    @Override
    public Task create(Task task) {
        try {
            DocumentReference ref = firestore.collection(COLLECTION).document(); // id autogenerado
            ApiFuture<WriteResult> future = ref.set(task);
            future.get();
            task.setId(ref.getId());
            return task;
        } catch (InterruptedException | ExecutionException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Error creando tarea en Firestore", e);
        }
    }

    @Override
    public Task update(Task task) {
        try {
            DocumentReference ref = firestore.collection(COLLECTION).document(task.getId());
            ref.set(task).get();
            return task;
        } catch (InterruptedException | ExecutionException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Error actualizando tarea en Firestore", e);
        }
    }

    @Override
    public void deleteByIdAndUser(String taskId, String userId) {
        try {
            firestore.collection(COLLECTION).document(taskId).delete().get();
        } catch (InterruptedException | ExecutionException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Error eliminando tarea en Firestore", e);
        }
    }

    private Task toTask(DocumentSnapshot doc) {
        Task task = doc.toObject(Task.class);
        if (task != null) {
            task.setId(doc.getId());
        }
        return task;
    }

    // Cursor opaco: base64 del epoch-millis de createdAt del último elemento de la página anterior.
    private String encodeCursorTimestamp(com.google.cloud.Timestamp ts) {
        long millis = ts.toDate().getTime();
        return Base64.getUrlEncoder().withoutPadding()
                .encodeToString(String.valueOf(millis).getBytes(StandardCharsets.UTF_8));
    }

    private com.google.cloud.Timestamp decodeCursorTimestamp(String cursor) {
        String decoded = new String(Base64.getUrlDecoder().decode(cursor), StandardCharsets.UTF_8);
        long millis = Long.parseLong(decoded);
        return com.google.cloud.Timestamp.ofTimeSecondsAndNanos(millis / 1000, (int) ((millis % 1000) * 1_000_000));
    }
}
