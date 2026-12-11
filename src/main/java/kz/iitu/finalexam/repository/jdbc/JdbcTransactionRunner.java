package kz.iitu.finalexam.repository.jdbc;

import kz.iitu.finalexam.repository.TransactionRunner;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Objects;

/**
 * Транзакции на JDBC. Соединение текущей транзакции привязано к потоку (ThreadLocal), поэтому все
 * репозитории, вызванные внутри {@link #runInTransaction}, работают в одной транзакции.
 * Сложность допустима: без этого регистрация по коду могла бы сохранить пользователя, не погасив код.
 */
public final class JdbcTransactionRunner implements TransactionRunner {

    private final DataSource dataSource;
    private final ThreadLocal<Connection> current = new ThreadLocal<>();

    public JdbcTransactionRunner(DataSource dataSource) {
        this.dataSource = Objects.requireNonNull(dataSource, "dataSource");
    }

    @Override
    public void runInTransaction(Runnable work) {
        if (current.get() != null) {
            work.run(); // вложенный вызов — часть внешней транзакции
            return;
        }
        try (Connection connection = dataSource.getConnection()) {
            connection.setAutoCommit(false);
            current.set(connection);
            try {
                work.run();
                connection.commit();
            } catch (RuntimeException | Error e) {
                rollback(connection, e);
                throw e;
            } finally {
                // autocommit вернёт сам пул при возврате соединения
                current.remove();
            }
        } catch (SQLException e) {
            throw SqlErrors.translate("Ошибка транзакции", e);
        }
    }

    /**
     * Выполнить работу с соединением текущей транзакции, а вне транзакции —
     * с отдельным соединением в режиме autocommit.
     */
    public <T> T withConnection(SqlFunction<Connection, T> work) {
        try {
            Connection transactional = current.get();
            if (transactional != null) {
                return work.apply(transactional);
            }
            try (Connection connection = dataSource.getConnection()) {
                return work.apply(connection);
            }
        } catch (SQLException e) {
            throw SqlErrors.translate("Ошибка запроса к БД", e);
        }
    }

    private static void rollback(Connection connection, Throwable reason) {
        try {
            connection.rollback();
        } catch (SQLException rollbackError) {
            reason.addSuppressed(rollbackError);
        }
    }
}
