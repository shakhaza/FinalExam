package kz.iitu.finalexam.repository.jdbc;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Общие операции JDBC-репозиториев: запросы только через {@link PreparedStatement} с параметрами.
 */
abstract class AbstractJdbcRepository {

    protected final JdbcTransactionRunner jdbc;

    protected AbstractJdbcRepository(JdbcTransactionRunner jdbc) {
        this.jdbc = Objects.requireNonNull(jdbc, "jdbc");
    }

    protected int update(String sql, StatementBinder binder) {
        return jdbc.withConnection(connection -> {
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                binder.bind(statement);
                return statement.executeUpdate();
            }
        });
    }

    protected <T> List<T> query(String sql, StatementBinder binder, RowMapper<T> mapper) {
        return jdbc.withConnection(connection -> {
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                binder.bind(statement);
                try (ResultSet rows = statement.executeQuery()) {
                    List<T> result = new ArrayList<>();
                    while (rows.next()) {
                        result.add(mapper.map(rows));
                    }
                    return result;
                }
            }
        });
    }

    protected <T> Optional<T> queryOne(String sql, StatementBinder binder, RowMapper<T> mapper) {
        List<T> rows = query(sql, binder, mapper);
        if (rows.size() > 1) {
            throw new IllegalStateException("Ожидалась одна строка, получено " + rows.size());
        }
        return rows.stream().findFirst();
    }

    /** Запрос вида {@code SELECT EXISTS(...)}. */
    protected boolean exists(String sql, StatementBinder binder) {
        return queryOne(sql, binder, row -> row.getBoolean(1)).orElse(false);
    }

    protected static void setInstant(PreparedStatement statement, int index, Instant value) throws SQLException {
        if (value == null) {
            statement.setNull(index, Types.TIMESTAMP_WITH_TIMEZONE);
        } else {
            statement.setObject(index, OffsetDateTime.ofInstant(value, ZoneOffset.UTC));
        }
    }

    protected static Instant getInstant(ResultSet row, String column) throws SQLException {
        OffsetDateTime value = row.getObject(column, OffsetDateTime.class);
        return value == null ? null : value.toInstant();
    }

    protected static void setNullableInt(PreparedStatement statement, int index, Integer value) throws SQLException {
        if (value == null) {
            statement.setNull(index, Types.INTEGER);
        } else {
            statement.setInt(index, value);
        }
    }

    protected static void setNullableBoolean(PreparedStatement statement, int index, Boolean value)
            throws SQLException {
        if (value == null) {
            statement.setNull(index, Types.BOOLEAN);
        } else {
            statement.setBoolean(index, value);
        }
    }
}
