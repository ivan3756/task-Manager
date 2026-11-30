
package ru.taskmanager.repository;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import ru.taskmanager.model.Task;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class SqliteTaskRepository implements TaskRepository {

    private final SqliteDatabase database;
    private final ObjectMapper mapper;

    public SqliteTaskRepository(SqliteDatabase database) {
        this.database = database;
        this.mapper = new ObjectMapper()
            .registerModule(new JavaTimeModule());
    }

    @Override
    public Task save(Task task) {
        task.validate();

        String sql = """
            INSERT INTO tasks (
                id, title, description, priority, status,
                created_at, updated_at, deadline, scheduled_date,
                estimated_minutes, progress, project_id,
                category, tags, dependency_ids, time_entries,
                recurring, archived
            )
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            ON CONFLICT(id) DO UPDATE SET
                title=excluded.title,
                description=excluded.description,
                priority=excluded.priority,
                status=excluded.status,
                updated_at=excluded.updated_at,
                deadline=excluded.deadline,
                scheduled_date=excluded.scheduled_date,
                estimated_minutes=excluded.estimated_minutes,
                progress=excluded.progress,
                project_id=excluded.project_id,
                category=excluded.category,
                tags=excluded.tags,
                dependency_ids=excluded.dependency_ids,
                time_entries=excluded.time_entries,
                recurring=excluded.recurring,
                archived=excluded.archived
            """;

        try (Connection connection = database.getConnection();
             PreparedStatement statement =
                 connection.prepareStatement(sql)) {

            statement.setString(1, task.getId().toString());
            statement.setString(2, task.getTitle());
            statement.setString(3, task.getDescription());
            statement.setString(4, task.getPriority().name());
            statement.setString(5, task.getStatus().name());
            statement.setString(6, text(task.getCreatedAt()));
            statement.setString(7, text(task.getUpdatedAt()));
            statement.setString(8, text(task.getDeadline()));
            statement.setString(9, text(task.getScheduledDate()));
            statement.setInt(10, task.getEstimatedMinutes());
            statement.setInt(11, task.getProgress());
            statement.setString(12, text(task.getProjectId()));
            statement.setString(13, task.getCategory());
            statement.setString(14, json(task.getTags()));
            statement.setString(15, json(task.getDependencyIds()));
            statement.setString(16, json(task.getTimeEntries()));
            statement.setInt(17, task.isRecurring() ? 1 : 0);
            statement.setInt(18, task.isArchived() ? 1 : 0);

            statement.executeUpdate();
            saveDependencies(connection, task);
            saveTimeEntries(connection, task);

            return task;
        } catch (SQLException exception) {
            throw failure("Не удалось сохранить задачу", exception);
        }
    }

    private void saveDependencies(
        Connection connection,
        Task task
    ) throws SQLException {
        try (PreparedStatement delete =
                 connection.prepareStatement(
                     "DELETE FROM task_dependencies " +
                         "WHERE predecessor_id = ?")) {

            delete.setString(1, task.getId().toString());
            delete.executeUpdate();
        }

        String sql = """
            INSERT INTO task_dependencies(
                predecessor_id, successor_id
            ) VALUES (?, ?)
            """;

        try (PreparedStatement insert =
                 connection.prepareStatement(sql)) {

            for (UUID dependency : task.getDependencyIds()) {
                insert.setString(1, dependency.toString());
                insert.setString(2, task.getId().toString());
                insert.addBatch();
            }

            insert.executeBatch();
        }
    }

    private void saveTimeEntries(
        Connection connection,
        Task task
    ) throws SQLException {
        try (PreparedStatement delete =
                 connection.prepareStatement(
                     "DELETE FROM time_entries WHERE task_id = ?")) {

            delete.setString(1, task.getId().toString());
            delete.executeUpdate();
        }

        String sql = """
            INSERT INTO time_entries(
                id, task_id, started_at, finished_at, description
            ) VALUES (?, ?, ?, ?, ?)
            """;

        try (PreparedStatement insert =
                 connection.prepareStatement(sql)) {

            for (var entry : task.getTimeEntries()) {
                insert.setString(1, entry.getId().toString());
                insert.setString(2, task.getId().toString());
                insert.setString(3, text(entry.getStartedAt()));
                insert.setString(4, text(entry.getFinishedAt()));
                insert.setString(5, entry.getDescription());
                insert.addBatch();
            }

            insert.executeBatch();
        }
    }

    @Override
    public Optional<Task> findById(UUID id) {
        String sql = "SELECT * FROM tasks WHERE id = ?";

        try (Connection connection = database.getConnection();
             PreparedStatement statement =
                 connection.prepareStatement(sql)) {

            statement.setString(1, id.toString());

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return Optional.of(readTask(result));
                }
                return Optional.empty();
            }
        } catch (SQLException exception) {
            throw failure("Не удалось найти задачу", exception);
        }
    }

    @Override
    public List<Task> findAll() {
        return query("SELECT * FROM tasks ORDER BY created_at DESC");
    }

    @Override
    public List<Task> findByProjectId(UUID projectId) {
        return query(
            "SELECT * FROM tasks WHERE project_id = ?",
            projectId.toString()
        );
    }

    @Override
    public List<Task> findByStatus(String status) {
        return query(
            "SELECT * FROM tasks WHERE status = ?",
            status
        );
    }

    private List<Task> query(String sql, String... parameters) {
        List<Task> tasks = new ArrayList<>();

        try (Connection connection = database.getConnection();
             PreparedStatement statement =
                 connection.prepareStatement(sql)) {

            for (int i = 0; i < parameters.length; i++) {
                statement.setString(i + 1, parameters[i]);
            }

            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    tasks.add(readTask(result));
                }
            }

            return tasks;
        } catch (SQLException exception) {
            throw failure("Ошибка чтения задач", exception);
        }
    }

    private Task readTask(ResultSet result) throws SQLException {
        try {
            Task task = new Task();

            task.setId(UUID.fromString(result.getString("id")));
            task.setTitle(result.getString("title"));
            task.setDescription(result.getString("description"));
            task.setPriority(
                ru.taskmanager.model.Priority.valueOf(
                    result.getString("priority")
                )
            );
            task.setStatus(
                ru.taskmanager.model.TaskStatus.valueOf(
                    result.getString("status")
                )
            );
            task.setCreatedAt(java.time.LocalDateTime.parse(
                result.getString("created_at")
            ));
            task.setUpdatedAt(java.time.LocalDateTime.parse(
                result.getString("updated_at")
            ));

            String deadline = result.getString("deadline");
            if (deadline != null) {
                task.setDeadline(java.time.LocalDate.parse(deadline));
            }

            String scheduled = result.getString("scheduled_date");
            if (scheduled != null) {
                task.setScheduledDate(
                    java.time.LocalDate.parse(scheduled)
                );
            }

            task.setEstimatedMinutes(
                result.getInt("estimated_minutes")
            );
            task.setProgress(result.getInt("progress"));

            String projectId = result.getString("project_id");
            if (projectId != null) {
                task.setProjectId(UUID.fromString(projectId));
            }

            task.setCategory(result.getString("category"));
            task.setTags(mapper.readValue(
                result.getString("tags"),
                new TypeReference<List<String>>() {}
            ));
            task.setDependencyIds(mapper.readValue(
                result.getString("dependency_ids"),
                new TypeReference<List<UUID>>() {}
            ));
            task.setTimeEntries(mapper.readValue(
                result.getString("time_entries"),
                new TypeReference<List<
                    ru.taskmanager.model.TimeEntry
                >>() {}
            ));

            task.setRecurring(result.getInt("recurring") == 1);
            task.setArchived(result.getInt("archived") == 1);

            task.validate();
            return task;
        } catch (Exception exception) {
            throw new SQLException(
                "Ошибка преобразования записи задачи",
                exception
            );
        }
    }

    @Override
    public boolean deleteById(UUID id) {
        return execute(
            "DELETE FROM tasks WHERE id = ?",
            id.toString()
        ) > 0;
    }

    @Override
    public boolean existsById(UUID id) {
        return findById(id).isPresent();
    }

    @Override
    public long count() {
        try (Connection connection = database.getConnection();
             Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery(
                 "SELECT COUNT(*) FROM tasks"
             )) {
            return result.next() ? result.getLong(1) : 0;
        } catch (SQLException exception) {
            throw failure("Ошибка подсчёта задач", exception);
        }
    }

    @Override
    public void deleteAll() {
        execute("DELETE FROM tasks");
    }

    private int execute(String sql) {
        try (Connection connection = database.getConnection();
             Statement statement = connection.createStatement()) {
            return statement.executeUpdate(sql);
        } catch (SQLException exception) {
            throw failure("Ошибка изменения задач", exception);
        }
    }

    private int execute(String sql, String parameter) {
        try (Connection connection = database.getConnection();
             PreparedStatement statement =
                 connection.prepareStatement(sql)) {

            statement.setString(1, parameter);
            return statement.executeUpdate();
        } catch (SQLException exception) {
            throw failure("Ошибка изменения задач", exception);
        }
    }

    private String json(Object value) {
        try {
            return mapper.writeValueAsString(value);
        } catch (Exception exception) {
            throw new IllegalStateException(
                "Ошибка JSON-сериализации", exception
            );
        }
    }

    private String text(Object value) {
        return value == null ? null : value.toString();
    }

    private SqliteDatabase.DatabaseException failure(
        String message,
        SQLException exception
    ) {
        return new SqliteDatabase.DatabaseException(
            message, exception
        );
    }
}
