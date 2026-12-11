package kz.iitu.finalexam.repository.jdbc;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Общие действия JDBC-репозиториев. SQL выполняется только через PreparedStatement
 * с параметрами «?» — значения никогда не вклеиваются в текст запроса.
 */
abstract class BaseJdbcRepository {

    protected final JdbcTransactionRunner jdbc;

    protected BaseJdbcRepository(JdbcTransactionRunner jdbc) {
        this.jdbc = jdbc;
    }

    /** INSERT, UPDATE или DELETE с параметрами (не null). Возвращает число изменённых строк. */
    protected int update(String sql, Object... parameters) {
        Connection connection = null;
        try {
            connection = jdbc.getConnection();
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                setParameters(statement, parameters);
                return statement.executeUpdate();
            }
        } catch (SQLException e) {
            throw SqlErrors.translate("Ошибка изменения данных в БД", e);
        } finally {
            jdbc.releaseConnection(connection);
        }
    }

    /** Запрос вида SELECT count(*) ... — возвращает это число. */
    protected long countRows(String sql, Object... parameters) {
        Connection connection = null;
        try {
            connection = jdbc.getConnection();
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                setParameters(statement, parameters);
                try (ResultSet rows = statement.executeQuery()) {
                    rows.next();
                    return rows.getLong(1);
                }
            }
        } catch (SQLException e) {
            throw SqlErrors.translate("Ошибка запроса к БД", e);
        } finally {
            jdbc.releaseConnection(connection);
        }
    }

    protected static void setParameters(PreparedStatement statement, Object... parameters) throws SQLException {
        for (int i = 0; i < parameters.length; i++) {
            statement.setObject(i + 1, parameters[i]); // номера параметров в JDBC начинаются с 1
        }
    }
}
