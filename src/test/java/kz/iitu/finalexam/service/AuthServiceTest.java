package kz.iitu.finalexam.service;

import kz.iitu.finalexam.model.user.HashedPassword;
import kz.iitu.finalexam.model.user.Role;
import kz.iitu.finalexam.model.user.Session;
import kz.iitu.finalexam.model.user.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.Duration;
import java.util.List;

import static kz.iitu.finalexam.service.AuthFixture.PASSWORD;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AuthServiceTest {

    @TempDir
    Path dataDirectory;
    private AuthFixture f;
    private User ivan;

    @BeforeEach
    void createUser() {
        f = new AuthFixture(dataDirectory);
        ivan = f.addUser(Role.CUSTOMER, "Ivan", PASSWORD);
    }

    // ---------------------------------------------------------------- вход

    @Test
    void successfulLoginOpensSession() {
        Session session = f.auth.login("ivan", PASSWORD);

        assertEquals(ivan, session.getUser());
        assertEquals(AuthFixture.START, session.getLoginTime());
        assertEquals(session, f.auth.getSession());
        assertEquals(ivan, f.auth.currentUser());
    }

    @Test
    void loginIgnoresCaseAndSurroundingSpaces() {
        assertEquals(ivan, f.auth.login("  IVAN ", PASSWORD).getUser());
    }

    @Test
    void wrongPasswordIsRejectedWithoutSession() {
        AuthenticationException error = assertThrows(AuthenticationException.class,
                () -> f.auth.login("ivan", "wrong1"));

        assertEquals("Неверный логин или пароль. Осталось попыток: 4", error.getMessage());
        assertFalse(f.auth.isLoggedIn());
    }

    @Test
    void unknownLoginGetsTheSameMessage() {
        AuthenticationException error = assertThrows(AuthenticationException.class,
                () -> f.auth.login("nobody", PASSWORD));

        assertEquals("Неверный логин или пароль. Осталось попыток: 4", error.getMessage());
    }

    @Test
    void emptyCredentialsAreRejected() {
        assertThrows(AuthenticationException.class, () -> f.auth.login("", PASSWORD));
        assertThrows(AuthenticationException.class, () -> f.auth.login("ivan", ""));
        assertThrows(AuthenticationException.class, () -> f.auth.login(null, null));
    }

    // ---------------------------------------------------------------- блокировка после 5 попыток

    @Test
    void fiveWrongPasswordsLockLoginEvenForCorrectPassword() {
        for (int i = 0; i < 4; i++) {
            AuthenticationException error = assertThrows(AuthenticationException.class,
                    () -> f.auth.login("ivan", "wrong1"));
            assertFalse(error instanceof LoginLockedException);
        }
        LoginLockedException fifth = assertThrows(LoginLockedException.class, () -> f.auth.login("ivan", "wrong1"));
        assertEquals(Duration.ofMinutes(1), fifth.getRetryAfter());

        f.clock.advance(Duration.ofSeconds(30));
        LoginLockedException locked = assertThrows(LoginLockedException.class, () -> f.auth.login("ivan", PASSWORD));
        assertEquals(Duration.ofSeconds(30), locked.getRetryAfter());
        assertTrue(locked.getMessage().contains("30 с"));
        assertFalse(f.auth.isLoggedIn());
    }

    @Test
    void lockLiftsAfterOneMinute() {
        for (int i = 0; i < 5; i++) {
            assertThrows(AuthenticationException.class, () -> f.auth.login("ivan", "wrong1"));
        }
        f.clock.advance(Duration.ofMinutes(1));

        assertEquals(ivan, f.auth.login("ivan", PASSWORD).getUser());
    }

    @Test
    void successfulLoginResetsFailureCounter() {
        for (int i = 0; i < 4; i++) {
            assertThrows(AuthenticationException.class, () -> f.auth.login("ivan", "wrong1"));
        }
        f.auth.login("ivan", PASSWORD);

        AuthenticationException error = assertThrows(AuthenticationException.class,
                () -> f.auth.login("ivan", "wrong1"));
        assertEquals("Неверный логин или пароль. Осталось попыток: 4", error.getMessage());
    }

    @Test
    void lockIsPerLogin() {
        f.addUser(Role.CUSTOMER, "anna", PASSWORD);
        for (int i = 0; i < 5; i++) {
            assertThrows(AuthenticationException.class, () -> f.auth.login("ivan", "wrong1"));
        }

        assertEquals("anna", f.auth.login("anna", PASSWORD).getUser().getLogin());
    }

    // ---------------------------------------------------------------- блокировка администратором, выход

    @Test
    void blockedUserCannotLogIn() {
        User stored = f.users.findById(ivan.getId()).orElseThrow();
        stored.setActive(false);
        f.users.save(stored);

        AuthenticationException error = assertThrows(AuthenticationException.class,
                () -> f.auth.login("ivan", PASSWORD));

        assertEquals("Учётная запись заблокирована администратором", error.getMessage());
        assertFalse(f.auth.isLoggedIn());
    }

    @Test
    void logoutClearsSession() {
        f.auth.login("ivan", PASSWORD);

        f.auth.logout();

        assertFalse(f.auth.isLoggedIn());
        assertThrows(AccessDeniedException.class, f.auth::currentUser);
    }

    // ---------------------------------------------------------------- смена пароля

    @Test
    void changePasswordReplacesHashInStorage() {
        f.auth.login("ivan", PASSWORD);
        HashedPassword before = f.users.findById(ivan.getId()).orElseThrow().getPassword();

        f.auth.changePassword(PASSWORD, "newSecret2");

        HashedPassword after = f.users.findById(ivan.getId()).orElseThrow().getPassword();
        assertNotEquals(before, after);
        f.auth.logout();
        assertThrows(AuthenticationException.class, () -> f.auth.login("ivan", PASSWORD));
        assertEquals(ivan, f.auth.login("ivan", "newSecret2").getUser());
    }

    @Test
    void changePasswordChecksOldPassword() {
        f.auth.login("ivan", PASSWORD);

        ValidationException error = assertThrows(ValidationException.class,
                () -> f.auth.changePassword("wrong1", "newSecret2"));

        assertEquals(List.of("Неверный текущий пароль"), error.messagesFor(FormField.OLD_PASSWORD));
    }

    @Test
    void changePasswordValidatesNewPassword() {
        f.auth.login("ivan", PASSWORD);

        ValidationException weak = assertThrows(ValidationException.class,
                () -> f.auth.changePassword(PASSWORD, "abcdef"));
        ValidationException same = assertThrows(ValidationException.class,
                () -> f.auth.changePassword(PASSWORD, PASSWORD));

        assertFalse(weak.messagesFor(FormField.NEW_PASSWORD).isEmpty());
        assertEquals(List.of("Новый пароль должен отличаться от текущего"), same.messagesFor(FormField.NEW_PASSWORD));
    }

    @Test
    void changePasswordRequiresLogin() {
        AccessDeniedException error = assertThrows(AccessDeniedException.class,
                () -> f.auth.changePassword(PASSWORD, "newSecret2"));
        assertEquals("Требуется вход в систему", error.getMessage());
    }
}
