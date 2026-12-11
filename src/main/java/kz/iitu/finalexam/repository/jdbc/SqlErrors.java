package kz.iitu.finalexam.repository.jdbc;

import kz.iitu.finalexam.repository.DataAccessException;
import kz.iitu.finalexam.repository.DuplicateKeyException;

import java.sql.SQLException;

/**
 * Перевод {@link SQLException} в исключения слоя хранения.
 */
final class SqlErrors {

    /** SQLSTATE PostgreSQL «unique_violation». */
    private static final String UNIQUE_VIOLATION = "23505";

    private SqlErrors() {
    }

    static DataAccessException translate(String message, SQLException e) {
        if (UNIQUE_VIOLATION.equals(e.getSQLState())) {
            return new DuplicateKeyException(message + ": нарушена уникальность", e);
        }
        return new DataAccessException(message + ": " + e.getMessage(), e);
    }
}
