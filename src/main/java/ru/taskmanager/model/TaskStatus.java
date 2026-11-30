
package ru.taskmanager.model;

public enum TaskStatus {
    TODO("К выполнению"),
    IN_PROGRESS("В работе"),
    REVIEW("На проверке"),
    DONE("Готово"),
    CANCELLED("Отменено");

    private final String displayName;

    TaskStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public boolean isFinished() {
        return this == DONE || this == CANCELLED;
    }

    public boolean canTransitionTo(TaskStatus next) {
        if (next == null) {
            return false;
        }

        if (this == next) {
            return true;
        }

        if (this == CANCELLED) {
            return false;
        }

        return switch (this) {
            case TODO ->
                next == IN_PROGRESS || next == CANCELLED;
            case IN_PROGRESS ->
                next == REVIEW || next == DONE || next == TODO
                    || next == CANCELLED;
            case REVIEW ->
                next == DONE || next == IN_PROGRESS
                    || next == CANCELLED;
            case DONE ->
                next == TODO;
            case CANCELLED ->
                false;
        };
    }

    @Override
    public String toString() {
        return displayName;
    }
}
