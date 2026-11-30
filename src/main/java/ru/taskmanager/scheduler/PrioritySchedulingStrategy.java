package ru.taskmanager.scheduler;

import ru.taskmanager.model.Task;

import java.util.Comparator;

public class PrioritySchedulingStrategy implements SchedulingStrategy {

    @Override
    public Comparator<Task> comparator() {
        return Comparator
                .comparingInt((Task task) -> task.getPriority().getWeight())
                .reversed()
                .thenComparing(
                        Task::getDeadline,
                        Comparator.nullsLast(Comparator.naturalOrder())
                )
                .thenComparing(Task::getCreatedAt);
    }

    @Override
    public String getName() {
        return "По приоритету";
    }
}