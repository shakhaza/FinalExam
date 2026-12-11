package kz.iitu.finalexam.service;

import kz.iitu.finalexam.model.user.CustomerProfile;
import kz.iitu.finalexam.model.user.InviteCode;
import kz.iitu.finalexam.model.user.InviteCodeStatus;
import kz.iitu.finalexam.model.user.Permission;
import kz.iitu.finalexam.model.user.Position;
import kz.iitu.finalexam.model.user.Role;
import kz.iitu.finalexam.model.user.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;

import static kz.iitu.finalexam.service.AuthFixture.PASSWORD;
import static kz.iitu.finalexam.service.AuthFixture.form;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RegistrationServiceTest {

    @TempDir
    Path dataDirectory;
    private AuthFixture f;

    @BeforeEach
    void createFixture() {
        f = new AuthFixture(dataDirectory);
    }

    // ---------------------------------------------------------------- клиент

    @Test
    void customerGetsWelcomeBonusesAndDemoBalance() {
        User user = f.registration.registerCustomer(form("ivan"));

        CustomerProfile profile = user.getCustomerProfile();
        assertEquals(Role.CUSTOMER, user.getRole());
        assertEquals(100, profile.getBonusPoints());
        assertEquals(new BigDecimal("5000.00"), profile.getBalance());
        assertTrue(f.users.findByLogin("ivan").isPresent());
    }

    @Test
    void passwordIsStoredOnlyAsHash() {
        User stored = f.users.findByLogin(f.registration.registerCustomer(form("ivan")).getLogin()).orElseThrow();

        assertNotEquals(PASSWORD, stored.getPassword().getHash());
        assertFalse(stored.getPassword().getHash().contains(PASSWORD));
        assertTrue(AuthFixture.HASHER.matches(PASSWORD, stored.getPassword()));
    }

    @Test
    void loginMustBeUniqueIgnoringCase() {
        f.registration.registerCustomer(form("Ivan"));

        ValidationException error = assertThrows(ValidationException.class,
                () -> f.registration.registerCustomer(form("iVAN")));

        assertEquals(List.of("Этот логин уже занят"), error.messagesFor(FormField.LOGIN));
        assertEquals(1, f.users.count());
    }

    @Test
    void invalidFormReportsEveryFieldAndSavesNothing() {
        ValidationException error = assertThrows(ValidationException.class,
                () -> f.registration.registerCustomer(new RegistrationForm(" ", "a", "123", "321")));

        assertEquals(4, error.getErrors().size());
        assertFalse(error.messagesFor(FormField.FULL_NAME).isEmpty());
        assertFalse(error.messagesFor(FormField.LOGIN).isEmpty());
        assertFalse(error.messagesFor(FormField.PASSWORD).isEmpty());
        assertFalse(error.messagesFor(FormField.CONFIRM_PASSWORD).isEmpty());
        assertEquals(0, f.users.count());
    }

    // ---------------------------------------------------------------- сотрудник и админ по коду

    @Test
    void employeeCodeRegistersBaristaAndIsConsumed() {
        InviteCode code = f.issueCode(Role.EMPLOYEE);

        User user = f.registration.registerStaff(form("anna"), code.getCode());

        assertEquals(Role.EMPLOYEE, user.getRole());
        assertEquals(Position.BARISTA, user.getEmployeeProfile().getPosition());
        InviteCode stored = f.invites.findById(code.getCode()).orElseThrow();
        assertEquals(user.getId(), stored.getUsedBy());
        assertEquals(InviteCodeStatus.USED, stored.statusAt(f.clock.instant()));
    }

    @Test
    void adminCodeRegistersAdministrator() {
        InviteCode code = f.issueCode(Role.ADMIN);

        User user = f.registration.registerStaff(form("oleg"), code.getCode());

        assertEquals(Role.ADMIN, user.getRole());
        assertEquals(Position.MANAGER, user.getEmployeeProfile().getPosition());
        assertTrue(user.has(Permission.MANAGE_USERS));
    }

    @Test
    void employeeCodeNeverGivesAdminRights() {
        User user = f.registration.registerStaff(form("anna"), f.issueCode(Role.EMPLOYEE).getCode());

        assertEquals(Role.EMPLOYEE, user.getRole());
        assertFalse(user.has(Permission.MANAGE_USERS));
        assertFalse(user.has(Permission.CREATE_INVITE_CODES));
    }

    @Test
    void codeInputIgnoresCaseAndSpaces() {
        InviteCode code = f.issueCode(Role.EMPLOYEE);

        User user = f.registration.registerStaff(form("anna"), "  " + code.getCode().toLowerCase() + " ");

        assertEquals(Role.EMPLOYEE, user.getRole());
    }

    @Test
    void expiredCodeIsRejected() {
        InviteCode code = f.issueCode(Role.EMPLOYEE, Duration.ofDays(1));
        f.clock.advance(Duration.ofDays(1));

        ValidationException error = assertThrows(ValidationException.class,
                () -> f.registration.registerStaff(form("anna"), code.getCode()));

        assertEquals(List.of(InviteCodeStatus.EXPIRED.getMessage()), error.messagesFor(FormField.INVITE_CODE));
        assertEquals(0, f.users.count());
    }

    @Test
    void usedCodeCannotBeReused() {
        InviteCode code = f.issueCode(Role.EMPLOYEE);
        f.registration.registerStaff(form("anna"), code.getCode());

        ValidationException error = assertThrows(ValidationException.class,
                () -> f.registration.registerStaff(form("boris"), code.getCode()));

        assertEquals(List.of(InviteCodeStatus.USED.getMessage()), error.messagesFor(FormField.INVITE_CODE));
        assertFalse(f.users.existsByLogin("boris"));
    }

    @Test
    void unknownCodeIsRejected() {
        ValidationException error = assertThrows(ValidationException.class,
                () -> f.registration.registerStaff(form("anna"), "ZZZZ9999"));

        assertEquals(List.of("Код приглашения не найден"), error.messagesFor(FormField.INVITE_CODE));
    }

    @Test
    void missingCodeIsReportedTogetherWithFormErrors() {
        ValidationException error = assertThrows(ValidationException.class,
                () -> f.registration.registerStaff(new RegistrationForm("Анна", "anna", "short", "short"), "  "));

        assertEquals(List.of("Введите код приглашения"), error.messagesFor(FormField.INVITE_CODE));
        assertFalse(error.messagesFor(FormField.PASSWORD).isEmpty());
    }

    @Test
    void failedRegistrationDoesNotConsumeCode() {
        f.addUser(Role.CUSTOMER, "anna", PASSWORD);
        InviteCode code = f.issueCode(Role.EMPLOYEE);

        assertThrows(ValidationException.class, () -> f.registration.registerStaff(form("ANNA"), code.getCode()));

        assertEquals(InviteCodeStatus.VALID,
                f.invites.findById(code.getCode()).orElseThrow().statusAt(f.clock.instant()));
    }
}
