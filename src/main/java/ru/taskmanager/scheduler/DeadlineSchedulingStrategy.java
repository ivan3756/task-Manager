package ru.taskmanager.scheduler;

import ru.taskmanager.model.Task;

import java.util.Comparator;

public class DeadlineSchedulingStrategy implements SchedulingStrategy {

    @Override
    public Comparator<Task> comparator() {
        return Comparator
                .comparing(
                        Task::getDeadline,
                        Comparator.nullsLast(Comparator.naturalOrder())
                )
                .thenComparing(
                        (Task task) -> task.getPriority().getWeight(),
                        Comparator.reverseOrder()
                )
                .thenComparing(Task::getCreatedAt);
    }

    @Override
    public String getName() {
        return "По срокам";
    }
}