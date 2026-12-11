package kz.iitu.finalexam.service;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Считает неверные попытки входа по логину: после 5 подряд вход для этого логина
 * блокируется на 1 минуту. Успешный вход обнуляет счётчик.
 * Время берётся из {@link Clock}, чтобы тесты могли «перемотать» минуту без ожидания.
 */
public class LoginAttemptTracker {

    public static final int MAX_FAILED_ATTEMPTS = 5;
    public static final Duration LOCK_DURATION = Duration.ofMinutes(1);

    private final Clock clock;
    private final Map<String, Integer> failuresByLogin = new HashMap<>();
    private final Map<String, Instant> lockedUntilByLogin = new HashMap<>();

    public LoginAttemptTracker(Clock clock) {
        this.clock = clock;
    }

    /** Заблокирован ли вход для логина прямо сейчас. */
    public synchronized boolean isLocked(String login) {
        Instant lockedUntil = lockedUntilByLogin.get(key(login));
        return lockedUntil != null && clock.instant().isBefore(lockedUntil);
    }

    /** Сколько ещё длится блокировка; Duration.ZERO, если вход разрешён. */
    public synchronized Duration remainingLock(String login) {
        if (!isLocked(login)) {
            return Duration.ZERO;
        }
        return Duration.between(clock.instant(), lockedUntilByLogin.get(key(login)));
    }

    /**
     * Зафиксировать неверный пароль.
     *
     * @return сколько попыток осталось до блокировки; 0 — вход заблокирован
     */
    public synchronized int recordFailure(String login) {
        if (isLocked(login)) {
            return 0; // попытки во время блокировки её не продлевают
        }
        String key = key(login);
        if (lockedUntilByLogin.remove(key) != null) {
            failuresByLogin.remove(key); // блокировка истекла — считаем заново
        }
        int failures = failuresByLogin.getOrDefault(key, 0) + 1;
        failuresByLogin.put(key, failures);
        if (failures >= MAX_FAILED_ATTEMPTS) {
            lockedUntilByLogin.put(key, clock.instant().plus(LOCK_DURATION));
            return 0;
        }
        return MAX_FAILED_ATTEMPTS - failures;
    }

    public synchronized void recordSuccess(String login) {
        failuresByLogin.remove(key(login));
        lockedUntilByLogin.remove(key(login));
    }

    /** Логин без учёта регистра и пробелов по краям. */
    private static String key(String login) {
        return login.strip().toLowerCase(Locale.ROOT);
    }
}
