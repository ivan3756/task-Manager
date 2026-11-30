package ru.taskmanager.scheduler;

import ru.taskmanager.model.Task;

import java.util.Comparator;

public class ShortestTaskSchedulingStrategy implements SchedulingStrategy {

    @Override
    public Comparator<Task> comparator() {
        return Comparator
                .comparingInt(Task::getEstimatedMinutes)
                .thenComparing(
                        (Task task) -> task.getPriority().getWeight(),
                        Comparator.reverseOrder()
                )
                .thenComparing(
                        Task::getDeadline,
                        Comparator.nullsLast(Comparator.naturalOrder())
                );
    }

    @Override
    public String getName() {
        return "Сначала короткие";
    }
}