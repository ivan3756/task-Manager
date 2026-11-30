
package ru.taskmanager.algo;

import ru.taskmanager.model.Task;

import java.util.*;

public class TaskGraph {

    private final Map<UUID, Task> tasks = new LinkedHashMap<>();
    private final Map<UUID, Set<UUID>> outgoing = new LinkedHashMap<>();
    private final Map<UUID, Set<UUID>> incoming = new LinkedHashMap<>();

    public void addTask(Task task) {
        Objects.requireNonNull(task);
        tasks.put(task.getId(), task);
        outgoing.computeIfAbsent(
            task.getId(), key -> new LinkedHashSet<>()
        );
        incoming.computeIfAbsent(
            task.getId(), key -> new LinkedHashSet<>()
        );
    }

    public void addDependency(UUID predecessor, UUID successor) {
        if (!tasks.containsKey(predecessor)
            || !tasks.containsKey(successor)) {
            throw new IllegalArgumentException(
                "Обе задачи должны присутствовать в графе"
            );
        }

        if (predecessor.equals(successor)) {
            throw new IllegalArgumentException(
                "Самозависимость запрещена"
            );
        }

        outgoing.get(predecessor).add(successor);
        incoming.get(successor).add(predecessor);
    }

    public void removeDependency(UUID predecessor, UUID successor) {
        Set<UUID> successors = outgoing.get(predecessor);
        if (successors != null) successors.remove(successor);

        Set<UUID> predecessors = incoming.get(successor);
        if (predecessors != null) predecessors.remove(predecessor);
    }

    public Task getTask(UUID id) {
        return tasks.get(id);
    }

    public Set<UUID> getSuccessors(UUID id) {
        return Collections.unmodifiableSet(
            outgoing.getOrDefault(id, Collections.emptySet())
        );
    }

    public Set<UUID> getPredecessors(UUID id) {
        return Collections.unmodifiableSet(
            incoming.getOrDefault(id, Collections.emptySet())
        );
    }

    public Set<UUID> getTaskIds() {
        return Collections.unmodifiableSet(tasks.keySet());
    }

    public Collection<Task> getTasks() {
        return Collections.unmodifiableCollection(tasks.values());
    }

    public int size() {
        return tasks.size();
    }

    public boolean contains(UUID id) {
        return tasks.containsKey(id);
    }

    public Map<UUID, Set<UUID>> getAdjacencyList() {
        Map<UUID, Set<UUID>> copy = new LinkedHashMap<>();

        outgoing.forEach((key, value) ->
            copy.put(key, new LinkedHashSet<>(value))
        );

        return Collections.unmodifiableMap(copy);
    }
}
