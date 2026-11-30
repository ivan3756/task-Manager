
package ru.taskmanager.algo;

import ru.taskmanager.model.Task;

import java.util.*;

public class CriticalPathCalculator {

    public record Timing(
        UUID taskId,
        int earliestStart,
        int earliestFinish,
        int latestStart,
        int latestFinish,
        int slack
    ) {
        public boolean isCritical() {
            return slack == 0;
        }
    }

    public record Result(
        List<UUID> criticalPath,
        Map<UUID, Timing> timings,
        int totalDuration
    ) {
    }

    public Result calculate(TaskGraph graph) {
        List<UUID> order =
            new TopologicalSorter().sort(graph);

        Map<UUID, Integer> earliestStart = new HashMap<>();
        Map<UUID, Integer> earliestFinish = new HashMap<>();

        for (UUID id : order) {
            int start = 0;

            for (UUID predecessor : graph.getPredecessors(id)) {
                start = Math.max(
                    start,
                    earliestFinish.get(predecessor)
                );
            }

            int duration = Math.max(
                0,
                graph.getTask(id).getEstimatedMinutes()
            );

            earliestStart.put(id, start);
            earliestFinish.put(id, start + duration);
        }

        int total = earliestFinish.values()
            .stream()
            .mapToInt(Integer::intValue)
            .max()
            .orElse(0);

        Map<UUID, Integer> latestStart = new HashMap<>();
        Map<UUID, Integer> latestFinish = new HashMap<>();

        List<UUID> reverse = new ArrayList<>(order);
        Collections.reverse(reverse);

        for (UUID id : reverse) {
            int finish = total;

            if (!graph.getSuccessors(id).isEmpty()) {
                finish = Integer.MAX_VALUE;

                for (UUID successor : graph.getSuccessors(id)) {
                    finish = Math.min(
                        finish,
                        latestStart.get(successor)
                    );
                }
            }

            int duration = Math.max(
                0,
                graph.getTask(id).getEstimatedMinutes()
            );

            latestFinish.put(id, finish);
            latestStart.put(id, finish - duration);
        }

        Map<UUID, Timing> timings = new LinkedHashMap<>();

        for (UUID id : order) {
            int slack = latestStart.get(id)
                - earliestStart.get(id);

            timings.put(
                id,
                new Timing(
                    id,
                    earliestStart.get(id),
                    earliestFinish.get(id),
                    latestStart.get(id),
                    latestFinish.get(id),
                    slack
                )
            );
        }

        List<UUID> criticalPath = findCriticalPath(
            graph, timings
        );

        return new Result(
            criticalPath,
            timings,
            total
        );
    }

    private List<UUID> findCriticalPath(
        TaskGraph graph,
        Map<UUID, Timing> timings
    ) {
        List<UUID> path = new ArrayList<>();

        UUID current = graph.getTaskIds()
            .stream()
            .filter(id ->
                graph.getPredecessors(id).isEmpty()
                    && timings.get(id).isCritical()
            )
            .min(Comparator.comparingInt(
                id -> timings.get(id).earliestStart()
            ))
            .orElse(null);

        while (current != null) {
            path.add(current);

            UUID next = null;

            for (UUID successor : graph.getSuccessors(current)) {
                Timing timing = timings.get(successor);

                if (timing.isCritical()
                    && timing.earliestStart()
                        == timings.get(current).earliestFinish()) {
                    next = successor;
                    break;
                }
            }

            current = next;
        }

        return path;
    }
}
