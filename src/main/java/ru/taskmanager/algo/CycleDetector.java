
package ru.taskmanager.algo;

import java.util.*;

public class CycleDetector {

    public boolean hasCycle(TaskGraph graph) {
        Set<UUID> visited = new HashSet<>();
        Set<UUID> active = new HashSet<>();

        for (UUID id : graph.getTaskIds()) {
            if (!visited.contains(id)
                && dfs(id, graph, visited, active)) {
                return true;
            }
        }

        return false;
    }

    private boolean dfs(
        UUID current,
        TaskGraph graph,
        Set<UUID> visited,
        Set<UUID> active
    ) {
        visited.add(current);
        active.add(current);

        for (UUID next : graph.getSuccessors(current)) {
            if (active.contains(next)) {
                return true;
            }

            if (!visited.contains(next)
                && dfs(next, graph, visited, active)) {
                return true;
            }
        }

        active.remove(current);
        return false;
    }

    public List<UUID> findCycle(TaskGraph graph) {
        Set<UUID> visited = new HashSet<>();
        Set<UUID> active = new HashSet<>();
        Map<UUID, UUID> parent = new HashMap<>();

        for (UUID id : graph.getTaskIds()) {
            if (!visited.contains(id)) {
                List<UUID> cycle = dfsFind(
                    id, graph, visited, active, parent
                );

                if (!cycle.isEmpty()) {
                    return cycle;
                }
            }
        }

        return List.of();
    }

    private List<UUID> dfsFind(
        UUID current,
        TaskGraph graph,
        Set<UUID> visited,
        Set<UUID> active,
        Map<UUID, UUID> parent
    ) {
        visited.add(current);
        active.add(current);

        for (UUID next : graph.getSuccessors(current)) {
            if (active.contains(next)) {
                List<UUID> cycle = new ArrayList<>();
                cycle.add(next);

                UUID node = current;

                while (!node.equals(next)) {
                    cycle.add(node);
                    node = parent.get(node);
                }

                cycle.add(next);
                Collections.reverse(cycle);
                return cycle;
            }

            if (!visited.contains(next)) {
                parent.put(next, current);

                List<UUID> result = dfsFind(
                    next, graph, visited, active, parent
                );

                if (!result.isEmpty()) {
                    return result;
                }
            }
        }

        active.remove(current);
        return List.of();
    }
}
