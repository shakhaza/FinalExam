package kz.iitu.finalexam.repository.jdbc;

import java.sql.SQLException;

/**
 * Функция, которая может бросить {@link SQLException}.
 */
@FunctionalInterface
public interface SqlFunction<T, R> {
    R apply(T value) throws SQLException;
}
