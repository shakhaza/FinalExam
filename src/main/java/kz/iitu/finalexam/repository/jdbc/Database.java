package kz.iitu.finalexam.repository.jdbc;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import kz.iitu.finalexam.repository.DataAccessException;

import javax.sql.DataSource;
import java.sql.SQLException;
import java.util.Objects;

/**
 * Подключение к PostgreSQL: пул соединений HikariCP, все соединения работают в схеме приложения.
 */
public final class Database implements AutoCloseable {

    private static final long CONNECTION_TIMEOUT_MS = 10_000;

    private final DatabaseConfig config;
    private final HikariDataSource dataSource;

    public Database(DatabaseConfig config) {
        this.config = Objects.requireNonNull(config, "config");

        HikariConfig hikari = new HikariConfig();
        hikari.setPoolName("coffee-house-db");
        hikari.setJdbcUrl(config.getUrl());
        hikari.setUsername(config.getUser());
        hikari.setPassword(config.getPassword());
        // Таблицы лежат в отдельной схеме: Hikari выставляет её каждому соединению (search_path)
        hikari.setSchema(config.getSchema());
        hikari.setMaximumPoolSize(config.getPoolSize());
        hikari.setMinimumIdle(1);
        hikari.setConnectionTimeout(CONNECTION_TIMEOUT_MS);

        try {
            this.dataSource = new HikariDataSource(hikari);
        } catch (RuntimeException e) {
            throw new DataAccessException(connectionErrorMessage(e), e);
        }
    }

    /** SQLSTATE PostgreSQL «invalid_password». */
    private static final String INVALID_PASSWORD = "28P01";

    /** Понятное сообщение об ошибке подключения; для неверного пароля — с подсказкой, что проверить. */
    static String connectionErrorMessage(Throwable error) {
        String message = "Не удалось подключиться к базе данных: " + root(error).getMessage();
        for (Throwable t = error; t != null; t = t.getCause()) {
            if (t instanceof SQLException sql && INVALID_PASSWORD.equals(sql.getSQLState())) {
                return message + ". Сервер отклонил пароль из db.password. Пулер Supabase в тексте ошибки "
                        + "показывает логин без id проекта, хотя получил полный db.user. Нужен пароль базы данных "
                        + "(Supabase → Project Settings → Database), а не пароль аккаунта";
            }
            if (t.getCause() == t) {
                break;
            }
        }
        return message;
    }

    /** Подключение по настройкам из {@code db.properties}. */
    public static Database fromClasspathConfig() {
        return new Database(DatabaseConfig.loadFromClasspath());
    }

    public DataSource dataSource() {
        return dataSource;
    }

    public String schema() {
        return config.getSchema();
    }

    @Override
    public void close() {
        dataSource.close();
    }

    private static Throwable root(Throwable e) {
        Throwable root = e;
        while (root.getCause() != null && root.getCause() != root) {
            root = root.getCause();
        }
        return root;
    }
}
