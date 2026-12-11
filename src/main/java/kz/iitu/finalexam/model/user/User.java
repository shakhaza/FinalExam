package kz.iitu.finalexam.model.user;

import java.time.Instant;
import java.util.UUID;

/**
 * Пользователь системы. У клиента есть {@link CustomerProfile}, у сотрудника и администратора —
 * {@link EmployeeProfile}; второй профиль равен null. Какой профиль нужен, говорит роль.
 */
public class User {

    private final UUID id;
    private final String fullName;
    private final String login;
    private HashedPassword password;
    private final Role role;
    private boolean active;
    private final Instant createdAt;
    private final CustomerProfile customerProfile;
    private final EmployeeProfile employeeProfile;

    /**
     * Полный конструктор — для чтения пользователя из хранилища.
     * Новых пользователей удобнее создавать через {@link #newCustomer} и {@link #newStaff}.
     */
    public User(UUID id, String fullName, String login, HashedPassword password, Role role, boolean active,
                Instant createdAt, CustomerProfile customerProfile, EmployeeProfile employeeProfile) {
        if (id == null || password == null || role == null || createdAt == null) {
            throw new IllegalArgumentException("У пользователя должны быть id, пароль, роль и дата создания");
        }
        if (isBlank(fullName) || isBlank(login)) {
            throw new IllegalArgumentException("Имя и логин пользователя не могут быть пустыми");
        }
        boolean hasRightProfile = role.isCustomer()
                ? customerProfile != null && employeeProfile == null
                : customerProfile == null && employeeProfile != null;
        if (!hasRightProfile) {
            throw new IllegalArgumentException("Профиль пользователя не соответствует роли " + role);
        }
        this.id = id;
        this.fullName = fullName;
        this.login = login;
        this.password = password;
        this.role = role;
        this.active = active;
        this.createdAt = createdAt;
        this.customerProfile = customerProfile;
        this.employeeProfile = employeeProfile;
    }

    /** Новый клиент с приветственными бонусами и стартовым балансом. */
    public static User newCustomer(String fullName, String login, HashedPassword password, Instant now) {
        return new User(UUID.randomUUID(), fullName, login, password, Role.CUSTOMER, true, now,
                CustomerProfile.newCustomer(), null);
    }

    /** Новый сотрудник или администратор; должность берётся из роли. */
    public static User newStaff(String fullName, String login, HashedPassword password, Role role, Instant now) {
        if (role.isCustomer()) {
            throw new IllegalArgumentException("Роль " + role + " не относится к персоналу");
        }
        EmployeeProfile profile = EmployeeProfile.newEmployee(role.getDefaultPosition());
        return new User(UUID.randomUUID(), fullName, login, password, role, true, now, null, profile);
    }

    public void changePassword(HashedPassword newPassword) {
        if (newPassword == null) {
            throw new IllegalArgumentException("Новый пароль не задан");
        }
        this.password = newPassword;
    }

    /** Заблокировать или разблокировать: заблокированный пользователь не может войти. */
    public void setActive(boolean active) {
        this.active = active;
    }

    public boolean has(Permission permission) {
        return role.has(permission);
    }

    public UUID getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public String getLogin() {
        return login;
    }

    public HashedPassword getPassword() {
        return password;
    }

    public Role getRole() {
        return role;
    }

    public boolean isActive() {
        return active;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    /** Профиль клиента; у сотрудника — null. */
    public CustomerProfile getCustomerProfile() {
        return customerProfile;
    }

    /** Профиль сотрудника; у клиента — null. */
    public EmployeeProfile getEmployeeProfile() {
        return employeeProfile;
    }

    /** Два объекта — один и тот же пользователь, если совпадает id. */
    @Override
    public boolean equals(Object other) {
        return other instanceof User && id.equals(((User) other).id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public String toString() {
        return "User[" + login + ", " + role + (active ? "" : ", заблокирован") + "]";
    }

    private static boolean isBlank(String text) {
        return text == null || text.isBlank();
    }
}
