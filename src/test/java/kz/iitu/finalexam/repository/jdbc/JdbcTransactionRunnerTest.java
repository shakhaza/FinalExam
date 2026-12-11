package kz.iitu.finalexam.repository.jdbc;

import kz.iitu.finalexam.model.user.HashedPassword;
import kz.iitu.finalexam.model.user.User;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@Tag("db")
class JdbcTransactionRunnerTest {

    private static final Instant T0 = Instant.parse("2026-11-20T10:00:00Z");
    private static final HashedPassword PASSWORD = new HashedPassword("aGFzaA==", "c2FsdA==");

    private static TestDatabase db;
    private static JdbcUserRepository users;

    @BeforeAll
    static void createSchema() {
        db = TestDatabase.createTemporary();
        users = new JdbcUserRepository(db.jdbc);
    }

    @AfterAll
    static void dropSchema() {
        if (db != null) {
            db.close();
        }
    }

    @BeforeEach
    void clean() {
        db.clearTables();
    }

    @Test
    void commitsWhenWorkSucceeds() {
        db.jdbc.runInTransaction(() -> {
            users.save(User.newCustomer("Иван", "ivan", PASSWORD, T0));
            users.save(User.newCustomer("Анна", "anna", PASSWORD, T0));
        });

        assertEquals(2, users.count());
    }

    @Test
    void rollsBackEverythingWhenWorkFails() {
        assertThrows(IllegalStateException.class, () -> db.jdbc.runInTransaction(() -> {
            users.save(User.newCustomer("Иван", "ivan", PASSWORD, T0));
            throw new IllegalStateException("сбой посреди транзакции");
        }));

        assertEquals(0, users.count());
    }

    @Test
    void nestedCallJoinsOuterTransaction() {
        assertThrows(IllegalStateException.class, () -> db.jdbc.runInTransaction(() -> {
            db.jdbc.runInTransaction(() -> users.save(User.newCustomer("Иван", "ivan", PASSWORD, T0)));
            throw new IllegalStateException("внешняя транзакция упала");
        }));

        assertEquals(0, users.count());
    }

    @Test
    void outsideTransactionEachStatementCommits() {
        users.save(User.newCustomer("Иван", "ivan", PASSWORD, T0));

        assertEquals(1, users.count());
    }
}
