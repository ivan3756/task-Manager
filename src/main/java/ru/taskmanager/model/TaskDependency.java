
package ru.taskmanager.model;

import java.util.Objects;
import java.util.UUID;

public class TaskDependency {

    private UUID predecessorId;
    private UUID successorId;

    public TaskDependency() {
    }

    public TaskDependency(UUID predecessorId, UUID successorId) {
        this.predecessorId = Objects.requireNonNull(
            predecessorId, "predecessorId"
        );
        this.successorId = Objects.requireNonNull(
            successorId, "successorId"
        );

        if (predecessorId.equals(successorId)) {
            throw new IllegalArgumentException(
                "Задача не может зависеть от самой себя"
            );
        }
    }

    public UUID getPredecessorId() {
        return predecessorId;
    }

    public void setPredecessorId(UUID predecessorId) {
        this.predecessorId = predecessorId;
    }

    public UUID getSuccessorId() {
        return successorId;
    }

    public void setSuccessorId(UUID successorId) {
        this.successorId = successorId;
    }

    public boolean connects(UUID first, UUID second) {
        return predecessorId.equals(first)
            && successorId.equals(second);
    }

    public void validate() {
        Objects.requireNonNull(predecessorId);
        Objects.requireNonNull(successorId);

        if (predecessorId.equals(successorId)) {
            throw new IllegalStateException(
                "Обнаружена самозависимость задачи"
            );
        }
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (!(object instanceof TaskDependency other)) {
            return false;
        }

        return Objects.equals(predecessorId, other.predecessorId)
            && Objects.equals(successorId, other.successorId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(predecessorId, successorId);
    }
}
