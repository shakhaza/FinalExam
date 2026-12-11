package kz.iitu.finalexam.repository.jdbc;

import kz.iitu.finalexam.model.user.Role;
import kz.iitu.finalexam.model.user.User;
import kz.iitu.finalexam.repository.UserRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Пользователи в таблице users (PostgreSQL). Логин ищется без учёта регистра;
 * занятый логин даёт DuplicateKeyException (уникальный индекс в БД).
 */
public class JdbcUserRepository extends BaseJdbcRepository implements UserRepository {

    private static final String SELECT = "SELECT " + UserRows.COLUMNS + " FROM users";

    /** Вставить нового или обновить существующего. Роль и дата создания после вставки не меняются. */
    private static final String UPSERT = "INSERT INTO users (" + UserRows.COLUMNS + ") "
            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) "
            + "ON CONFLICT (id) DO UPDATE SET "
            + "full_name = EXCLUDED.full_name, login = EXCLUDED.login, "
            + "password_hash = EXCLUDED.password_hash, password_salt = EXCLUDED.password_salt, "
            + "active = EXCLUDED.active, balance = EXCLUDED.balance, bonus_points = EXCLUDED.bonus_points, "
            + "drinks_purchased = EXCLUDED.drinks_purchased, vip = EXCLUDED.vip, "
            + "staff_position = EXCLUDED.staff_position, completed_orders = EXCLUDED.completed_orders";

    public JdbcUserRepository(JdbcTransactionRunner jdbc) {
        super(jdbc);
    }

    @Override
    public Optional<User> findById(UUID id) {
        return firstOf(findUsers(SELECT + " WHERE id = ?", id));
    }

    @Override
    public List<User> findAll() {
        return findUsers(SELECT + " ORDER BY created_at, login");
    }

    @Override
    public void save(User user) {
        Connection connection = null;
        try {
            connection = jdbc.getConnection();
            try (PreparedStatement statement = connection.prepareStatement(UPSERT)) {
                UserRows.bind(statement, user);
                statement.executeUpdate();
            }
        } catch (SQLException e) {
            throw SqlErrors.translate("Не удалось сохранить пользователя", e);
        } finally {
            jdbc.releaseConnection(connection);
        }
    }

    @Override
    public void deleteById(UUID id) {
        update("DELETE FROM users WHERE id = ?", id);
    }

    @Override
    public Optional<User> findByLogin(String login) {
        return firstOf(findUsers(SELECT + " WHERE lower(login) = lower(?)", login));
    }

    @Override
    public boolean existsByLogin(String login) {
        return countRows("SELECT count(*) FROM users WHERE lower(login) = lower(?)", login) > 0;
    }

    @Override
    public List<User> findByRole(Role role) {
        return findUsers(SELECT + " WHERE role = ? ORDER BY created_at, login", role.name());
    }

    @Override
    public boolean existsByRole(Role role) {
        return countRows("SELECT count(*) FROM users WHERE role = ?", role.name()) > 0;
    }

    @Override
    public long count() {
        return countRows("SELECT count(*) FROM users");
    }

    /** Выполнить SELECT и прочитать всех найденных пользователей. */
    private List<User> findUsers(String sql, Object... parameters) {
        Connection connection = null;
        try {
            connection = jdbc.getConnection();
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                setParameters(statement, parameters);
                try (ResultSet rows = statement.executeQuery()) {
                    List<User> users = new ArrayList<>();
                    while (rows.next()) {
                        users.add(UserRows.read(rows));
                    }
                    return users;
                }
            }
        } catch (SQLException e) {
            throw SqlErrors.translate("Не удалось прочитать пользователей", e);
        } finally {
            jdbc.releaseConnection(connection);
        }
    }

    private static Optional<User> firstOf(List<User> users) {
        if (users.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(users.get(0));
    }
}
