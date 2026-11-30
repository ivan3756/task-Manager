package ru.taskmanager.scheduler;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public record ScheduleResult(
        List<ScheduleSlot> slots,
        Map<UUID, String> unscheduledTasks,
        LocalDate endDate,
        int totalScheduledMinutes
) {

    public ScheduleResult {
        slots = List.copyOf(slots);
        unscheduledTasks = Map.copyOf(unscheduledTasks);

        if (totalScheduledMinutes < 0) {
            throw new IllegalArgumentException(
                    "Общее время не может быть отрицательным"
            );
        }
    }

    public boolean isComplete() {
        return unscheduledTasks.isEmpty();
    }

    public int getScheduledTaskCount() {
        return slots.size();
    }

    public int getUnscheduledTaskCount() {
        return unscheduledTasks.size();
    }
}