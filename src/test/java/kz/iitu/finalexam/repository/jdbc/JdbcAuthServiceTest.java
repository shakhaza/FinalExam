package kz.iitu.finalexam.repository.jdbc;

import kz.iitu.finalexam.model.user.InviteCode;
import kz.iitu.finalexam.model.user.InviteCodeStatus;
import kz.iitu.finalexam.model.user.Role;
import kz.iitu.finalexam.model.user.User;
import kz.iitu.finalexam.repository.InviteCodeRepository;
import kz.iitu.finalexam.service.AccountBootstrap;
import kz.iitu.finalexam.service.AuthService;
import kz.iitu.finalexam.service.FormField;
import kz.iitu.finalexam.service.InviteCodeGenerator;
import kz.iitu.finalexam.service.PasswordHasher;
import kz.iitu.finalexam.service.PasswordHasher;
import kz.iitu.finalexam.service.RegistrationForm;
import kz.iitu.finalexam.service.RegistrationService;
import kz.iitu.finalexam.service.UserAdminService;
import kz.iitu.finalexam.service.ValidationException;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Сервисы входа, регистрации и администрирования на настоящей БД: регистрация, вход, коды приглашения, откат транзакции.
 */
@Tag("db")
class JdbcAuthServiceTest {

    private static final PasswordHasher HASHER = new PasswordHasher();

    private static TestDatabase db;
    private static JdbcUserRepository users;
    private static JdbcInviteCodeRepository codes;

    private AuthService auth;
    private RegistrationService registration;
    private UserAdminService admin;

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
    void clean() {
        db.clearTables();
        auth = new AuthService(users, HASHER, Clock.systemUTC());
        registration = registrationWith(codes);
        admin = new UserAdminService(auth, users, codes, new InviteCodeGenerator(), Clock.systemUTC());
    }

    private static RegistrationService registrationWith(InviteCodeRepository inviteCodes) {
        return new RegistrationService(users, inviteCodes, db.jdbc, HASHER, Clock.systemUTC());
    }

    @Test
    void bootstrapThenFullStaffRegistrationFlow() {
        List<String> created = new AccountBootstrap(users, db.jdbc, HASHER, Clock.systemUTC()).run();
        assertEquals(List.of("admin", "barista", "client"), created);

        auth.login("ADMIN", "admin123");
        InviteCode code = admin.createInviteCode(Role.EMPLOYEE);
        auth.logout();

        User anna = registration.registerStaff(new RegistrationForm("Анна", "anna", "secret1", "secret1"), code.getCode());
        assertEquals(Role.EMPLOYEE, auth.login("anna", "secret1").getUser().getRole());
        assertEquals(anna.getId(), codes.findById(code.getCode()).orElseThrow().getUsedBy());
    }

    @Test
    void duplicateCustomerLoginIsValidationError() {
        registration.registerCustomer(new RegistrationForm("Иван", "Ivan", "secret1", "secret1"));

        ValidationException error = assertThrows(ValidationException.class,
                () -> registration.registerCustomer(new RegistrationForm("Иван 2", "ivan", "secret1", "secret1")));

        assertEquals(List.of("Этот логин уже занят"), error.messagesFor(FormField.LOGIN));
        assertEquals(1, users.count());
    }

    @Test
    void codeUsedConcurrentlyRollsBackNewUser() {
        User admin = User.newStaff("Админ", "boss", HASHER.hash("secret1"), Role.ADMIN, Clock.systemUTC().instant());
        users.save(admin);
        InviteCode code = InviteCode.issue("ABCD2345", Role.EMPLOYEE, admin.getId(),
                Clock.systemUTC().instant(), InviteCode.DEFAULT_VALIDITY);
        codes.save(code);
        InviteCode staleCopy = codes.findById("ABCD2345").orElseThrow();

        // Другая регистрация успела погасить код, но наш сервис ещё видит его свободным
        User other = User.newStaff("Борис", "boris", HASHER.hash("secret1"), Role.EMPLOYEE, Clock.systemUTC().instant());
        users.save(other);
        InviteCode used = codes.findById("ABCD2345").orElseThrow();
        used.markUsed(other.getId(), Clock.systemUTC().instant());
        assertTrue(codes.saveUsageIfUnused(used));

        RegistrationService staleView = registrationWith(new StaleFindInviteCodes(codes, staleCopy));
        ValidationException error = assertThrows(ValidationException.class,
                () -> staleView.registerStaff(new RegistrationForm("Анна", "anna", "secret1", "secret1"), "ABCD2345"));

        assertEquals(List.of(InviteCodeStatus.USED.getMessage()), error.messagesFor(FormField.INVITE_CODE));
        assertFalse(users.existsByLogin("anna"), "пользователь должен откатиться вместе с транзакцией");
    }

    /** Хранилище, которое по findById отдаёт устаревшую копию кода, а остальное делегирует настоящему. */
    private record StaleFindInviteCodes(InviteCodeRepository delegate, InviteCode stale)
            implements InviteCodeRepository {

        @Override
        public Optional<InviteCode> findById(String code) {
            // каждый раз новый объект «неиспользованного» кода, как будто прочитан до чужой регистрации
            return Optional.of(new InviteCode(stale.getCode(), stale.getRole(), stale.getCreatedBy(),
                    stale.getCreatedAt(), stale.getExpiresAt(), null, null));
        }

        @Override
        public List<InviteCode> findAll() {
            return delegate.findAll();
        }

        @Override
        public void save(InviteCode entity) {
            delegate.save(entity);
        }

        @Override
        public void deleteById(String id) {
            delegate.deleteById(id);
        }

        @Override
        public boolean saveUsageIfUnused(InviteCode usedCode) {
            return delegate.saveUsageIfUnused(usedCode);
        }
    }

    @Test
    void unknownUserIdIsNotFound() {
        assertTrue(users.findById(UUID.randomUUID()).isEmpty());
    }
}
