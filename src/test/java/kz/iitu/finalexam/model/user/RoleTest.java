package kz.iitu.finalexam.model.user;

import org.junit.jupiter.api.Test;

import java.util.EnumSet;

import static kz.iitu.finalexam.model.user.Permission.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Права ролей — точно по таблице раздела 1 ТЗ.
 */
class RoleTest {

    @Test
    void customerCanOnlyOrderAndSeeOwnOrders() {
        assertEquals(EnumSet.of(PLACE_ORDER, VIEW_OWN_ORDERS), Role.CUSTOMER.getPermissions());
    }

    @Test
    void employeeWorksWithQueueAndSeesInventory() {
        assertEquals(EnumSet.of(PLACE_ORDER, MANAGE_BARISTA_QUEUE, VIEW_INVENTORY), Role.EMPLOYEE.getPermissions());
    }

    @Test
    void adminHasEverythingExceptOwnCustomerOrders() {
        EnumSet<Permission> expected = EnumSet.allOf(Permission.class);
        expected.remove(VIEW_OWN_ORDERS);
        assertEquals(expected, Role.ADMIN.getPermissions());
    }

    @Test
    void onlyStaffRolesAreInvitable() {
        assertFalse(Role.CUSTOMER.isInvitable());
        assertTrue(Role.EMPLOYEE.isInvitable());
        assertTrue(Role.ADMIN.isInvitable());
    }

    @Test
    void profileKindAndDefaultPositionFollowRole() {
        assertTrue(Role.CUSTOMER.isCustomer());
        assertFalse(Role.EMPLOYEE.isCustomer());
        assertNull(Role.CUSTOMER.getDefaultPosition());
        assertEquals(Position.BARISTA, Role.EMPLOYEE.getDefaultPosition());
        assertEquals(Position.MANAGER, Role.ADMIN.getDefaultPosition());
    }

    @Test
    void permissionSetCannotBeModified() {
        assertThrows(UnsupportedOperationException.class, () -> Role.CUSTOMER.getPermissions().add(MANAGE_USERS));
    }
}
