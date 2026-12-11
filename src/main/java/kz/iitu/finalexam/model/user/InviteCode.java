package kz.iitu.finalexam.model.user;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

/**
 * Одноразовый код приглашения для регистрации сотрудника или администратора.
 * Роль нового пользователя берётся из кода, а не из выбора пользователя.
 */
public class InviteCode {

    public static final int LENGTH = 8;
    /** Срок действия по умолчанию. */
    public static final Duration DEFAULT_VALIDITY = Duration.ofDays(7);

    private final String code;
    private final Role role;
    private final UUID createdBy;
    private final Instant createdAt;
    private final Instant expiresAt;
    private UUID usedBy;
    private Instant usedAt;

    /** Полный конструктор — для чтения из хранилища. usedBy и usedAt равны null, пока код не использован. */
    public InviteCode(String code, Role role, UUID createdBy, Instant createdAt, Instant expiresAt,
                      UUID usedBy, Instant usedAt) {
        if (code == null || !code.matches("[A-Z0-9]{" + LENGTH + "}")) {
            throw new IllegalArgumentException("Код приглашения должен состоять из " + LENGTH
                    + " заглавных латинских букв и цифр");
        }
        if (role == null || !role.isInvitable()) {
            throw new IllegalArgumentException("Код приглашения можно выдать только сотруднику или администратору");
        }
        if (createdBy == null || createdAt == null || expiresAt == null) {
            throw new IllegalArgumentException("У кода должны быть автор, дата создания и срок действия");
        }
        if (!expiresAt.isAfter(createdAt)) {
            throw new IllegalArgumentException("Срок действия кода должен быть в будущем");
        }
        if ((usedBy == null) != (usedAt == null)) {
            throw new IllegalArgumentException("usedBy и usedAt задаются вместе");
        }
        this.code = code;
        this.role = role;
        this.createdBy = createdBy;
        this.createdAt = createdAt;
        this.expiresAt = expiresAt;
        this.usedBy = usedBy;
        this.usedAt = usedAt;
    }

    /** Выпустить новый код, действующий {@code validity} от текущего момента. */
    public static InviteCode issue(String code, Role role, UUID createdBy, Instant now, Duration validity) {
        if (validity == null || validity.isNegative() || validity.isZero()) {
            throw new IllegalArgumentException("Срок действия кода должен быть положительным");
        }
        return new InviteCode(code, role, createdBy, now, now.plus(validity), null, null);
    }

    /** Приводит введённый пользователем код к каноническому виду (без пробелов, заглавными). */
    public static String normalize(String rawCode) {
        if (rawCode == null) {
            return "";
        }
        return rawCode.strip().toUpperCase();
    }

    public InviteCodeStatus statusAt(Instant now) {
        if (isUsed()) {
            return InviteCodeStatus.USED;
        }
        if (now.isBefore(expiresAt)) {
            return InviteCodeStatus.VALID;
        }
        return InviteCodeStatus.EXPIRED;
    }

    /** Отметить код использованным. Повторное использование и просроченный код — ошибка. */
    public void markUsed(UUID userId, Instant now) {
        if (userId == null) {
            throw new IllegalArgumentException("Не указан пользователь");
        }
        InviteCodeStatus status = statusAt(now);
        if (status != InviteCodeStatus.VALID) {
            throw new IllegalStateException(status.getMessage());
        }
        this.usedBy = userId;
        this.usedAt = now;
    }

    public boolean isUsed() {
        return usedBy != null;
    }

    public String getCode() {
        return code;
    }

    public Role getRole() {
        return role;
    }

    public UUID getCreatedBy() {
        return createdBy;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }

    /** Кто зарегистрировался по коду; null, если код ещё не использован. */
    public UUID getUsedBy() {
        return usedBy;
    }

    /** Когда код использован; null, если ещё не использован. */
    public Instant getUsedAt() {
        return usedAt;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof InviteCode && code.equals(((InviteCode) other).code);
    }

    @Override
    public int hashCode() {
        return code.hashCode();
    }

    @Override
    public String toString() {
        return "InviteCode[" + code + ", " + role + "]";
    }
}
