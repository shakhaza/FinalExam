package kz.iitu.finalexam.repository.jdbc;

import kz.iitu.finalexam.model.user.CustomerProfile;
import kz.iitu.finalexam.model.user.EmployeeProfile;
import kz.iitu.finalexam.model.user.HashedPassword;
import kz.iitu.finalexam.model.user.Position;
import kz.iitu.finalexam.model.user.Role;
import kz.iitu.finalexam.model.user.User;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;

import static kz.iitu.finalexam.repository.jdbc.JdbcValues.getInstant;
import static kz.iitu.finalexam.repository.jdbc.JdbcValues.setNullableBoolean;
import static kz.iitu.finalexam.repository.jdbc.JdbcValues.setNullableInt;
import static kz.iitu.finalexam.repository.jdbc.JdbcValues.toTimestamp;

/**
 * Перевод пользователя в строку таблицы users и обратно. Поля профиля клиента и сотрудника лежат
 * в той же строке; у «чужого» профиля они NULL.
 */
final class UserRows {

    /** Столбцы в том же порядке, что и параметры в {@link #bind}. */
    static final String COLUMNS = "id, full_name, login, password_hash, password_salt, role, active, "
            + "created_at, balance, bonus_points, drinks_purchased, vip, staff_position, completed_orders";

    private UserRows() {
    }

    static void bind(PreparedStatement statement, User user) throws SQLException {
        CustomerProfile customer = user.getCustomerProfile();
        EmployeeProfile employee = user.getEmployeeProfile();

        statement.setObject(1, user.getId());
        statement.setString(2, user.getFullName());
        statement.setString(3, user.getLogin());
        statement.setString(4, user.getPassword().getHash());
        statement.setString(5, user.getPassword().getSalt());
        statement.setString(6, user.getRole().name());
        statement.setBoolean(7, user.isActive());
        statement.setObject(8, toTimestamp(user.getCreatedAt()));
        statement.setBigDecimal(9, customer == null ? null : customer.getBalance());
        setNullableInt(statement, 10, customer == null ? null : customer.getBonusPoints());
        setNullableInt(statement, 11, customer == null ? null : customer.getDrinksPurchased());
        setNullableBoolean(statement, 12, customer == null ? null : customer.isVip());
        statement.setString(13, employee == null ? null : employee.getPosition().name());
        setNullableInt(statement, 14, employee == null ? null : employee.getCompletedOrders());
    }

    static User read(ResultSet row) throws SQLException {
        Role role = Role.valueOf(row.getString("role"));
        CustomerProfile customer = null;
        EmployeeProfile employee = null;
        if (role.isCustomer()) {
            customer = new CustomerProfile(row.getBigDecimal("balance"), row.getInt("bonus_points"),
                    row.getInt("drinks_purchased"), row.getBoolean("vip"));
        } else {
            employee = new EmployeeProfile(Position.valueOf(row.getString("staff_position")),
                    row.getInt("completed_orders"));
        }
        HashedPassword password = new HashedPassword(row.getString("password_hash"), row.getString("password_salt"));
        return new User(row.getObject("id", UUID.class), row.getString("full_name"), row.getString("login"),
                password, role, row.getBoolean("active"), getInstant(row, "created_at"), customer, employee);
    }
}
