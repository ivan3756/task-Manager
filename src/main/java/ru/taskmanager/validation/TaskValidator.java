package ru.taskmanager.validation;

import ru.taskmanager.model.Task;

import java.time.LocalDate;
import java.util.Objects;

public class TaskValidator {

    private static final int MAX_TITLE_LENGTH = 200;
    private static final int MAX_DESCRIPTION_LENGTH = 10_000;
    private static final int MAX_ESTIMATED_MINUTES = 525_600;

    public ValidationResult validate(Task task) {
        Objects.requireNonNull(task, "task");

        ValidationResult result = new ValidationResult();

        validateId(task, result);
        validateTitle(task, result);
        validateDescription(task, result);
        validateEstimate(task, result);
        validateProgress(task, result);
        validateDates(task, result);
        validateStatus(task, result);
        validateDependencies(task, result);

        return result;
    }

    private void validateId(Task task, ValidationResult result) {
        if (task.getId() == null) {
            result.addError("id", "Не указан идентификатор задачи");
        }
    }

    private void validateTitle(Task task, ValidationResult result) {
        String title = task.getTitle();

        if (title == null || title.isBlank()) {
            result.addError("title", "Название задачи обязательно");
            return;
        }

        if (title.length() > MAX_TITLE_LENGTH) {
            result.addError(
                    "title",
                    "Название не должно превышать "
                            + MAX_TITLE_LENGTH + " символов"
            );
        }

        if (!title.equals(title.strip())) {
            result.addWarning(
                    "title",
                    "В названии есть пробелы в начале или конце"
            );
        }
    }

    private void validateDescription(
            Task task,
            ValidationResult result
    ) {
        String description = task.getDescription();

        if (description != null
                && description.length() > MAX_DESCRIPTION_LENGTH) {
            result.addError(
                    "description",
                    "Описание слишком длинное"
            );
        }
    }

    private void validateEstimate(
            Task task,
            ValidationResult result
    ) {
        int minutes = task.getEstimatedMinutes();

        if (minutes < 0) {
            result.addError(
                    "estimatedMinutes",
                    "Оценка времени не может быть отрицательной"
            );
        }

        if (minutes > MAX_ESTIMATED_MINUTES) {
            result.addError(
                    "estimatedMinutes",
                    "Оценка времени превышает допустимое значение"
            );
        }

        if (minutes == 0) {
            result.addWarning(
                    "estimatedMinutes",
                    "Для задачи не указана оценка времени"
            );
        }
    }

    private void validateProgress(
            Task task,
            ValidationResult result
    ) {
        int progress = task.getProgress();

        if (progress < 0 || progress > 100) {
            result.addError(
                    "progress",
                    "Прогресс должен находиться в диапазоне от 0 до 100"
            );
        }
    }

    private void validateDates(
            Task task,
            ValidationResult result
    ) {
        LocalDate deadline = task.getDeadline();
        LocalDate scheduledDate = task.getScheduledDate();

        if (deadline != null
                && scheduledDate != null
                && scheduledDate.isAfter(deadline)) {
            result.addWarning(
                    "scheduledDate",
                    "Запланированная дата позже срока выполнения"
            );
        }
    }

    private void validateStatus(
            Task task,
            ValidationResult result
    ) {
        if (task.getStatus() == null) {
            result.addError("status", "Не указан статус задачи");
            return;
        }

        if (task.getStatus().isFinished()
                && task.getProgress() < 100
                && task.getStatus().name().equals("DONE")) {
            result.addWarning(
                    "progress",
                    "Завершённая задача должна иметь прогресс 100%"
            );
        }
    }

    private void validateDependencies(
            Task task,
            ValidationResult result
    ) {
        if (task.getDependencyIds() == null) {
            result.addError(
                    "dependencies",
                    "Список зависимостей не должен быть null"
            );
            return;
        }

        if (task.getId() != null
                && task.getDependencyIds().contains(task.getId())) {
            result.addError(
                    "dependencies",
                    "Задача не может зависеть сама от себя"
            );
        }
    }

    public boolean isValid(Task task) {
        return validate(task).isValid();
    }
}