package ru.taskmanager.validation;

import ru.taskmanager.model.Task;
import ru.taskmanager.model.TaskDependency;

import java.util.Collection;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

public class DependencyValidator {

    public ValidationResult validate(
            Collection<Task> tasks,
            Collection<TaskDependency> dependencies
    ) {
        Objects.requireNonNull(tasks, "tasks");
        Objects.requireNonNull(dependencies, "dependencies");

        ValidationResult result = new ValidationResult();

        Map<UUID, Task> taskMap = tasks.stream()
                .filter(Objects::nonNull)
                .filter(task -> task.getId() != null)
                .collect(Collectors.toMap(
                        Task::getId,
                        Function.identity(),
                        (first, second) -> first
                ));

        Set<String> uniqueEdges = new HashSet<>();

        for (TaskDependency dependency : dependencies) {
            if (dependency == null) {
                result.addError(
                        "dependencies",
                        "Список содержит пустую зависимость"
                );
                continue;
            }

            UUID predecessor = dependency.getPredecessorId();
            UUID successor = dependency.getSuccessorId();

            if (predecessor == null || successor == null) {
                result.addError(
                        "dependencies",
                        "У зависимости отсутствует ID одной из задач"
                );
                continue;
            }

            if (predecessor.equals(successor)) {
                result.addError(
                        "dependencies",
                        "Задача не может зависеть сама от себя"
                );
                continue;
            }

            if (!taskMap.containsKey(predecessor)) {
                result.addError(
                        "dependencies",
                        "Не найдена задача-предшественник: " + predecessor
                );
            }

            if (!taskMap.containsKey(successor)) {
                result.addError(
                        "dependencies",
                        "Не найдена зависимая задача: " + successor
                );
            }

            String edgeKey = predecessor + "->" + successor;

            if (!uniqueEdges.add(edgeKey)) {
                result.addWarning(
                        "dependencies",
                        "Обнаружена повторяющаяся зависимость: " + edgeKey
                );
            }
        }

        return result;
    }
}