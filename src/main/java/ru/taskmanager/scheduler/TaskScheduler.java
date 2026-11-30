package ru.taskmanager.scheduler;

import ru.taskmanager.model.Task;
import ru.taskmanager.model.TaskStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

public class TaskScheduler {

    private static final int MAX_PLANNING_DAYS = 3660;

    private final SchedulingStrategy strategy;
    private final int workdayMinutes;
    private final LocalTime workdayStart;

    public TaskScheduler(
            SchedulingStrategy strategy,
            int workdayMinutes,
            LocalTime workdayStart
    ) {
        this.strategy = Objects.requireNonNull(
                strategy,
                "strategy"
        );

        this.workdayStart = Objects.requireNonNull(
                workdayStart,
                "workdayStart"
        );

        if (workdayMinutes <= 0) {
            throw new IllegalArgumentException(
                    "Продолжительность рабочего дня должна быть положительной"
            );
        }

        this.workdayMinutes = workdayMinutes;
    }

    public TaskScheduler(SchedulingStrategy strategy) {
        this(strategy, 480, LocalTime.of(9, 0));
    }

    public ScheduleResult createSchedule(
            List<Task> sourceTasks,
            LocalDate startDate
    ) {
        Objects.requireNonNull(sourceTasks, "sourceTasks");
        Objects.requireNonNull(startDate, "startDate");

        List<Task> tasks = sourceTasks.stream()
                .filter(Objects::nonNull)
                .filter(task -> !task.isArchived())
                .filter(task -> !task.getStatus().isFinished())
                .toList();

        Map<UUID, Task> taskMap = tasks.stream()
                .collect(Collectors.toMap(
                        Task::getId,
                        task -> task,
                        (first, second) -> first,
                        LinkedHashMap::new
                ));

        Set<UUID> completedIds = sourceTasks.stream()
                .filter(Objects::nonNull)
                .filter(task -> task.getStatus().isFinished())
                .map(Task::getId)
                .collect(Collectors.toCollection(HashSet::new));

        Set<UUID> scheduledIds = new HashSet<>();
        Set<UUID> pendingIds = new HashSet<>(taskMap.keySet());

        List<ScheduleSlot> slots = new ArrayList<>();
        Map<UUID, String> unscheduled = new LinkedHashMap<>();

        for (Task task : tasks) {
            int duration = Math.max(1, task.getEstimatedMinutes());

            if (duration > workdayMinutes) {
                unscheduled.put(
                        task.getId(),
                        "Длительность задачи превышает доступное время рабочего дня"
                );
                pendingIds.remove(task.getId());
            }
        }

        LocalDate currentDate = nextWorkingDay(startDate);
        int totalMinutes = 0;
        int elapsedDays = 0;

        while (!pendingIds.isEmpty()
                && elapsedDays < MAX_PLANNING_DAYS) {

            int remainingMinutes = workdayMinutes;
            int usedMinutes = 0;
            LocalTime currentTime = workdayStart;
            boolean scheduledToday = false;

            while (remainingMinutes > 0 && !pendingIds.isEmpty()) {
                List<Task> readyTasks = pendingIds.stream()
                        .map(taskMap::get)
                        .filter(Objects::nonNull)
                        .filter(task -> dependenciesCompleted(
                                task,
                                completedIds,
                                scheduledIds
                        ))
                        .sorted(strategy.comparator())
                        .toList();

                // Capture the current capacity in an effectively-final variable
                // because it is referenced by the stream lambda below.
                final int availableMinutes = remainingMinutes;
                Task selected = readyTasks.stream()
                        .filter(task -> task.getEstimatedMinutes()
                                <= availableMinutes)
                        .findFirst()
                        .orElse(null);

                if (selected == null) {
                    break;
                }

                int duration = Math.max(
                        1,
                        selected.getEstimatedMinutes()
                );

                LocalDateTime start = LocalDateTime.of(
                        currentDate,
                        currentTime
                );

                LocalDateTime end = start.plusMinutes(duration);

                slots.add(new ScheduleSlot(
                        selected.getId(),
                        selected.getTitle(),
                        start,
                        end,
                        duration
                ));

                pendingIds.remove(selected.getId());
                scheduledIds.add(selected.getId());

                currentTime = currentTime.plusMinutes(duration);
                remainingMinutes -= duration;
                usedMinutes += duration;
                totalMinutes += duration;
                scheduledToday = true;
            }

            if (!scheduledToday && !pendingIds.isEmpty()) {
                boolean hasReadyTask = pendingIds.stream()
                        .map(taskMap::get)
                        .filter(Objects::nonNull)
                        .anyMatch(task -> dependenciesCompleted(
                                task,
                                completedIds,
                                scheduledIds
                        ));

                if (!hasReadyTask) {
                    break;
                }
            }

            currentDate = nextWorkingDay(currentDate.plusDays(1));
            elapsedDays++;
        }

        for (UUID taskId : pendingIds) {
            Task task = taskMap.get(taskId);

            if (task == null) {
                continue;
            }

            unscheduled.put(
                    taskId,
                    "Не удалось запланировать задачу: проверьте зависимости или горизонт планирования"
            );
        }

        LocalDate endDate = slots.isEmpty()
                ? startDate
                : slots.get(slots.size() - 1).getDate();

        return new ScheduleResult(
                slots,
                unscheduled,
                endDate,
                totalMinutes
        );
    }

    private boolean dependenciesCompleted(
            Task task,
            Set<UUID> completedIds,
            Set<UUID> scheduledIds
    ) {
        if (task.getDependencyIds() == null
                || task.getDependencyIds().isEmpty()) {
            return true;
        }

        return task.getDependencyIds().stream()
                .allMatch(dependencyId ->
                        completedIds.contains(dependencyId)
                                || scheduledIds.contains(dependencyId)
                );
    }

    private LocalDate nextWorkingDay(LocalDate date) {
        LocalDate result = date;

        while (result.getDayOfWeek().getValue() >= 6) {
            result = result.plusDays(1);
        }

        return result;
    }

    public int getWorkdayMinutes() {
        return workdayMinutes;
    }

    public LocalTime getWorkdayStart() {
        return workdayStart;
    }

    public SchedulingStrategy getStrategy() {
        return strategy;
    }
}