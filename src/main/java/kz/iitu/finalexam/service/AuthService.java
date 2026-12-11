package kz.iitu.finalexam.service;

import kz.iitu.finalexam.model.user.HashedPassword;
import kz.iitu.finalexam.model.user.Permission;
import kz.iitu.finalexam.model.user.Session;
import kz.iitu.finalexam.model.user.User;
import kz.iitu.finalexam.repository.UserRepository;

import java.time.Clock;
import java.util.Optional;

/**
 * Вход и выход, текущая сессия, смена пароля и проверка прав.
 * Права проверяются здесь, в сервисе, а не только скрытием кнопок в интерфейсе.
 */
public class AuthService {

    private final UserRepository users;
    private final PasswordHasher passwordHasher;
    private final Clock clock;
    private final LoginAttemptTracker loginAttempts;
    private final RegistrationValidator validator = new RegistrationValidator();
    /** Хэш-«пустышка»: проверяется при несуществующем логине, чтобы время ответа не выдавало, есть ли логин. */
    private final HashedPassword dummyPassword;

    private Session session;

    public AuthService(UserRepository users, PasswordHasher passwordHasher, Clock clock) {
        this.users = users;
        this.passwordHasher = passwordHasher;
        this.clock = clock;
        this.loginAttempts = new LoginAttemptTracker(clock);
        this.dummyPassword = passwordHasher.hash("dummy-password-1");
    }

    public Session login(String login, String password) {
        String key = login == null ? "" : login.strip();
        if (key.isEmpty() || password == null || password.isEmpty()) {
            throw new AuthenticationException("Введите логин и пароль");
        }
        if (loginAttempts.isLocked(key)) {
            throw new LoginLockedException(loginAttempts.remainingLock(key));
        }

        Optional<User> found = users.findByLogin(key);
        HashedPassword stored = found.isPresent() ? found.get().getPassword() : dummyPassword;
        boolean passwordMatches = passwordHasher.matches(password, stored);
        if (found.isEmpty() || !passwordMatches) {
            throw wrongCredentials(key);
        }

        User user = found.get();
        if (!user.isActive()) {
            throw new AuthenticationException("Учётная запись заблокирована администратором");
        }
        loginAttempts.recordSuccess(key);
        session = new Session(user, clock.instant());
        return session;
    }

    public void logout() {
        session = null;
    }

    public boolean isLoggedIn() {
        return session != null;
    }

    /** Текущая сессия; null, если никто не вошёл. */
    public Session getSession() {
        return session;
    }

    /** Текущий пользователь; если никто не вошёл — {@link AccessDeniedException}. */
    public User currentUser() {
        if (session == null) {
            throw new AccessDeniedException("Требуется вход в систему");
        }
        return session.getUser();
    }

    public void changePassword(String oldPassword, String newPassword) {
        User user = currentUser();
        if (!passwordHasher.matches(oldPassword, user.getPassword())) {
            throw ValidationException.of(FormField.OLD_PASSWORD, "Неверный текущий пароль");
        }
        ValidationException.throwIfAny(validator.validatePassword(FormField.NEW_PASSWORD, newPassword));
        if (newPassword.equals(oldPassword)) {
            throw ValidationException.of(FormField.NEW_PASSWORD, "Новый пароль должен отличаться от текущего");
        }
        user.changePassword(passwordHasher.hash(newPassword));
        users.save(user);
    }

    /** Бросает {@link AccessDeniedException}, если никто не вошёл или у пользователя нет права. */
    public void requirePermission(Permission permission) {
        User user = currentUser();
        if (!user.has(permission)) {
            throw new AccessDeniedException("Недостаточно прав: нельзя " + permission.getDescription());
        }
    }

    /** Для интерфейса: показывать ли действие. Сервисы всё равно проверяют право сами. */
    public boolean hasPermission(Permission permission) {
        return session != null && session.getUser().has(permission);
    }

    /** Учесть неудачную попытку и вернуть ошибку: обычную или о блокировке входа. */
    private AuthenticationException wrongCredentials(String login) {
        int attemptsLeft = loginAttempts.recordFailure(login);
        if (attemptsLeft == 0) {
            return new LoginLockedException(LoginAttemptTracker.LOCK_DURATION);
        }
        return new AuthenticationException("Неверный логин или пароль. Осталось попыток: " + attemptsLeft);
    }
}
