
package ru.taskmanager.repository;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import ru.taskmanager.model.Project;
import ru.taskmanager.model.Task;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

public class JsonBackupService {

    private final TaskRepository taskRepository;
    private final ProjectRepository projectRepository;
    private final ObjectMapper mapper;

    public JsonBackupService(
        TaskRepository taskRepository,
        ProjectRepository projectRepository
    ) {
        this.taskRepository = taskRepository;
        this.projectRepository = projectRepository;

        mapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .enable(SerializationFeature.INDENT_OUTPUT);
    }

    public void createBackup(Path destination) {
        BackupData backup = new BackupData(
            LocalDateTime.now(),
            taskRepository.findAll(),
            projectRepository.findAll()
        );

        try {
            Path parent = destination.toAbsolutePath().getParent();

            if (parent != null) {
                Files.createDirectories(parent);
            }

            mapper.writeValue(destination.toFile(), backup);
        } catch (IOException exception) {
            throw new IllegalStateException(
                "Не удалось создать резервную копию",
                exception
            );
        }
    }

    public BackupData readBackup(Path source) {
        try {
            return mapper.readValue(
                source.toFile(),
                BackupData.class
            );
        } catch (IOException exception) {
            throw new IllegalStateException(
                "Не удалось прочитать резервную копию",
                exception
            );
        }
    }

    public void restoreBackup(Path source) {
        BackupData backup = readBackup(source);

        taskRepository.deleteAll();
        projectRepository.deleteAll();

        for (Project project : backup.projects()) {
            projectRepository.save(project);
        }

        for (Task task : backup.tasks()) {
            taskRepository.save(task);
        }
    }

    public record BackupData(
        LocalDateTime createdAt,
        List<Task> tasks,
        List<Project> projects
    ) {
    }
}
