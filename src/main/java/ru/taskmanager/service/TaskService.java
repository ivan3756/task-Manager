package ru.taskmanager.service;

import ru.taskmanager.model.Task;
import ru.taskmanager.repository.TaskRepository;
import ru.taskmanager.validation.TaskValidator;
import ru.taskmanager.validation.ValidationResult;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

/** Application service: validates tasks before persistence. */
public class TaskService {
    private final TaskRepository repository;
    private final TaskValidator validator;

    public TaskService(TaskRepository repository, TaskValidator validator) {
        this.repository = Objects.requireNonNull(repository);
        this.validator = Objects.requireNonNull(validator);
    }

    public Task create(Task task) {
        ValidationResult result = validator.validate(task);
        if (!result.isValid()) throw new IllegalArgumentException(
                result.getErrors().stream().map(e -> e.message()).reduce((a,b) -> a + "; " + b).orElse("Invalid task"));
        return repository.save(task);
    }

    public Task update(Task task) { return create(task); }
    public List<Task> findAll() { return repository.findAll(); }
    public boolean delete(UUID id) { return repository.deleteById(id); }
}
