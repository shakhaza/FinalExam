package kz.iitu.finalexam.service;

import kz.iitu.finalexam.model.user.Role;
import kz.iitu.finalexam.model.user.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;

import static kz.iitu.finalexam.service.AuthFixture.PASSWORD;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class AccountBootstrapTest {

    @TempDir
    Path dataDirectory;
    private AuthFixture f;
    private AccountBootstrap bootstrap;

    @BeforeEach
    void createFixture() {
        f = new AuthFixture(dataDirectory);
        bootstrap = new AccountBootstrap(f.users, f.transactions, AuthFixture.HASHER, f.clock);
    }

    @Test
    void emptyDatabaseGetsAdminAndDemoAccounts() {
        List<String> created = bootstrap.run();

        assertEquals(List.of("admin", "barista", "client"), created);
        assertEquals(Role.ADMIN, f.auth.login("admin", "admin123").getUser().getRole());
        assertEquals(Role.EMPLOYEE, f.auth.login("barista", "barista123").getUser().getRole());
        assertEquals(Role.CUSTOMER, f.auth.login("client", "client123").getUser().getRole());
    }

    @Test
    void secondRunCreatesNothing() {
        bootstrap.run();

        List<String> second = bootstrap.run();

        assertEquals(List.of(), second);
        assertEquals(3, f.users.count());
    }

    @Test
    void existingAdminPreventsDefaultAdmin() {
        f.addUser(Role.ADMIN, "boss", PASSWORD);

        List<String> created = bootstrap.run();

        assertEquals(List.of(), created);
        assertFalse(f.users.existsByLogin("admin"));
        assertFalse(f.users.existsByLogin("client")); // база не пустая — демо-аккаунты не нужны
    }

    @Test
    void missingAdminIsRecreatedWithoutDemoAccounts() {
        f.addUser(Role.CUSTOMER, "ivan", PASSWORD);

        List<String> created = bootstrap.run();

        assertEquals(List.of("admin"), created);
        assertEquals(2, f.users.count());
    }

    @Test
    void adminLoginTakenByAnotherUserIsNotOverwritten() {
        User customer = f.addUser(Role.CUSTOMER, "admin", PASSWORD);

        List<String> created = bootstrap.run();

        assertEquals(List.of(), created);
        assertEquals(Role.CUSTOMER, f.users.findByLogin("admin").orElseThrow().getRole());
        assertEquals(customer, f.users.findByLogin("admin").orElseThrow());
    }
}
