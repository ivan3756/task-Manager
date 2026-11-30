
package ru.taskmanager.algo;

import java.util.*;

public class GraphTraversal {

    public List<UUID> breadthFirst(
        TaskGraph graph,
        UUID start
    ) {
        if (!graph.contains(start)) {
            return List.of();
        }

        List<UUID> result = new ArrayList<>();
        Set<UUID> visited = new HashSet<>();
        Queue<UUID> queue = new ArrayDeque<>();

        queue.add(start);
        visited.add(start);

        while (!queue.isEmpty()) {
            UUID current = queue.remove();
            result.add(current);

            for (UUID next : graph.getSuccessors(current)) {
                if (visited.add(next)) {
                    queue.add(next);
                }
            }
        }

        return result;
    }

    public List<UUID> depthFirst(
        TaskGraph graph,
        UUID start
    ) {
        if (!graph.contains(start)) {
            return List.of();
        }

        List<UUID> result = new ArrayList<>();
        Set<UUID> visited = new HashSet<>();

        dfs(start, graph, visited, result);
        return result;
    }

    private void dfs(
        UUID current,
        TaskGraph graph,
        Set<UUID> visited,
        List<UUID> result
    ) {
        if (!visited.add(current)) {
            return;
        }

        result.add(current);

        for (UUID next : graph.getSuccessors(current)) {
            dfs(next, graph, visited, result);
        }
    }
}
