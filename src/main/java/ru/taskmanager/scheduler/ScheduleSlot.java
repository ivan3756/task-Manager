package ru.taskmanager.scheduler;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

public record ScheduleSlot(
        UUID taskId,
        String taskTitle,
        LocalDateTime start,
        LocalDateTime end,
        int durationMinutes
) {

    public ScheduleSlot {
        Objects.requireNonNull(taskId, "taskId");
        Objects.requireNonNull(taskTitle, "taskTitle");
        Objects.requireNonNull(start, "start");
        Objects.requireNonNull(end, "end");

        if (durationMinutes < 0) {
            throw new IllegalArgumentException(
                    "Длительность не может быть отрицательной"
            );
        }

        if (end.isBefore(start)) {
            throw new IllegalArgumentException(
                    "Время окончания раньше времени начала"
            );
        }

        long actualMinutes = Duration.between(start, end).toMinutes();

        if (actualMinutes != durationMinutes) {
            throw new IllegalArgumentException(
                    "Длительность не соответствует временному интервалу"
            );
        }
    }

    public LocalDate getDate() {
        return start.toLocalDate();
    }

    public boolean overlaps(ScheduleSlot other) {
        Objects.requireNonNull(other, "other");

        return start.isBefore(other.end)
                && other.start.isBefore(end);
    }
}