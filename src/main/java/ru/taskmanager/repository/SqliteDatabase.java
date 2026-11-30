
package ru.taskmanager.repository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Objects;

public class SqliteDatabase {

    private final String jdbcUrl;

    public SqliteDatabase(String databasePath) {
        Objects.requireNonNull(databasePath);

        Path path = Path.of(databasePath)
            .toAbsolutePath()
            .normalize();

        try {
            Path parent = path.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
        } catch (IOException exception) {
            throw new DatabaseException(
                "Не удалось создать каталог базы данных",
                exception
            );
        }

        this.jdbcUrl = "jdbc:sqlite:" + path;
        loadDriver();
    }

    private void loadDriver() {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException exception) {
            throw new DatabaseException(
                "Драйвер SQLite не найден",
                exception
            );
        }
    }

    public Connection getConnection() {
        try {
            Connection connection =
                DriverManager.getConnection(jdbcUrl);

            try (var statement =
                     connection.createStatement()) {
                statement.execute("PRAGMA foreign_keys = ON");
                statement.execute("PRAGMA busy_timeout = 5000");
            }

            return connection;
        } catch (SQLException exception) {
            throw new DatabaseException(
                "Ошибка подключения к SQLite",
                exception
            );
        }
    }

    public String getJdbcUrl() {
        return jdbcUrl;
    }

    public static class DatabaseException
            extends RuntimeException {

        public DatabaseException(String message) {
            super(message);
        }

        public DatabaseException(
            String message,
            Throwable cause
        ) {
            super(message, cause);
        }
    }
}
