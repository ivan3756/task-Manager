package ru.taskmanager.validation;

import org.junit.jupiter.api.Test;
import ru.taskmanager.model.Priority;
import ru.taskmanager.model.Task;
import static org.junit.jupiter.api.Assertions.*;

class TaskValidatorTest {
    @Test void acceptsTaskWithTitle() {
        Task task = new Task("Prepare release", Priority.HIGH);
        assertTrue(new TaskValidator().validate(task).isValid());
    }
    @Test void rejectsBlankTitle() {
        Task task = new Task(); task.setTitle("   ");
        assertFalse(new TaskValidator().validate(task).isValid());
    }
}
