package ru.taskmanager.scheduler;

import java.time.LocalDate;
import java.util.List;

public record DailySchedule(
        LocalDate date,
        List<ScheduleSlot> slots,
        int totalMinutes,
        int availableMinutes
) {

    public DailySchedule {
        slots = List.copyOf(slots);

        if (totalMinutes < 0 || availableMinutes < 0) {
            throw new IllegalArgumentException(
                    "Количество минут не может быть отрицательным"
            );
        }

        if (totalMinutes > availableMinutes) {
            throw new IllegalArgumentException(
                    "Запланированное время превышает доступное"
            );
        }
    }

    public int getFreeMinutes() {
        return availableMinutes - totalMinutes;
    }

    public boolean isEmpty() {
        return slots.isEmpty();
    }

    public double getLoadPercent() {
        if (availableMinutes == 0) {
            return 0;
        }

        return totalMinutes * 100.0 / availableMinutes;
    }
}