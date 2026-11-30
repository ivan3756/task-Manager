
package ru.taskmanager.model;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

public class TimeEntry {

    private UUID id;
    private UUID taskId;
    private LocalDateTime startedAt;
    private LocalDateTime finishedAt;
    private String description;

    public TimeEntry() {
        this.id = UUID.randomUUID();
    }

    public TimeEntry(
        UUID taskId,
        LocalDateTime startedAt,
        LocalDateTime finishedAt,
        String description
    ) {
        this();
        this.taskId = Objects.requireNonNull(taskId);
        this.startedAt = Objects.requireNonNull(startedAt);
        this.finishedAt = Objects.requireNonNull(finishedAt);
        this.description = description;
        validate();
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getTaskId() {
        return taskId;
    }

    public void setTaskId(UUID taskId) {
        this.taskId = taskId;
    }

    public LocalDateTime getStartedAt() {
        return startedAt;
    }

    public void setStartedAt(LocalDateTime startedAt) {
        this.startedAt = startedAt;
    }

    public LocalDateTime getFinishedAt() {
        return finishedAt;
    }

    public void setFinishedAt(LocalDateTime finishedAt) {
        this.finishedAt = finishedAt;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Duration getDuration() {
        validate();
        return Duration.between(startedAt, finishedAt);
    }

    public long getDurationMinutes() {
        return getDuration().toMinutes();
    }

    public void validate() {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(taskId, "taskId");
        Objects.requireNonNull(startedAt, "startedAt");
        Objects.requireNonNull(finishedAt, "finishedAt");

        if (finishedAt.isBefore(startedAt)) {
            throw new IllegalStateException(
                "Окончание записи раньше её начала"
            );
        }
    }
}
