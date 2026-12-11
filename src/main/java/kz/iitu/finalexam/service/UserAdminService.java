package kz.iitu.finalexam.service;

import kz.iitu.finalexam.model.user.InviteCode;
import kz.iitu.finalexam.model.user.Permission;
import kz.iitu.finalexam.model.user.Role;
import kz.iitu.finalexam.model.user.User;
import kz.iitu.finalexam.repository.InviteCodeRepository;
import kz.iitu.finalexam.repository.UserRepository;

import java.time.Clock;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Действия администратора: коды приглашения, список пользователей, блокировка и разблокировка.
 * Каждый метод сначала проверяет право текущего пользователя.
 */
public class UserAdminService {

    /** Самый длинный срок действия кода приглашения, который может задать администратор. */
    public static final Duration MAX_INVITE_VALIDITY = Duration.ofDays(30);

    private static final int MAX_CODE_GENERATION_ATTEMPTS = 10;

    private final AuthService auth;
    private final UserRepository users;
    private final InviteCodeRepository inviteCodes;
    private final InviteCodeGenerator codeGenerator;
    private final Clock clock;

    public UserAdminService(AuthService auth, UserRepository users, InviteCodeRepository inviteCodes,
                            InviteCodeGenerator codeGenerator, Clock clock) {
        this.auth = auth;
        this.users = users;
        this.inviteCodes = inviteCodes;
        this.codeGenerator = codeGenerator;
        this.clock = clock;
    }

    public InviteCode createInviteCode(Role role) {
        return createInviteCode(role, InviteCode.DEFAULT_VALIDITY);
    }

    public InviteCode createInviteCode(Role role, Duration validity) {
        auth.requirePermission(Permission.CREATE_INVITE_CODES);
        List<ValidationError> errors = new ArrayList<>();
        if (role == null || !role.isInvitable()) {
            errors.add(new ValidationError(FormField.ROLE,
                    "Код приглашения выдаётся только сотруднику или администратору"));
        }
        if (validity == null || validity.isNegative() || validity.isZero()
                || validity.compareTo(MAX_INVITE_VALIDITY) > 0) {
            errors.add(new ValidationError(FormField.VALIDITY,
                    "Срок действия кода — больше нуля и не дольше " + MAX_INVITE_VALIDITY.toDays() + " дней"));
        }
        ValidationException.throwIfAny(errors);

        UUID creatorId = auth.currentUser().getId();
        InviteCode invite = InviteCode.issue(generateUniqueCode(), role, creatorId, clock.instant(), validity);
        inviteCodes.save(invite);
        return invite;
    }

    public List<InviteCode> listInviteCodes() {
        auth.requirePermission(Permission.CREATE_INVITE_CODES);
        return inviteCodes.findAll();
    }

    public List<User> listUsers() {
        auth.requirePermission(Permission.MANAGE_USERS);
        return users.findAll();
    }

    public List<User> listUsers(Role role) {
        auth.requirePermission(Permission.MANAGE_USERS);
        return users.findByRole(role);
    }

    public void blockUser(UUID userId) {
        setUserActive(userId, false);
    }

    public void unblockUser(UUID userId) {
        setUserActive(userId, true);
    }

    private void setUserActive(UUID userId, boolean active) {
        auth.requirePermission(Permission.MANAGE_USERS);
        if (auth.currentUser().getId().equals(userId)) {
            throw ValidationException.of(FormField.USER, "Нельзя изменить статус своей учётной записи");
        }
        Optional<User> found = users.findById(userId);
        if (found.isEmpty()) {
            throw ValidationException.of(FormField.USER, "Пользователь не найден");
        }
        User user = found.get();
        user.setActive(active);
        users.save(user);
    }

    /** Случайный код может совпасть с уже выданным — тогда пробуем ещё раз. */
    private String generateUniqueCode() {
        for (int attempt = 0; attempt < MAX_CODE_GENERATION_ATTEMPTS; attempt++) {
            String code = codeGenerator.next();
            if (inviteCodes.findById(code).isEmpty()) {
                return code;
            }
        }
        throw new IllegalStateException("Не удалось сгенерировать уникальный код приглашения");
    }
}
