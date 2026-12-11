package kz.iitu.finalexam.repository.jdbc;

import kz.iitu.finalexam.model.user.HashedPassword;
import kz.iitu.finalexam.model.user.InviteCode;
import kz.iitu.finalexam.model.user.Role;
import kz.iitu.finalexam.model.user.User;
import kz.iitu.finalexam.repository.DataAccessException;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Tag("db")
class JdbcInviteCodeRepositoryTest {

    private static final Instant T0 = Instant.parse("2026-11-20T10:00:00Z");
    private static final HashedPassword PASSWORD = new HashedPassword("aGFzaA==", "c2FsdA==");

    private static TestDatabase db;
    private static JdbcUserRepository users;
    private static JdbcInviteCodeRepository codes;

    private User admin;

    @BeforeAll
    static void createSchema() {
        db = TestDatabase.createTemporary();
        users = new JdbcUserRepository(db.jdbc);
        codes = new JdbcInviteCodeRepository(db.jdbc);
    }

    @AfterAll
    static void dropSchema() {
        if (db != null) {
            db.close();
        }
    }

    @BeforeEach
    void cleanAndCreateAdmin() {
        db.clearTables();
        admin = User.newStaff("Админ", "admin", PASSWORD, Role.ADMIN, T0);
        users.save(admin);
    }

    @Test
    void roundTrip() {
        InviteCode code = InviteCode.issue("ABCD2345", Role.ADMIN, admin.getId(), T0, Duration.ofDays(7));

        codes.save(code);
        InviteCode loaded = codes.findById("ABCD2345").orElseThrow();

        assertEquals("ABCD2345", loaded.getCode());
        assertEquals(Role.ADMIN, loaded.getRole());
        assertEquals(admin.getId(), loaded.getCreatedBy());
        assertEquals(T0, loaded.getCreatedAt());
        assertEquals(T0.plus(Duration.ofDays(7)), loaded.getExpiresAt());
        assertNull(loaded.getUsedBy());
    }

    @Test
    void usageIsSavedOnlyOnce() {
        User first = User.newStaff("Анна", "anna", PASSWORD, Role.EMPLOYEE, T0);
        User second = User.newStaff("Борис", "boris", PASSWORD, Role.EMPLOYEE, T0);
        users.save(first);
        users.save(second);
        codes.save(InviteCode.issue("ABCD2345", Role.EMPLOYEE, admin.getId(), T0, Duration.ofDays(7)));

        InviteCode forFirst = codes.findById("ABCD2345").orElseThrow();
        InviteCode forSecond = codes.findById("ABCD2345").orElseThrow(); // обе копии видят код неиспользованным
        forFirst.markUsed(first.getId(), T0.plusSeconds(10));
        forSecond.markUsed(second.getId(), T0.plusSeconds(11));

        assertTrue(codes.saveUsageIfUnused(forFirst));
        assertFalse(codes.saveUsageIfUnused(forSecond));
        assertEquals(first.getId(), codes.findById("ABCD2345").orElseThrow().getUsedBy());
    }

    @Test
    void findAllReturnsNewestFirst() {
        codes.save(InviteCode.issue("AAAA2222", Role.EMPLOYEE, admin.getId(), T0, Duration.ofDays(7)));
        codes.save(InviteCode.issue("BBBB3333", Role.EMPLOYEE, admin.getId(), T0.plusSeconds(5), Duration.ofDays(7)));

        assertEquals(List.of("BBBB3333", "AAAA2222"), codes.findAll().stream().map(InviteCode::getCode).toList());
    }

    @Test
    void creatorMustExist() {
        InviteCode orphan = InviteCode.issue("ABCD2345", Role.EMPLOYEE, UUID.randomUUID(), T0, Duration.ofDays(7));

        assertThrows(DataAccessException.class, () -> codes.save(orphan));
    }
}
