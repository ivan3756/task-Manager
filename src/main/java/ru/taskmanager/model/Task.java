
package ru.taskmanager.model;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public class Task {

    private UUID id;
    private String title;
    private String description;
    private Priority priority;
    private TaskStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDate deadline;
    private LocalDate scheduledDate;
    private int estimatedMinutes;
    private int progress;
    private UUID projectId;
    private String category;
    private List<String> tags;
    private List<UUID> dependencyIds;
    private List<TimeEntry> timeEntries;
    private boolean recurring;
    private boolean archived;

    public Task() {
        id = UUID.randomUUID();
        createdAt = LocalDateTime.now();
        updatedAt = createdAt;
        priority = Priority.MEDIUM;
        status = TaskStatus.TODO;
        tags = new ArrayList<>();
        dependencyIds = new ArrayList<>();
        timeEntries = new ArrayList<>();
        progress = 0;
    }

    public Task(String title, Priority priority) {
        this();
        this.title = title;
        this.priority = Objects.requireNonNull(priority);
        validate();
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
        touch();
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
        touch();
    }

    public Priority getPriority() {
        return priority;
    }

    public void setPriority(Priority priority) {
        this.priority = Objects.requireNonNull(priority);
        touch();
    }

    public TaskStatus getStatus() {
        return status;
    }

    public void setStatus(TaskStatus status) {
        this.status = Objects.requireNonNull(status);
        if (status == TaskStatus.DONE) {
            progress = 100;
        }
        touch();
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public LocalDate getDeadline() {
        return deadline;
    }

    public void setDeadline(LocalDate deadline) {
        this.deadline = deadline;
        touch();
    }

    public LocalDate getScheduledDate() {
        return scheduledDate;
    }

    public void setScheduledDate(LocalDate scheduledDate) {
        this.scheduledDate = scheduledDate;
        touch();
    }

    public int getEstimatedMinutes() {
        return estimatedMinutes;
    }

    public void setEstimatedMinutes(int estimatedMinutes) {
        if (estimatedMinutes < 0) {
            throw new IllegalArgumentException(
                "Продолжительность не может быть отрицательной"
            );
        }
        this.estimatedMinutes = estimatedMinutes;
        touch();
    }

    public int getProgress() {
        return progress;
    }

    public void setProgress(int progress) {
        if (progress < 0 || progress > 100) {
            throw new IllegalArgumentException(
                "Прогресс должен быть от 0 до 100"
            );
        }
        this.progress = progress;
        if (progress == 100) {
            status = TaskStatus.DONE;
        }
        touch();
    }

    public UUID getProjectId() {
        return projectId;
    }

    public void setProjectId(UUID projectId) {
        this.projectId = projectId;
        touch();
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
        touch();
    }

    public List<String> getTags() {
        return tags;
    }

    public void setTags(List<String> tags) {
        this.tags = tags == null
            ? new ArrayList<>()
            : new ArrayList<>(tags);
        touch();
    }

    public List<UUID> getDependencyIds() {
        return dependencyIds;
    }

    public void setDependencyIds(List<UUID> dependencyIds) {
        this.dependencyIds = dependencyIds == null
            ? new ArrayList<>()
            : new ArrayList<>(dependencyIds);
        touch();
    }

    public List<TimeEntry> getTimeEntries() {
        return timeEntries;
    }

    public void setTimeEntries(List<TimeEntry> timeEntries) {
        this.timeEntries = timeEntries == null
            ? new ArrayList<>()
            : new ArrayList<>(timeEntries);
        touch();
    }

    public boolean isRecurring() {
        return recurring;
    }

    public void setRecurring(boolean recurring) {
        this.recurring = recurring;
        touch();
    }

    public boolean isArchived() {
        return archived;
    }

    public void setArchived(boolean archived) {
        this.archived = archived;
        touch();
    }

    public void addTag(String tag) {
        if (tag != null && !tag.isBlank()
            && !tags.contains(tag.trim())) {
            tags.add(tag.trim());
            touch();
        }
    }

    public void removeTag(String tag) {
        if (tags.remove(tag)) {
            touch();
        }
    }

    public void addDependency(UUID taskId) {
        Objects.requireNonNull(taskId);

        if (id.equals(taskId)) {
            throw new IllegalArgumentException(
                "Задача не может зависеть от самой себя"
            );
        }

        if (!dependencyIds.contains(taskId)) {
            dependencyIds.add(taskId);
            touch();
        }
    }

    public void removeDependency(UUID taskId) {
        if (dependencyIds.remove(taskId)) {
            touch();
        }
    }

    public void addTimeEntry(TimeEntry entry) {
        Objects.requireNonNull(entry);
        if (!id.equals(entry.getTaskId())) {
            throw new IllegalArgumentException(
                "Запись времени относится к другой задаче"
            );
        }
        timeEntries.add(entry);
        touch();
    }

    public Duration getTrackedDuration() {
        return timeEntries.stream()
            .map(TimeEntry::getDuration)
            .reduce(Duration.ZERO, Duration::plus);
    }

    public long getTrackedMinutes() {
        return getTrackedDuration().toMinutes();
    }

    public boolean isOverdue() {
        return deadline != null
            && deadline.isBefore(LocalDate.now())
            && !status.isFinished();
    }

    public boolean isCompleted() {
        return status == TaskStatus.DONE;
    }

    public boolean isReady() {
        return status == TaskStatus.TODO
            && dependencyIds.isEmpty();
    }

    public void updateStatus(TaskStatus newStatus) {
        if (!status.canTransitionTo(newStatus)) {
            throw new IllegalStateException(
                "Недопустимый переход: " + status
                    + " -> " + newStatus
            );
        }
        setStatus(newStatus);
    }

    public void validate() {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(priority, "priority");
        Objects.requireNonNull(status, "status");

        if (title == null || title.isBlank()) {
            throw new IllegalStateException(
                "Название задачи обязательно"
            );
        }

        if (estimatedMinutes < 0) {
            throw new IllegalStateException(
                "Некорректная продолжительность"
            );
        }

        if (progress < 0 || progress > 100) {
            throw new IllegalStateException(
                "Некорректный прогресс"
            );
        }

        if (status == TaskStatus.DONE && progress != 100) {
            throw new IllegalStateException(
                "Завершённая задача должна иметь прогресс 100%"
            );
        }
    }

    private void touch() {
        updatedAt = LocalDateTime.now();
    }

    @Override
    public String toString() {
        return "Task{" +
            "id=" + id +
            ", title='" + title + '\'' +
            ", priority=" + priority +
            ", status=" + status +
            ", deadline=" + deadline +
            '}';
    }
}
