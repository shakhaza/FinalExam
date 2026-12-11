package kz.iitu.finalexam.repository.jdbc;

import java.sql.PreparedStatement;
import java.sql.SQLException;

/**
 * Подставляет параметры в {@link PreparedStatement}.
 */
@FunctionalInterface
public interface StatementBinder {

    StatementBinder NONE = statement -> { };

    void bind(PreparedStatement statement) throws SQLException;
}
