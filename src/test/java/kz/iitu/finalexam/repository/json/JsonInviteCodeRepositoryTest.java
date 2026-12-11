package kz.iitu.finalexam.repository.json;

import kz.iitu.finalexam.model.user.InviteCode;
import kz.iitu.finalexam.model.user.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JsonInviteCodeRepositoryTest {

    private static final Instant T0 = Instant.parse("2026-11-20T10:00:00Z");
    private static final UUID ADMIN_ID = UUID.randomUUID();

    @TempDir
    Path dataDirectory;
    private JsonInviteCodeRepository codes;

    @BeforeEach
    void createRepository() {
        codes = new JsonInviteCodeRepository(dataDirectory);
    }

    private static InviteCode issue(String code, Instant createdAt) {
        return InviteCode.issue(code, Role.EMPLOYEE, ADMIN_ID, createdAt, InviteCode.DEFAULT_VALIDITY);
    }

    @Test
    void codeSurvivesRoundTripThroughFile() {
        codes.save(InviteCode.issue("ABCD2345", Role.ADMIN, ADMIN_ID, T0, Duration.ofDays(3)));

        InviteCode loaded = new JsonInviteCodeRepository(dataDirectory).findById("ABCD2345").orElseThrow();

        assertEquals(Role.ADMIN, loaded.getRole());
        assertEquals(ADMIN_ID, loaded.getCreatedBy());
        assertEquals(T0, loaded.getCreatedAt());
        assertEquals(T0.plus(Duration.ofDays(3)), loaded.getExpiresAt());
        assertNull(loaded.getUsedBy());
        assertNull(loaded.getUsedAt());
    }

    @Test
    void newestCodesComeFirst() {
        codes.save(issue("AAAA2222", T0));
        codes.save(issue("BBBB3333", T0.plusSeconds(60)));

        List<InviteCode> all = codes.findAll();

        assertEquals("BBBB3333", all.get(0).getCode());
        assertEquals("AAAA2222", all.get(1).getCode());
    }

    @Test
    void usageIsSavedOnlyOnce() {
        codes.save(issue("ABCD2345", T0));
        UUID first = UUID.randomUUID();
        InviteCode forFirst = codes.findById("ABCD2345").orElseThrow();
        InviteCode forSecond = codes.findById("ABCD2345").orElseThrow(); // обе копии видят код свободным
        forFirst.markUsed(first, T0.plusSeconds(1));
        forSecond.markUsed(UUID.randomUUID(), T0.plusSeconds(2));

        assertTrue(codes.saveUsageIfUnused(forFirst));
        assertFalse(codes.saveUsageIfUnused(forSecond));

        InviteCode stored = codes.findById("ABCD2345").orElseThrow();
        assertEquals(first, stored.getUsedBy());
        assertEquals(T0.plusSeconds(1), stored.getUsedAt());
    }

    @Test
    void unknownCodeUsageIsNotSaved() {
        InviteCode notStored = issue("ZZZZ9999", T0);
        notStored.markUsed(UUID.randomUUID(), T0);

        assertFalse(codes.saveUsageIfUnused(notStored));
        assertTrue(codes.findAll().isEmpty());
    }

    @Test
    void deleteRemovesCode() {
        codes.save(issue("ABCD2345", T0));

        codes.deleteById("ABCD2345");

        assertTrue(codes.findById("ABCD2345").isEmpty());
    }

    @Test
    void transactionRunnerJustRunsTheWork() {
        JsonTransactionRunner transactions = new JsonTransactionRunner();
        transactions.runInTransaction(() -> codes.save(issue("ABCD2345", T0)));

        assertTrue(codes.findById("ABCD2345").isPresent());
        assertThrows(IllegalStateException.class, () -> transactions.runInTransaction(() -> {
            throw new IllegalStateException("сбой");
        }));
    }
}
