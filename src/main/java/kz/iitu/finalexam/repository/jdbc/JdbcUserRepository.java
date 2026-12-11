package kz.iitu.finalexam.repository.jdbc;

import kz.iitu.finalexam.model.user.CustomerProfile;
import kz.iitu.finalexam.model.user.EmployeeProfile;
import kz.iitu.finalexam.model.user.HashedPassword;
import kz.iitu.finalexam.model.user.Position;
import kz.iitu.finalexam.model.user.Role;
import kz.iitu.finalexam.model.user.User;
import kz.iitu.finalexam.repository.UserRepository;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Пользователи в таблице {@code users}. Поля профиля клиента и сотрудника — в той же строке
 * (у «чужого» профиля они NULL).
 */
public class JdbcUserRepository extends AbstractJdbcRepository implements UserRepository {

    private static final String COLUMNS = "id, full_name, login, password_hash, password_salt, role, active, "
            + "created_at, balance, bonus_points, drinks_purchased, vip, staff_position, completed_orders";

    private static final String SELECT = "SELECT " + COLUMNS + " FROM users";

    /** Роль и дата создания после вставки не меняются. */
    private static final String UPSERT = "INSERT INTO users (" + COLUMNS + ") "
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
        return queryOne(SELECT + " WHERE id = ?", s -> s.setObject(1, id), JdbcUserRepository::mapRow);
    }

    @Override
    public List<User> findAll() {
        return query(SELECT + " ORDER BY created_at, login", StatementBinder.NONE, JdbcUserRepository::mapRow);
    }

    @Override
    public void save(User user) {
        update(UPSERT, s -> bind(s, user));
    }

    @Override
    public void deleteById(UUID id) {
        update("DELETE FROM users WHERE id = ?", s -> s.setObject(1, id));
    }

    @Override
    public Optional<User> findByLogin(String login) {
        return queryOne(SELECT + " WHERE lower(login) = lower(?)", s -> s.setString(1, login),
                JdbcUserRepository::mapRow);
    }

    @Override
    public boolean existsByLogin(String login) {
        return exists("SELECT EXISTS (SELECT 1 FROM users WHERE lower(login) = lower(?))",
                s -> s.setString(1, login));
    }

    @Override
    public List<User> findByRole(Role role) {
        return query(SELECT + " WHERE role = ? ORDER BY created_at, login", s -> s.setString(1, role.name()),
                JdbcUserRepository::mapRow);
    }

    @Override
    public boolean existsByRole(Role role) {
        return exists("SELECT EXISTS (SELECT 1 FROM users WHERE role = ?)", s -> s.setString(1, role.name()));
    }

    @Override
    public long count() {
        return queryOne("SELECT count(*) FROM users", StatementBinder.NONE, row -> row.getLong(1)).orElse(0L);
    }

    private static void bind(PreparedStatement s, User user) throws SQLException {
        // У пользователя заполнен только один профиль; столбцы другого профиля записываем как NULL
        CustomerProfile customer = user.getCustomerProfile();
        EmployeeProfile employee = user.getEmployeeProfile();

        s.setObject(1, user.getId());
        s.setString(2, user.getFullName());
        s.setString(3, user.getLogin());
        s.setString(4, user.getPassword().getHash());
        s.setString(5, user.getPassword().getSalt());
        s.setString(6, user.getRole().name());
        s.setBoolean(7, user.isActive());
        setInstant(s, 8, user.getCreatedAt());
        s.setBigDecimal(9, customer == null ? null : customer.getBalance());
        setNullableInt(s, 10, customer == null ? null : customer.getBonusPoints());
        setNullableInt(s, 11, customer == null ? null : customer.getDrinksPurchased());
        setNullableBoolean(s, 12, customer == null ? null : customer.isVip());
        s.setString(13, employee == null ? null : employee.getPosition().name());
        setNullableInt(s, 14, employee == null ? null : employee.getCompletedOrders());
    }

    private static User mapRow(ResultSet row) throws SQLException {
        Role role = Role.valueOf(row.getString("role"));
        CustomerProfile customer = role.isCustomer()
                ? new CustomerProfile(row.getBigDecimal("balance"), row.getInt("bonus_points"),
                        row.getInt("drinks_purchased"), row.getBoolean("vip"))
                : null;
        EmployeeProfile employee = role.isCustomer()
                ? null
                : new EmployeeProfile(Position.valueOf(row.getString("staff_position")),
                        row.getInt("completed_orders"));
        return new User(
                row.getObject("id", UUID.class),
                row.getString("full_name"),
                row.getString("login"),
                new HashedPassword(row.getString("password_hash"), row.getString("password_salt")),
                role,
                row.getBoolean("active"),
                getInstant(row, "created_at"),
                customer,
                employee);
    }
}
