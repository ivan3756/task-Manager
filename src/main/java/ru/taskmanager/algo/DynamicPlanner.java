
package ru.taskmanager.algo;

import ru.taskmanager.model.Task;

import java.util.*;

public class DynamicPlanner {

    public record Plan(
        List<UUID> selectedTasks,
        int usedMinutes,
        int totalValue
    ) {
    }

    public Plan optimize(
        List<Task> tasks,
        int availableMinutes
    ) {
        if (availableMinutes < 0) {
            throw new IllegalArgumentException(
                "Доступное время не может быть отрицательным"
            );
        }

        int n = tasks.size();
        int[][] dp = new int[n + 1][availableMinutes + 1];
        boolean[][] selected =
            new boolean[n + 1][availableMinutes + 1];

        for (int i = 1; i <= n; i++) {
            Task task = tasks.get(i - 1);

            int weight = Math.max(
                0, task.getEstimatedMinutes()
            );

            int value = Math.max(
                1,
                task.getPriority().getWeight() * 100
                    + task.getProgress()
            );

            for (int capacity = 0;
                 capacity <= availableMinutes;
                 capacity++) {

                dp[i][capacity] = dp[i - 1][capacity];

                if (weight <= capacity) {
                    int candidate =
                        dp[i - 1][capacity - weight] + value;

                    if (candidate > dp[i][capacity]) {
                        dp[i][capacity] = candidate;
                        selected[i][capacity] = true;
                    }
                }
            }
        }

        List<UUID> result = new ArrayList<>();
        int capacity = availableMinutes;

        for (int i = n; i > 0; i--) {
            if (selected[i][capacity]) {
                Task task = tasks.get(i - 1);
                result.add(task.getId());

                capacity -= Math.max(
                    0, task.getEstimatedMinutes()
                );
            }
        }

        Collections.reverse(result);

        int used = result.stream()
            .map(id -> tasks.stream()
                .filter(task -> task.getId().equals(id))
                .findFirst()
                .orElseThrow()
                .getEstimatedMinutes()
            )
            .mapToInt(Integer::intValue)
            .sum();

        return new Plan(
            result,
            used,
            dp[n][availableMinutes]
        );
    }
}
