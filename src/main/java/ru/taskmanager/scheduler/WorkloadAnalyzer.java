package ru.taskmanager.scheduler;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class WorkloadAnalyzer {

    private final int dailyCapacityMinutes;

    public WorkloadAnalyzer(int dailyCapacityMinutes) {
        if (dailyCapacityMinutes <= 0) {
            throw new IllegalArgumentException(
                    "Дневная вместимость должна быть положительной"
            );
        }

        this.dailyCapacityMinutes = dailyCapacityMinutes;
    }

    public List<DailySchedule> analyze(ScheduleResult result) {
        Objects.requireNonNull(result, "result");

        Map<LocalDate, List<ScheduleSlot>> grouped = new LinkedHashMap<>();

        result.slots().stream()
                .sorted(Comparator.comparing(ScheduleSlot::start))
                .forEach(slot -> grouped
                        .computeIfAbsent(
                                slot.getDate(),
                                ignored -> new ArrayList<>()
                        )
                        .add(slot));

        List<DailySchedule> schedules = new ArrayList<>();

        grouped.forEach((date, slots) -> {
            int total = slots.stream()
                    .mapToInt(ScheduleSlot::durationMinutes)
                    .sum();

            schedules.add(new DailySchedule(
                    date,
                    slots,
                    total,
                    dailyCapacityMinutes
            ));
        });

        return List.copyOf(schedules);
    }

    public List<DailySchedule> getOverloadedDays(
            List<DailySchedule> schedules,
            double thresholdPercent
    ) {
        Objects.requireNonNull(schedules, "schedules");

        if (thresholdPercent < 0 || thresholdPercent > 100) {
            throw new IllegalArgumentException(
                    "Порог должен находиться в диапазоне от 0 до 100"
            );
        }

        return schedules.stream()
                .filter(schedule ->
                        schedule.getLoadPercent() >= thresholdPercent)
                .toList();
    }

    public int calculateTotalMinutes(
            List<DailySchedule> schedules
    ) {
        Objects.requireNonNull(schedules, "schedules");

        return schedules.stream()
                .mapToInt(DailySchedule::totalMinutes)
                .sum();
    }

    public double calculateAverageLoad(
            List<DailySchedule> schedules
    ) {
        Objects.requireNonNull(schedules, "schedules");

        if (schedules.isEmpty()) {
            return 0;
        }

        return schedules.stream()
                .mapToDouble(DailySchedule::getLoadPercent)
                .average()
                .orElse(0);
    }

    public int getDailyCapacityMinutes() {
        return dailyCapacityMinutes;
    }
}