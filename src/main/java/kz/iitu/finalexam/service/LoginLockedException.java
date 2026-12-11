package kz.iitu.finalexam.service;

import java.time.Duration;

/**
 * Вход для логина временно заблокирован после серии неверных паролей.
 */
public class LoginLockedException extends AuthenticationException {

    private final Duration retryAfter;

    public LoginLockedException(Duration retryAfter) {
        super("Слишком много неудачных попыток входа. Попробуйте снова через "
                + secondsRoundedUp(retryAfter) + " с");
        this.retryAfter = retryAfter;
    }

    /** Сколько осталось ждать до разблокировки. */
    public Duration getRetryAfter() {
        return retryAfter;
    }

    private static long secondsRoundedUp(Duration duration) {
        long seconds = duration.getSeconds();
        return duration.getNano() > 0 ? seconds + 1 : seconds;
    }
}
