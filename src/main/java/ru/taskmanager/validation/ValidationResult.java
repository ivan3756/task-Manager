package ru.taskmanager.validation;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class ValidationResult {

    private final List<ValidationError> errors = new ArrayList<>();

    public void addError(String field, String message) {
        errors.add(new ValidationError(
                field,
                message,
                ValidationError.Severity.ERROR
        ));
    }

    public void addWarning(String field, String message) {
        errors.add(new ValidationError(
                field,
                message,
                ValidationError.Severity.WARNING
        ));
    }

    public void add(ValidationError error) {
        errors.add(Objects.requireNonNull(error, "error"));
    }

    public void addAll(ValidationResult other) {
        Objects.requireNonNull(other, "other");
        errors.addAll(other.errors);
    }

    public List<ValidationError> getErrors() {
        return errors.stream()
                .filter(ValidationError::isError)
                .toList();
    }

    public List<ValidationError> getWarnings() {
        return errors.stream()
                .filter(ValidationError::isWarning)
                .toList();
    }

    public List<ValidationError> getAll() {
        return List.copyOf(errors);
    }

    public boolean isValid() {
        return errors.stream().noneMatch(ValidationError::isError);
    }

    public boolean hasWarnings() {
        return errors.stream().anyMatch(ValidationError::isWarning);
    }

    public boolean hasErrors() {
        return errors.stream().anyMatch(ValidationError::isError);
    }

    public int getErrorCount() {
        return (int) errors.stream()
                .filter(ValidationError::isError)
                .count();
    }

    public int getWarningCount() {
        return (int) errors.stream()
                .filter(ValidationError::isWarning)
                .count();
    }

    public int getTotalCount() {
        return errors.size();
    }

    public void clear() {
        errors.clear();
    }
}