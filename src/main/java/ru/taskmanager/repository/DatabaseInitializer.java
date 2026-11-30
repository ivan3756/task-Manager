
package ru.taskmanager.repository;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

public class DatabaseInitializer {

    private final SqliteDatabase database;

    public DatabaseInitializer(SqliteDatabase database) {
        this.database = database;
    }

    public void initialize() {
        try (Connection connection =
                 database.getConnection()) {

            connection.setAutoCommit(false);

            try {
                for (String sql : schema()) {
                    try (Statement statement =
                             connection.createStatement()) {
                        statement.execute(sql);
                    }
                }

                connection.commit();
            } catch (SQLException exception) {
                connection.rollback();
                throw exception;
            }
        } catch (SQLException exception) {
            throw new SqliteDatabase.DatabaseException(
                "Не удалось инициализировать базу данных",
                exception
            );
        }
    }

    private List<String> schema() {
        return List.of(
            """
            CREATE TABLE IF NOT EXISTS projects (
                id TEXT PRIMARY KEY,
                name TEXT NOT NULL,
                description TEXT,
                start_date TEXT,
                deadline TEXT,
                color TEXT,
                archived INTEGER NOT NULL DEFAULT 0,
                task_ids TEXT
            )
            """,
            """
            CREATE TABLE IF NOT EXISTS tasks (
                id TEXT PRIMARY KEY,
                title TEXT NOT NULL,
                description TEXT,
                priority TEXT NOT NULL,
                status TEXT NOT NULL,
                created_at TEXT,
                updated_at TEXT,
                deadline TEXT,
                scheduled_date TEXT,
                estimated_minutes INTEGER NOT NULL DEFAULT 0,
                progress INTEGER NOT NULL DEFAULT 0,
                project_id TEXT,
                category TEXT,
                tags TEXT,
                dependency_ids TEXT,
                time_entries TEXT,
                recurring INTEGER NOT NULL DEFAULT 0,
                archived INTEGER NOT NULL DEFAULT 0,
                FOREIGN KEY(project_id)
                    REFERENCES projects(id)
                    ON DELETE SET NULL
            )
            """,
            """
            CREATE TABLE IF NOT EXISTS task_dependencies (
                predecessor_id TEXT NOT NULL,
                successor_id TEXT NOT NULL,
                PRIMARY KEY(predecessor_id, successor_id),
                FOREIGN KEY(predecessor_id)
                    REFERENCES tasks(id) ON DELETE CASCADE,
                FOREIGN KEY(successor_id)
                    REFERENCES tasks(id) ON DELETE CASCADE
            )
            """,
            """
            CREATE TABLE IF NOT EXISTS time_entries (
                id TEXT PRIMARY KEY,
                task_id TEXT NOT NULL,
                started_at TEXT NOT NULL,
                finished_at TEXT NOT NULL,
                description TEXT,
                FOREIGN KEY(task_id)
                    REFERENCES tasks(id) ON DELETE CASCADE
            )
            """,
            """
            CREATE INDEX IF NOT EXISTS idx_tasks_status
            ON tasks(status)
            """,
            """
            CREATE INDEX IF NOT EXISTS idx_tasks_deadline
            ON tasks(deadline)
            """,
            """
            CREATE INDEX IF NOT EXISTS idx_tasks_project
            ON tasks(project_id)
            """,
            """
            CREATE INDEX IF NOT EXISTS idx_dependencies_successor
            ON task_dependencies(successor_id)
            """
        );
    }
}
