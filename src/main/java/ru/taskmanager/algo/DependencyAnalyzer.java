
package ru.taskmanager.algo;

import ru.taskmanager.model.Task;
import ru.taskmanager.model.TaskStatus;

import java.util.*;

public class DependencyAnalyzer {

    public boolean areDependenciesCompleted(
        TaskGraph graph,
        UUID taskId
    ) {
        for (UUID predecessor :
            graph.getPredecessors(taskId)) {

            Task task = graph.getTask(predecessor);

            if (task == null
                || task.getStatus() != TaskStatus.DONE) {
                return false;
            }
        }

        return true;
    }

    public List<UUID> getReadyTasks(TaskGraph graph) {
        List<UUID> result = new ArrayList<>();

        for (UUID id : graph.getTaskIds()) {
            Task task = graph.getTask(id);

            if (task.getStatus() == TaskStatus.TODO
                && areDependenciesCompleted(graph, id)) {
                result.add(id);
            }
        }

        return result;
    }

    public List<UUID> getBlockedTasks(TaskGraph graph) {
        List<UUID> result = new ArrayList<>();

        for (UUID id : graph.getTaskIds()) {
            Task task = graph.getTask(id);

            if (!task.getStatus().isFinished()
                && !areDependenciesCompleted(graph, id)) {
                result.add(id);
            }
        }

        return result;
    }

    public Set<UUID> getAllDependents(
        TaskGraph graph,
        UUID taskId
    ) {
        Set<UUID> result = new LinkedHashSet<>();
        Queue<UUID> queue = new ArrayDeque<>();

        queue.add(taskId);

        while (!queue.isEmpty()) {
            UUID current = queue.remove();

            for (UUID successor :
                graph.getSuccessors(current)) {
                if (result.add(successor)) {
                    queue.add(successor);
                }
            }
        }

        return result;
    }
}
