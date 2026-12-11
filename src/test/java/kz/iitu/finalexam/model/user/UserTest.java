package kz.iitu.finalexam.model.user;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UserTest {

    private static final Instant NOW = Instant.parse("2026-11-20T10:00:00Z");
    private static final HashedPassword PASSWORD = new HashedPassword("aGFzaA==", "c2FsdA==");

    @Test
    void newCustomerGetsWelcomeBonusAndStartingBalance() {
        User user = User.newCustomer("Иван Петров", "ivan", PASSWORD, NOW);

        CustomerProfile profile = user.getCustomerProfile();
        assertEquals(Role.CUSTOMER, user.getRole());
        assertEquals(100, profile.getBonusPoints());
        assertEquals(new BigDecimal("5000.00"), profile.getBalance());
        assertEquals(0, profile.getDrinksPurchased());
        assertFalse(profile.isVip());
        assertTrue(user.isActive());
        assertNull(user.getEmployeeProfile());
        assertEquals(NOW, user.getCreatedAt());
    }

    @Test
    void newStaffGetsPositionFromRole() {
        User barista = User.newStaff("Анна", "anna", PASSWORD, Role.EMPLOYEE, NOW);
        User admin = User.newStaff("Олег", "oleg", PASSWORD, Role.ADMIN, NOW);

        assertEquals(Position.BARISTA, barista.getEmployeeProfile().getPosition());
        assertEquals(Position.MANAGER, admin.getEmployeeProfile().getPosition());
        assertNull(barista.getCustomerProfile());
        assertEquals(0, admin.getEmployeeProfile().getCompletedOrders());
    }

    @Test
    void customerRoleIsNotStaff() {
        assertThrows(IllegalArgumentException.class,
                () -> User.newStaff("Иван", "ivan", PASSWORD, Role.CUSTOMER, NOW));
    }

    @Test
    void profileMustMatchRole() {
        assertThrows(IllegalArgumentException.class, () -> new User(UUID.randomUUID(), "Иван", "ivan", PASSWORD,
                Role.CUSTOMER, true, NOW, null, EmployeeProfile.newEmployee(Position.BARISTA)));
        assertThrows(IllegalArgumentException.class, () -> new User(UUID.randomUUID(), "Анна", "anna", PASSWORD,
                Role.EMPLOYEE, true, NOW, CustomerProfile.newCustomer(), null));
        assertThrows(IllegalArgumentException.class, () -> new User(UUID.randomUUID(), "Анна", "anna", PASSWORD,
                Role.ADMIN, true, NOW, null, null));
    }

    @Test
    void blockAndUnblock() {
        User user = User.newCustomer("Иван", "ivan", PASSWORD, NOW);
        user.setActive(false);
        assertFalse(user.isActive());
        user.setActive(true);
        assertTrue(user.isActive());
    }

    @Test
    void usersAreEqualById() {
        User user = User.newCustomer("Иван", "ivan", PASSWORD, NOW);
        User sameId = new User(user.getId(), "Другое имя", "other", PASSWORD, Role.CUSTOMER, false, NOW,
                CustomerProfile.newCustomer(), null);

        assertEquals(user, sameId);
        assertNotEquals(user, User.newCustomer("Иван", "ivan", PASSWORD, NOW));
    }

    @Test
    void blankNameOrLoginIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> User.newCustomer(" ", "ivan", PASSWORD, NOW));
        assertThrows(IllegalArgumentException.class, () -> User.newCustomer("Иван", null, PASSWORD, NOW));
    }

    @Test
    void customerProfileRejectsInvalidMoney() {
        assertThrows(IllegalArgumentException.class, () -> new CustomerProfile(new BigDecimal("-1"), 0, 0, false));
        assertThrows(IllegalArgumentException.class, () -> new CustomerProfile(new BigDecimal("1.005"), 0, 0, false));
        assertThrows(IllegalArgumentException.class, () -> new CustomerProfile(BigDecimal.TEN, -1, 0, false));
        assertEquals(new BigDecimal("10.00"), new CustomerProfile(BigDecimal.TEN, 0, 0, false).getBalance());
    }

    @Test
    void passwordHashIsNotPrintedInToString() {
        assertFalse(PASSWORD.toString().contains(PASSWORD.getHash()));
    }
}
