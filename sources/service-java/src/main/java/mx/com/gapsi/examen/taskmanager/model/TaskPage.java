package mx.com.gapsi.examen.taskmanager.model;

/**
 * Página de resultados para la paginación por cursor usada en el scroll infinito.
 */
public class TaskPage {

    private final java.util.List<Task> items;
    private final String nextCursor; // null si no hay más páginas

    public TaskPage(java.util.List<Task> items, String nextCursor) {
        this.items = items;
        this.nextCursor = nextCursor;
    }

    public java.util.List<Task> getItems() {
        return items;
    }

    public String getNextCursor() {
        return nextCursor;
    }
}
