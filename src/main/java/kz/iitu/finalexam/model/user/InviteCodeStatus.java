package kz.iitu.finalexam.model.user;

/**
 * Состояние кода приглашения на конкретный момент времени.
 */
public enum InviteCodeStatus {
    VALID("Код действителен"),
    USED("Код приглашения уже использован"),
    EXPIRED("Срок действия кода приглашения истёк");

    private final String message;

    InviteCodeStatus(String message) {
        this.message = message;
    }

    /** Сообщение для пользователя. */
    public String getMessage() {
        return message;
    }

    public boolean isUsable() {
        return this == VALID;
    }
}
