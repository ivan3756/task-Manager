package ru.taskmanager.scheduler;

import ru.taskmanager.model.Task;

import java.util.Comparator;

public interface SchedulingStrategy {

    Comparator<Task> comparator();

    String getName();
}