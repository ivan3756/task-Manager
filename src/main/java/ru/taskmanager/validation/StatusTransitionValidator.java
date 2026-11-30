package ru.taskmanager.validation;

import ru.taskmanager.model.TaskStatus;

import java.util.Objects;

public class StatusTransitionValidator {

    public ValidationResult validate(
            TaskStatus current,
            TaskStatus target
    ) {
        Objects.requireNonNull(current, "current");
        Objects.requireNonNull(target, "target");

        ValidationResult result = new ValidationResult();

        if (current == target) {
            result.addWarning(
                    "status",
                    "Задача уже находится в выбранном статусе"
            );
            return result;
        }

        if (!current.canTransitionTo(target)) {
            result.addError(
                    "status",
                    "Переход из статуса «"
                            + current.getDisplayName()
                            + "» в статус «"
                            + target.getDisplayName()
                            + "» запрещён"
            );
        }

        return result;
    }

    public boolean canTransition(
            TaskStatus current,
            TaskStatus target
    ) {
        return validate(current, target).isValid();
    }

    public void validateOrThrow(
            TaskStatus current,
            TaskStatus target
    ) {
        ValidationResult result = validate(current, target);

        if (!result.isValid()) {
            String message = result.getErrors().stream()
                    .map(ValidationError::message)
                    .reduce((first, second) -> first + "; " + second)
                    .orElse("Недопустимый переход статуса");

            throw new IllegalStateException(message);
        }
    }
}