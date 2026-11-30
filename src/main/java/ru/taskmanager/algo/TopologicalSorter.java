
package ru.taskmanager.algo;

import java.util.*;

public class TopologicalSorter {

    public List<UUID> sort(TaskGraph graph) {
        Map<UUID, Integer> inDegree = new HashMap<>();

        for (UUID id : graph.getTaskIds()) {
            inDegree.put(id, graph.getPredecessors(id).size());
        }

        Queue<UUID> queue = new ArrayDeque<>();

        inDegree.forEach((id, degree) -> {
            if (degree == 0) {
                queue.add(id);
            }
        });

        List<UUID> result = new ArrayList<>();

        while (!queue.isEmpty()) {
            UUID current = queue.remove();
            result.add(current);

            for (UUID successor : graph.getSuccessors(current)) {
                int degree = inDegree.merge(
                    successor, -1, Integer::sum
                );

                if (degree == 0) {
                    queue.add(successor);
                }
            }
        }

        if (result.size() != graph.size()) {
            throw new IllegalStateException(
                "Граф содержит цикл"
            );
        }

        return result;
    }

    public boolean isAcyclic(TaskGraph graph) {
        try {
            sort(graph);
            return true;
        } catch (IllegalStateException exception) {
            return false;
        }
    }
}
