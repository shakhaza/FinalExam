package kz.iitu.finalexam.repository.jdbc;

import kz.iitu.finalexam.repository.DataAccessException;
import org.junit.jupiter.api.Assumptions;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.UUID;

/**
 * Временная схема {@code it_*} в настоящей БД из db.properties: создаётся с таблицами
 * перед тестами и удаляется целиком после них. Данные приложения не затрагиваются.
 */
final class TestDatabase implements AutoCloseable {

    final Database database;
    final JdbcTransactionRunner jdbc;

    private TestDatabase(Database database) {
        this.database = database;
        this.jdbc = new JdbcTransactionRunner(database.dataSource());
    }

    static TestDatabase createTemporary() {
        DatabaseConfig config;
        try {
            config = DatabaseConfig.loadFromClasspath();
        } catch (DataAccessException e) {
            Assumptions.abort("Нет db.properties — JDBC-тесты пропущены");
            throw e;
        }
        String schema = "it_" + UUID.randomUUID().toString().replace("-", "").substring(0, 12);
        Database database = new Database(config.withSchema(schema));
        try {
            new SchemaInitializer(database).initialize();
        } catch (RuntimeException e) {
            database.close();
            throw e;
        }
        return new TestDatabase(database);
    }

    void clearTables() {
        execute("TRUNCATE invite_codes, users, menu_items, inventory");
    }

    void execute(String sql) {
        try (Connection connection = database.dataSource().getConnection();
             Statement statement = connection.createStatement()) {
            statement.execute(sql);
        } catch (SQLException e) {
            throw new IllegalStateException(sql, e);
        }
    }

    @Override
    public void close() {
        try {
            execute("DROP SCHEMA IF EXISTS " + database.schema() + " CASCADE");
        } finally {
            database.close();
        }
    }
}
