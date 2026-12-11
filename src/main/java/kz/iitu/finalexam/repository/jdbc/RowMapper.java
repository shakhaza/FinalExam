package kz.iitu.finalexam.repository.jdbc;

import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Превращает текущую строку {@link ResultSet} в объект.
 */
@FunctionalInterface
public interface RowMapper<T> {
    T map(ResultSet row) throws SQLException;
}
