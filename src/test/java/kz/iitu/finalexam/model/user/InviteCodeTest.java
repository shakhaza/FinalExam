package kz.iitu.finalexam.model.user;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InviteCodeTest {

    private static final Instant NOW = Instant.parse("2026-11-20T10:00:00Z");
    private static final UUID ADMIN_ID = UUID.randomUUID();

    private static InviteCode issue() {
        return InviteCode.issue("ABCD2345", Role.EMPLOYEE, ADMIN_ID, NOW, InviteCode.DEFAULT_VALIDITY);
    }

    @Test
    void defaultValidityIsSevenDays() {
        assertEquals(NOW.plus(Duration.ofDays(7)), issue().getExpiresAt());
    }

    @Test
    void validUntilExpiryMoment() {
        InviteCode code = issue();
        Instant expiry = code.getExpiresAt();

        assertEquals(InviteCodeStatus.VALID, code.statusAt(NOW));
        assertEquals(InviteCodeStatus.VALID, code.statusAt(expiry.minusMillis(1)));
        assertEquals(InviteCodeStatus.EXPIRED, code.statusAt(expiry));
        assertEquals(InviteCodeStatus.EXPIRED, code.statusAt(expiry.plusSeconds(1)));
    }

    @Test
    void markUsedRemembersUserAndTime() {
        InviteCode code = issue();
        UUID userId = UUID.randomUUID();

        code.markUsed(userId, NOW.plusSeconds(60));

        assertEquals(userId, code.getUsedBy());
        assertEquals(NOW.plusSeconds(60), code.getUsedAt());
        assertTrue(code.isUsed());
        assertEquals(InviteCodeStatus.USED, code.statusAt(NOW.plusSeconds(61)));
    }

    @Test
    void newCodeIsNotUsed() {
        InviteCode code = issue();
        assertFalse(code.isUsed());
        assertNull(code.getUsedBy());
        assertNull(code.getUsedAt());
    }

    @Test
    void codeIsSingleUse() {
        InviteCode code = issue();
        code.markUsed(UUID.randomUUID(), NOW);

        IllegalStateException error = assertThrows(IllegalStateException.class,
                () -> code.markUsed(UUID.randomUUID(), NOW));
        assertEquals(InviteCodeStatus.USED.getMessage(), error.getMessage());
    }

    @Test
    void expiredCodeCannotBeUsed() {
        InviteCode code = issue();
        assertThrows(IllegalStateException.class,
                () -> code.markUsed(UUID.randomUUID(), code.getExpiresAt().plusSeconds(1)));
    }

    @Test
    void cannotBeIssuedForCustomer() {
        assertThrows(IllegalArgumentException.class,
                () -> InviteCode.issue("ABCD2345", Role.CUSTOMER, ADMIN_ID, NOW, InviteCode.DEFAULT_VALIDITY));
    }

    @Test
    void validityMustBePositive() {
        assertThrows(IllegalArgumentException.class,
                () -> InviteCode.issue("ABCD2345", Role.ADMIN, ADMIN_ID, NOW, Duration.ZERO));
        assertThrows(IllegalArgumentException.class,
                () -> InviteCode.issue("ABCD2345", Role.ADMIN, ADMIN_ID, NOW, Duration.ofDays(-1)));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "ABC", "ABCDEFG", "ABCDEFGH1", "abcdefgh", "ABCD-EFG", "ABCD EFG"})
    void rejectsMalformedCode(String code) {
        assertThrows(IllegalArgumentException.class,
                () -> InviteCode.issue(code, Role.EMPLOYEE, ADMIN_ID, NOW, InviteCode.DEFAULT_VALIDITY));
    }

    @Test
    void normalizeTrimsAndUppercases() {
        assertEquals("ABCD2345", InviteCode.normalize("  abcd2345 "));
        assertEquals("", InviteCode.normalize(null));
    }
}
