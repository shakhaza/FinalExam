package kz.iitu.finalexam.service;

import kz.iitu.finalexam.model.user.InviteCode;
import kz.iitu.finalexam.model.user.Permission;
import kz.iitu.finalexam.model.user.Role;
import kz.iitu.finalexam.model.user.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.nio.file.Path;
import java.time.Duration;
import java.util.List;

import static kz.iitu.finalexam.service.AuthFixture.PASSWORD;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Права проверяются в сервисе, а не только в интерфейсе.
 */
class UserAdminServiceTest {

    @TempDir
    Path dataDirectory;
    private AuthFixture f;

    @BeforeEach
    void createFixture() {
        f = new AuthFixture(dataDirectory);
    }

    @ParameterizedTest
    @EnumSource(Role.class)
    void requirePermissionFollowsRolePermissions(Role role) {
        f.loginAs(role);

        for (Permission permission : Permission.values()) {
            if (role.has(permission)) {
                assertDoesNotThrow(() -> f.auth.requirePermission(permission));
                assertTrue(f.auth.hasPermission(permission));
            } else {
                AccessDeniedException error = assertThrows(AccessDeniedException.class,
                        () -> f.auth.requirePermission(permission));
                assertTrue(error.getMessage().startsWith("Недостаточно прав"));
                assertFalse(f.auth.hasPermission(permission));
            }
        }
    }

    @Test
    void nothingIsAllowedWithoutLogin() {
        AccessDeniedException error = assertThrows(AccessDeniedException.class,
                () -> f.auth.requirePermission(Permission.PLACE_ORDER));

        assertEquals("Требуется вход в систему", error.getMessage());
        assertFalse(f.auth.hasPermission(Permission.PLACE_ORDER));
        assertThrows(AccessDeniedException.class, () -> f.admin.createInviteCode(Role.EMPLOYEE));
        assertThrows(AccessDeniedException.class, f.admin::listUsers);
    }

    // ---------------------------------------------------------------- коды приглашения

    @Test
    void onlyAdminCreatesInviteCodes() {
        f.loginAs(Role.CUSTOMER);
        assertThrows(AccessDeniedException.class, () -> f.admin.createInviteCode(Role.EMPLOYEE));

        f.loginAs(Role.EMPLOYEE);
        assertThrows(AccessDeniedException.class, () -> f.admin.createInviteCode(Role.EMPLOYEE));
        assertThrows(AccessDeniedException.class, f.admin::listInviteCodes);
        assertEquals(0, f.invites.findAll().size());
    }

    @Test
    void adminCreatesSevenDayCode() {
        User admin = f.loginAs(Role.ADMIN).getUser();

        InviteCode code = f.admin.createInviteCode(Role.EMPLOYEE);

        assertEquals(InviteCode.LENGTH, code.getCode().length());
        assertEquals(Role.EMPLOYEE, code.getRole());
        assertEquals(admin.getId(), code.getCreatedBy());
        assertEquals(AuthFixture.START.plus(Duration.ofDays(7)), code.getExpiresAt());
        assertEquals(List.of(code), f.admin.listInviteCodes());
    }

    @Test
    void createdCodeWorksForRegistration() {
        f.loginAs(Role.ADMIN);
        InviteCode code = f.admin.createInviteCode(Role.ADMIN, Duration.ofDays(1));
        f.auth.logout();

        User user = f.registration.registerStaff(AuthFixture.form("newadmin"), code.getCode());

        assertEquals(Role.ADMIN, user.getRole());
    }

    @Test
    void inviteCodeParametersAreValidated() {
        f.loginAs(Role.ADMIN);

        ValidationException customer = assertThrows(ValidationException.class,
                () -> f.admin.createInviteCode(Role.CUSTOMER));
        ValidationException zero = assertThrows(ValidationException.class,
                () -> f.admin.createInviteCode(Role.EMPLOYEE, Duration.ZERO));
        ValidationException tooLong = assertThrows(ValidationException.class,
                () -> f.admin.createInviteCode(Role.EMPLOYEE, Duration.ofDays(31)));

        assertFalse(customer.messagesFor(FormField.ROLE).isEmpty());
        assertFalse(zero.messagesFor(FormField.VALIDITY).isEmpty());
        assertFalse(tooLong.messagesFor(FormField.VALIDITY).isEmpty());
        assertEquals(0, f.invites.findAll().size());
    }

    // ---------------------------------------------------------------- блокировка пользователей

    @Test
    void adminBlocksAndUnblocksUser() {
        User ivan = f.addUser(Role.CUSTOMER, "ivan", PASSWORD);
        f.loginAs(Role.ADMIN);

        f.admin.blockUser(ivan.getId());
        assertFalse(f.users.findById(ivan.getId()).orElseThrow().isActive());
        assertThrows(AuthenticationException.class, () -> f.auth.login("ivan", PASSWORD));

        f.loginAs(Role.ADMIN);
        f.admin.unblockUser(ivan.getId());
        assertEquals(ivan, f.auth.login("ivan", PASSWORD).getUser());
    }

    @Test
    void employeeCannotBlockUsers() {
        User ivan = f.addUser(Role.CUSTOMER, "ivan", PASSWORD);
        f.loginAs(Role.EMPLOYEE);

        assertThrows(AccessDeniedException.class, () -> f.admin.blockUser(ivan.getId()));
        assertTrue(f.users.findById(ivan.getId()).orElseThrow().isActive());
    }

    @Test
    void adminCannotBlockThemselves() {
        User admin = f.loginAs(Role.ADMIN).getUser();

        ValidationException error = assertThrows(ValidationException.class, () -> f.admin.blockUser(admin.getId()));

        assertFalse(error.messagesFor(FormField.USER).isEmpty());
        assertTrue(f.users.findById(admin.getId()).orElseThrow().isActive());
    }

    @Test
    void blockingUnknownUserIsAnError() {
        f.loginAs(Role.ADMIN);

        ValidationException error = assertThrows(ValidationException.class,
                () -> f.admin.blockUser(java.util.UUID.randomUUID()));

        assertEquals(List.of("Пользователь не найден"), error.messagesFor(FormField.USER));
    }

    @Test
    void adminListsUsersByRole() {
        f.addUser(Role.CUSTOMER, "ivan", PASSWORD);
        f.addUser(Role.EMPLOYEE, "anna", PASSWORD);
        f.loginAs(Role.ADMIN);

        assertEquals(3, f.admin.listUsers().size());
        List<User> customers = f.admin.listUsers(Role.CUSTOMER);
        assertEquals(1, customers.size());
        assertEquals("ivan", customers.get(0).getLogin());
    }

    @Test
    void customerCannotListUsers() {
        f.loginAs(Role.CUSTOMER);
        assertThrows(AccessDeniedException.class, f.admin::listUsers);
    }
}
