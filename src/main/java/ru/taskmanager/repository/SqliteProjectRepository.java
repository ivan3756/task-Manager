
package ru.taskmanager.repository;

import ru.taskmanager.model.Project;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class SqliteProjectRepository implements ProjectRepository {

    private final SqliteDatabase database;

    public SqliteProjectRepository(SqliteDatabase database) {
        this.database = database;
    }

    @Override
    public Project save(Project project) {
        project.validate();

        String sql = """
            INSERT INTO projects(
                id, name, description, start_date,
                deadline, color, archived, task_ids
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            ON CONFLICT(id) DO UPDATE SET
                name=excluded.name,
                description=excluded.description,
                start_date=excluded.start_date,
                deadline=excluded.deadline,
                color=excluded.color,
                archived=excluded.archived,
                task_ids=excluded.task_ids
            """;

        try (Connection connection = database.getConnection();
             PreparedStatement statement =
                 connection.prepareStatement(sql)) {

            statement.setString(1, project.getId().toString());
            statement.setString(2, project.getName());
            statement.setString(3, project.getDescription());
            statement.setString(4, text(project.getStartDate()));
            statement.setString(5, text(project.getDeadline()));
            statement.setString(6, project.getColor());
            statement.setInt(7, project.isArchived() ? 1 : 0);
            statement.setString(
                8,
                project.getTaskIds().toString()
            );

            statement.executeUpdate();
            return project;
        } catch (SQLException exception) {
            throw new SqliteDatabase.DatabaseException(
                "Не удалось сохранить проект",
                exception
            );
        }
    }

    @Override
    public Optional<Project> findById(UUID id) {
        try (Connection connection = database.getConnection();
             PreparedStatement statement =
                 connection.prepareStatement(
                     "SELECT * FROM projects WHERE id = ?"
                 )) {

            statement.setString(1, id.toString());

            try (ResultSet result = statement.executeQuery()) {
                return result.next()
                    ? Optional.of(read(result))
                    : Optional.empty();
            }
        } catch (SQLException exception) {
            throw new SqliteDatabase.DatabaseException(
                "Не удалось найти проект", exception
            );
        }
    }

    @Override
    public List<Project> findAll() {
        List<Project> projects = new ArrayList<>();

        try (Connection connection = database.getConnection();
             PreparedStatement statement =
                 connection.prepareStatement(
                     "SELECT * FROM projects ORDER BY name"
                 );
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {
                projects.add(read(result));
            }

            return projects;
        } catch (SQLException exception) {
            throw new SqliteDatabase.DatabaseException(
                "Не удалось получить проекты", exception
            );
        }
    }

    private Project read(ResultSet result) throws SQLException {
        Project project = new Project();

        project.setId(UUID.fromString(result.getString("id")));
        project.setName(result.getString("name"));
        project.setDescription(result.getString("description"));

        String start = result.getString("start_date");
        if (start != null) {
            project.setStartDate(
                java.time.LocalDate.parse(start)
            );
        }

        String deadline = result.getString("deadline");
        if (deadline != null) {
            project.setDeadline(
                java.time.LocalDate.parse(deadline)
            );
        }

        project.setColor(result.getString("color"));
        project.setArchived(result.getInt("archived") == 1);

        // Список задач восстанавливается через TaskRepository.
        project.validate();
        return project;
    }

    @Override
    public boolean deleteById(UUID id) {
        try (Connection connection = database.getConnection();
             PreparedStatement statement =
                 connection.prepareStatement(
                     "DELETE FROM projects WHERE id = ?"
                 )) {

            statement.setString(1, id.toString());
            return statement.executeUpdate() > 0;
        } catch (SQLException exception) {
            throw new SqliteDatabase.DatabaseException(
                "Не удалось удалить проект", exception
            );
        }
    }

    @Override
    public boolean existsById(UUID id) {
        return findById(id).isPresent();
    }

    @Override
    public long count() {
        try (Connection connection = database.getConnection();
             PreparedStatement statement =
                 connection.prepareStatement(
                     "SELECT COUNT(*) FROM projects"
                 );
             ResultSet result = statement.executeQuery()) {

            return result.next() ? result.getLong(1) : 0;
        } catch (SQLException exception) {
            throw new SqliteDatabase.DatabaseException(
                "Не удалось подсчитать проекты", exception
            );
        }
    }

    @Override
    public void deleteAll() {
        try (Connection connection = database.getConnection();
             PreparedStatement statement =
                 connection.prepareStatement(
                     "DELETE FROM projects"
                 )) {
            statement.executeUpdate();
        } catch (SQLException exception) {
            throw new SqliteDatabase.DatabaseException(
                "Не удалось удалить проекты", exception
            );
        }
    }

    private String text(Object value) {
        return value == null ? null : value.toString();
    }
}
