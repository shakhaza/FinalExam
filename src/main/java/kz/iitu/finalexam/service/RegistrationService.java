package kz.iitu.finalexam.service;

import kz.iitu.finalexam.model.user.HashedPassword;
import kz.iitu.finalexam.model.user.InviteCode;
import kz.iitu.finalexam.model.user.InviteCodeStatus;
import kz.iitu.finalexam.model.user.User;
import kz.iitu.finalexam.repository.DuplicateKeyException;
import kz.iitu.finalexam.repository.InviteCodeRepository;
import kz.iitu.finalexam.repository.TransactionRunner;
import kz.iitu.finalexam.repository.UserRepository;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * Регистрация: клиент — сам, сотрудник и администратор — по одноразовому коду приглашения.
 */
public class RegistrationService {

    private final UserRepository users;
    private final InviteCodeRepository inviteCodes;
    private final TransactionRunner transactions;
    private final PasswordHasher passwordHasher;
    private final Clock clock;
    private final RegistrationValidator validator = new RegistrationValidator();

    public RegistrationService(UserRepository users, InviteCodeRepository inviteCodes,
                               TransactionRunner transactions, PasswordHasher passwordHasher, Clock clock) {
        this.users = users;
        this.inviteCodes = inviteCodes;
        this.transactions = transactions;
        this.passwordHasher = passwordHasher;
        this.clock = clock;
    }

    /** Самостоятельная регистрация клиента: 100 приветственных бонусов и 5000 ₸ на демо-карте. */
    public User registerCustomer(RegistrationForm form) {
        ValidationException.throwIfAny(validator.validate(form));
        ensureLoginIsFree(form.getLogin());

        HashedPassword password = passwordHasher.hash(form.getPassword());
        User user = User.newCustomer(form.getFullName(), form.getLogin(), password, clock.instant());
        saveNewUser(user);
        return user;
    }

    /**
     * Регистрация сотрудника или администратора по коду приглашения. Роль берётся из кода.
     * Пользователь сохраняется и код гасится в одной транзакции: либо оба действия, либо ни одного.
     */
    public User registerStaff(RegistrationForm form, String rawInviteCode) {
        List<ValidationError> errors = validator.validate(form);
        String code = InviteCode.normalize(rawInviteCode);
        if (code.isEmpty()) {
            errors.add(new ValidationError(FormField.INVITE_CODE, "Введите код приглашения"));
        }
        ValidationException.throwIfAny(errors);

        Instant now = clock.instant();
        InviteCode invite = findUsableInvite(code, now);
        ensureLoginIsFree(form.getLogin());

        HashedPassword password = passwordHasher.hash(form.getPassword());
        User user = User.newStaff(form.getFullName(), form.getLogin(), password, invite.getRole(), now);
        invite.markUsed(user.getId(), now);
        transactions.runInTransaction(() -> {
            saveNewUser(user);
            if (!inviteCodes.saveUsageIfUnused(invite)) {
                // код погасили параллельно — транзакция откатится вместе с пользователем
                throw ValidationException.of(FormField.INVITE_CODE, InviteCodeStatus.USED.getMessage());
            }
        });
        return user;
    }

    private InviteCode findUsableInvite(String code, Instant now) {
        Optional<InviteCode> found = inviteCodes.findById(code);
        if (found.isEmpty()) {
            throw ValidationException.of(FormField.INVITE_CODE, "Код приглашения не найден");
        }
        InviteCodeStatus status = found.get().statusAt(now);
        if (status != InviteCodeStatus.VALID) {
            throw ValidationException.of(FormField.INVITE_CODE, status.getMessage());
        }
        return found.get();
    }

    private void ensureLoginIsFree(String login) {
        if (users.existsByLogin(login)) {
            throw loginTaken();
        }
    }

    private void saveNewUser(User user) {
        try {
            users.save(user);
        } catch (DuplicateKeyException e) {
            // логин заняли между проверкой и сохранением
            throw loginTaken();
        }
    }

    private static ValidationException loginTaken() {
        return ValidationException.of(FormField.LOGIN, "Этот логин уже занят");
    }
}
