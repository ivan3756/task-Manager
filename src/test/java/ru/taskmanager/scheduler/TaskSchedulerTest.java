package ru.taskmanager.scheduler;

import org.junit.jupiter.api.Test;
import ru.taskmanager.model.Priority;
import ru.taskmanager.model.Task;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class TaskSchedulerTest {
    @Test void schedulesTasksWithinWorkdayCapacity() {
        Task a = new Task("A", Priority.HIGH); a.setEstimatedMinutes(120);
        Task b = new Task("B", Priority.MEDIUM); b.setEstimatedMinutes(90);
        TaskScheduler scheduler = new TaskScheduler(new PrioritySchedulingStrategy(), 240, LocalTime.of(9,0));
        ScheduleResult result = scheduler.createSchedule(List.of(a,b), LocalDate.of(2026, 11, 26));
        assertEquals(2, result.getScheduledTaskCount());
        assertEquals(210, result.totalScheduledMinutes());
        assertTrue(result.isComplete());
    }
}
