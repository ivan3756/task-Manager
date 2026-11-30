
package ru.taskmanager.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public class Project {

    private UUID id;
    private String name;
    private String description;
    private LocalDate startDate;
    private LocalDate deadline;
    private String color;
    private boolean archived;
    private List<UUID> taskIds;

    public Project() {
        id = UUID.randomUUID();
        taskIds = new ArrayList<>();
        color = "#4F8CFF";
    }

    public Project(
        String name,
        String description,
        LocalDate startDate,
        LocalDate deadline
    ) {
        this();
        this.name = name;
        this.description = description;
        this.startDate = startDate;
        this.deadline = deadline;
        validate();
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getDeadline() {
        return deadline;
    }

    public void setDeadline(LocalDate deadline) {
        this.deadline = deadline;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public boolean isArchived() {
        return archived;
    }

    public void setArchived(boolean archived) {
        this.archived = archived;
    }

    public List<UUID> getTaskIds() {
        return taskIds;
    }

    public void setTaskIds(List<UUID> taskIds) {
        this.taskIds = taskIds == null
            ? new ArrayList<>()
            : new ArrayList<>(taskIds);
    }

    public void addTask(UUID taskId) {
        Objects.requireNonNull(taskId);

        if (!taskIds.contains(taskId)) {
            taskIds.add(taskId);
        }
    }

    public void removeTask(UUID taskId) {
        taskIds.remove(taskId);
    }

    public int getTaskCount() {
        return taskIds.size();
    }

    public void validate() {
        if (name == null || name.isBlank()) {
            throw new IllegalStateException(
                "Название проекта обязательно"
            );
        }

        if (startDate != null && deadline != null
            && deadline.isBefore(startDate)) {
            throw new IllegalStateException(
                "Дедлайн проекта раньше даты начала"
            );
        }
    }
}
