package kz.iitu.finalexam.service;

import kz.iitu.finalexam.testsupport.MutableClock;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LoginAttemptTrackerTest {

    private final MutableClock clock = new MutableClock(Instant.parse("2026-11-20T10:00:00Z"));
    private final LoginAttemptTracker tracker = new LoginAttemptTracker(clock);

    @Test
    void notLockedInitially() {
        assertFalse(tracker.isLocked("ivan"));
        assertEquals(Duration.ZERO, tracker.remainingLock("ivan"));
    }

    @Test
    void fourFailuresCountDownWithoutLocking() {
        assertEquals(4, tracker.recordFailure("ivan"));
        assertEquals(3, tracker.recordFailure("ivan"));
        assertEquals(2, tracker.recordFailure("ivan"));
        assertEquals(1, tracker.recordFailure("ivan"));
        assertFalse(tracker.isLocked("ivan"));
    }

    @Test
    void fifthFailureLocksForOneMinute() {
        failTimes("ivan", 4);

        assertEquals(0, tracker.recordFailure("ivan"));
        assertEquals((Duration.ofMinutes(1)), tracker.remainingLock("ivan"));
    }

    @Test
    void lockEndsExactlyAfterOneMinute() {
        failTimes("ivan", 5);

        clock.advance(Duration.ofSeconds(59));
        assertEquals((Duration.ofSeconds(1)), tracker.remainingLock("ivan"));

        clock.advance(Duration.ofSeconds(1));
        assertFalse(tracker.isLocked("ivan"));
    }

    @Test
    void countingRestartsAfterLockExpires() {
        failTimes("ivan", 5);
        clock.advance(Duration.ofMinutes(1));

        assertEquals(4, tracker.recordFailure("ivan"));
    }

    @Test
    void failuresDuringLockDoNotExtendIt() {
        failTimes("ivan", 5);
        clock.advance(Duration.ofSeconds(40));

        assertEquals(0, tracker.recordFailure("ivan"));
        assertEquals((Duration.ofSeconds(20)), tracker.remainingLock("ivan"));
    }

    @Test
    void successResetsCounter() {
        failTimes("ivan", 4);
        tracker.recordSuccess("ivan");

        assertEquals(4, tracker.recordFailure("ivan"));
    }

    @Test
    void loginKeyIgnoresCaseAndSpaces() {
        failTimes("Ivan", 4);
        tracker.recordFailure(" IVAN ");

        assertTrue(tracker.isLocked("ivan"));
        assertFalse(tracker.isLocked("anna"));
    }

    private void failTimes(String login, int times) {
        for (int i = 0; i < times; i++) {
            tracker.recordFailure(login);
        }
    }
}
