package ru.taskmanager.algo;

import org.junit.jupiter.api.Test;
import ru.taskmanager.model.Priority;
import ru.taskmanager.model.Task;
import static org.junit.jupiter.api.Assertions.*;

class TaskGraphTest {
    @Test void removesDependencySafelyEvenForUnknownNodes() {
        TaskGraph graph = new TaskGraph();
        Task task = new Task("A", Priority.LOW); graph.addTask(task);
        assertDoesNotThrow(() -> graph.removeDependency(task.getId(), java.util.UUID.randomUUID()));
    }
}
