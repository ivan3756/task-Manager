package ru.taskmanager.validation;

import ru.taskmanager.model.Project;

import java.time.LocalDate;
import java.util.Objects;

public class ProjectValidator {

    private static final int MAX_NAME_LENGTH = 150;
    private static final int MAX_DESCRIPTION_LENGTH = 10_000;

    public ValidationResult validate(Project project) {
        Objects.requireNonNull(project, "project");

        ValidationResult result = new ValidationResult();

        validateId(project, result);
        validateName(project, result);
        validateDescription(project, result);
        validateDates(project, result);

        return result;
    }

    private void validateId(
            Project project,
            ValidationResult result
    ) {
        if (project.getId() == null) {
            result.addError("id", "Не указан идентификатор проекта");
        }
    }

    private void validateName(
            Project project,
            ValidationResult result
    ) {
        String name = project.getName();

        if (name == null || name.isBlank()) {
            result.addError("name", "Название проекта обязательно");
            return;
        }

        if (name.length() > MAX_NAME_LENGTH) {
            result.addError(
                    "name",
                    "Название проекта слишком длинное"
            );
        }

        if (!name.equals(name.strip())) {
            result.addWarning(
                    "name",
                    "Название содержит лишние пробелы по краям"
            );
        }
    }

    private void validateDescription(
            Project project,
            ValidationResult result
    ) {
        String description = project.getDescription();

        if (description != null
                && description.length() > MAX_DESCRIPTION_LENGTH) {
            result.addError(
                    "description",
                    "Описание проекта слишком длинное"
            );
        }
    }

    private void validateDates(
            Project project,
            ValidationResult result
    ) {
        LocalDate startDate = project.getStartDate();
        LocalDate deadline = project.getDeadline();

        if (startDate != null
                && deadline != null
                && deadline.isBefore(startDate)) {
            result.addError(
                    "deadline",
                    "Срок проекта не может быть раньше даты начала"
            );
        }
    }

    public boolean isValid(Project project) {
        return validate(project).isValid();
    }
}