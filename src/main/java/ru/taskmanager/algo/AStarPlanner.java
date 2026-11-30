
package ru.taskmanager.algo;

import ru.taskmanager.model.Task;

import java.util.*;

public class AStarPlanner {

    private record Node(
        UUID id,
        int cost,
        int estimate
    ) {
        int score() {
            return cost + estimate;
        }
    }

    public List<UUID> findPath(
        TaskGraph graph,
        UUID start,
        UUID goal
    ) {
        if (!graph.contains(start) || !graph.contains(goal)) {
            return List.of();
        }

        PriorityQueue<Node> open = new PriorityQueue<>(
            Comparator.comparingInt(Node::score)
        );

        Map<UUID, Integer> costs = new HashMap<>();
        Map<UUID, UUID> parent = new HashMap<>();

        costs.put(start, 0);
        open.add(new Node(start, 0, heuristic(graph, start, goal)));

        while (!open.isEmpty()) {
            Node current = open.poll();

            if (current.cost() != costs.getOrDefault(
                current.id(), Integer.MAX_VALUE
            )) {
                continue;
            }

            if (current.id().equals(goal)) {
                return reconstruct(parent, goal);
            }

            for (UUID next : graph.getSuccessors(current.id())) {
                Task task = graph.getTask(next);

                int edgeCost = Math.max(
                    1, task.getEstimatedMinutes()
                );

                int candidate = current.cost() + edgeCost;

                if (candidate < costs.getOrDefault(
                    next, Integer.MAX_VALUE
                )) {
                    costs.put(next, candidate);
                    parent.put(next, current.id());

                    open.add(new Node(
                        next,
                        candidate,
                        heuristic(graph, next, goal)
                    ));
                }
            }
        }

        return List.of();
    }

    private int heuristic(
        TaskGraph graph,
        UUID current,
        UUID goal
    ) {
        // Допустимая нижняя оценка для графа зависимостей.
        return current.equals(goal)
            ? 0
            : Math.max(
                0,
                graph.getTask(goal).getEstimatedMinutes()
            );
    }

    private List<UUID> reconstruct(
        Map<UUID, UUID> parent,
        UUID goal
    ) {
        LinkedList<UUID> path = new LinkedList<>();
        UUID current = goal;

        while (current != null) {
            path.addFirst(current);
            current = parent.get(current);
        }

        return path;
    }
}
