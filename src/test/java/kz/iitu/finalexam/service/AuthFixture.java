package kz.iitu.finalexam.service;

import kz.iitu.finalexam.model.user.InviteCode;
import kz.iitu.finalexam.model.user.Role;
import kz.iitu.finalexam.model.user.Session;
import kz.iitu.finalexam.model.user.User;
import kz.iitu.finalexam.repository.json.JsonInviteCodeRepository;
import kz.iitu.finalexam.repository.json.JsonTransactionRunner;
import kz.iitu.finalexam.repository.json.JsonUserRepository;
import kz.iitu.finalexam.testsupport.MutableClock;

import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.util.Random;
import java.util.UUID;

/**
 * Сервисы входа, регистрации и администрирования на JSON-хранилище во временной папке
 * и на часах, которые тест двигает сам.
 */
final class AuthFixture {

    static final Instant START = Instant.parse("2026-11-20T10:00:00Z");
    static final String PASSWORD = "secret1";
    /** Настоящий PBKDF2: проверяем, что пароли действительно хэшируются. */
    static final PasswordHasher HASHER = new PasswordHasher();

    final MutableClock clock = new MutableClock(START);
    final JsonUserRepository users;
    final JsonInviteCodeRepository invites;
    final JsonTransactionRunner transactions = new JsonTransactionRunner();
    final AuthService auth;
    final RegistrationService registration;
    final UserAdminService admin;

    private int codeCounter;

    AuthFixture(Path dataDirectory) {
        users = new JsonUserRepository(dataDirectory);
        invites = new JsonInviteCodeRepository(dataDirectory);
        auth = new AuthService(users, HASHER, clock);
        registration = new RegistrationService(users, invites, transactions, HASHER, clock);
        admin = new UserAdminService(auth, users, invites, new InviteCodeGenerator(new Random(42)), clock);
    }

    static RegistrationForm form(String login) {
        return new RegistrationForm("Иван Петров", login, PASSWORD, PASSWORD);
    }

    /** Пользователь прямо в хранилище, минуя регистрацию. */
    User addUser(Role role, String login, String password) {
        User user;
        if (role.isCustomer()) {
            user = User.newCustomer("Тест " + login, login, HASHER.hash(password), clock.instant());
        } else {
            user = User.newStaff("Тест " + login, login, HASHER.hash(password), role, clock.instant());
        }
        users.save(user);
        return user;
    }

    /** Создать пользователя с ролью и войти им. */
    Session loginAs(Role role) {
        String login = role.name().toLowerCase() + "_" + users.count();
        addUser(role, login, PASSWORD);
        return auth.login(login, PASSWORD);
    }

    /** Код приглашения прямо в хранилище. */
    InviteCode issueCode(Role role, Duration validity) {
        codeCounter++;
        String code = String.format("TEST%04d", codeCounter);
        InviteCode inviteCode = InviteCode.issue(code, role, UUID.randomUUID(), clock.instant(), validity);
        invites.save(inviteCode);
        return inviteCode;
    }

    InviteCode issueCode(Role role) {
        return issueCode(role, InviteCode.DEFAULT_VALIDITY);
    }
}
