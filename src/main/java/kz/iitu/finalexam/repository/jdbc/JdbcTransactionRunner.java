package kz.iitu.finalexam.repository.jdbc;

import kz.iitu.finalexam.repository.TransactionRunner;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * Транзакции на JDBC. Соединение текущей транзакции запоминается для потока (ThreadLocal), поэтому все
 * репозитории, вызванные внутри {@link #runInTransaction}, работают в одной транзакции.
 * Сложность допустима: без этого регистрация по коду могла бы сохранить пользователя, не погасив код.
 */
public class JdbcTransactionRunner implements TransactionRunner {

    private final DataSource dataSource;
    /** Соединение транзакции, которая сейчас идёт в этом потоке; null — транзакции нет. */
    private final ThreadLocal<Connection> current = new ThreadLocal<>();

    public JdbcTransactionRunner(DataSource dataSource) {
        this.dataSource = dataSource;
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
            } catch (RuntimeException e) {
                connection.rollback(); // ошибка в работе — отменяем все её изменения
                throw e;
            } finally {
                current.remove(); // autocommit вернёт сам пул при возврате соединения
            }
        } catch (SQLException e) {
            throw SqlErrors.translate("Ошибка транзакции", e);
        }
    }

    /**
     * Соединение для запроса: внутри транзакции — её соединение, иначе — новое из пула (autocommit).
     * После запроса его нужно отдать через {@link #releaseConnection}.
     */
    public Connection getConnection() throws SQLException {
        Connection transactional = current.get();
        if (transactional != null) {
            return transactional;
        }
        return dataSource.getConnection();
    }

    /** Вернуть соединение в пул. Соединение транзакции не закрываем — его закроет runInTransaction. */
    public void releaseConnection(Connection connection) {
        if (connection == null || connection == current.get()) {
            return;
        }
        try {
            connection.close();
        } catch (SQLException e) {
            // ошибка при закрытии не влияет на результат запроса — пул сам заменит сломанное соединение
        }
    }
}
