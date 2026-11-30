
package ru.taskmanager.repository;

import ru.taskmanager.model.Task;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TaskRepository {

    Task save(Task task);

    Optional<Task> findById(UUID id);

    List<Task> findAll();

    List<Task> findByProjectId(UUID projectId);

    List<Task> findByStatus(String status);

    boolean deleteById(UUID id);

    boolean existsById(UUID id);

    long count();

    void deleteAll();
}
