package ru.taskmanager.validation;

import java.util.Objects;

public record ValidationError(
        String field,
        String message,
        Severity severity
) {

    public enum Severity {
        WARNING,
        ERROR
    }

    public ValidationError {
        Objects.requireNonNull(field, "field");
        Objects.requireNonNull(message, "message");
        Objects.requireNonNull(severity, "severity");

        if (field.isBlank()) {
            throw new IllegalArgumentException(
                    "Название поля не может быть пустым"
            );
        }

        if (message.isBlank()) {
            throw new IllegalArgumentException(
                    "Сообщение не может быть пустым"
            );
        }
    }

    public boolean isError() {
        return severity == Severity.ERROR;
    }

    public boolean isWarning() {
        return severity == Severity.WARNING;
    }
}