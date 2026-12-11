package kz.iitu.finalexam.repository.jdbc;

import kz.iitu.finalexam.model.user.CustomerProfile;
import kz.iitu.finalexam.model.user.EmployeeProfile;
import kz.iitu.finalexam.model.user.HashedPassword;
import kz.iitu.finalexam.model.user.Position;
import kz.iitu.finalexam.model.user.Role;
import kz.iitu.finalexam.model.user.User;
import kz.iitu.finalexam.repository.DuplicateKeyException;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Tag("db")
class JdbcUserRepositoryTest {

    private static final Instant T0 = Instant.parse("2026-11-20T10:00:00.123456Z");
    private static final HashedPassword PASSWORD = new HashedPassword("aGFzaA==", "c2FsdA==");

    private static TestDatabase db;
    private static JdbcUserRepository users;

    @BeforeAll
    static void createSchema() {
        db = TestDatabase.createTemporary();
        users = new JdbcUserRepository(db.jdbc);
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
    }

    @Test
    void customerRoundTripKeepsEveryField() {
        User customer = new User(UUID.randomUUID(), "Иван Петров", "Ivan", PASSWORD, Role.CUSTOMER, true, T0,
                new CustomerProfile(new BigDecimal("4250.50"), 130, 7, true), null);

        users.save(customer);
        User loaded = users.findById(customer.getId()).orElseThrow();

        assertEquals(customer.getId(), loaded.getId());
        assertEquals("Иван Петров", loaded.getFullName());
        assertEquals("Ivan", loaded.getLogin());
        assertEquals(PASSWORD, loaded.getPassword());
        assertEquals(Role.CUSTOMER, loaded.getRole());
        assertTrue(loaded.isActive());
        assertEquals(T0, loaded.getCreatedAt());
        CustomerProfile profile = loaded.getCustomerProfile();
        assertEquals(new BigDecimal("4250.50"), profile.getBalance());
        assertEquals(130, profile.getBonusPoints());
        assertEquals(7, profile.getDrinksPurchased());
        assertTrue(profile.isVip());
        assertNull(loaded.getEmployeeProfile());
    }

    @Test
    void staffRoundTripKeepsProfile() {
        User barista = new User(UUID.randomUUID(), "Анна", "anna", PASSWORD, Role.EMPLOYEE, true, T0,
                null, new EmployeeProfile(Position.CASHIER, 12));

        users.save(barista);
        EmployeeProfile profile = users.findById(barista.getId()).orElseThrow().getEmployeeProfile();

        assertEquals(Position.CASHIER, profile.getPosition());
        assertEquals(12, profile.getCompletedOrders());
    }

    @Test
    void saveUpdatesExistingUser() {
        User user = User.newCustomer("Иван", "ivan", PASSWORD, T0);
        users.save(user);

        user.setActive(false);
        user.changePassword(new HashedPassword("bmV3", "bmV3c2FsdA=="));
        users.save(user);

        User loaded = users.findById(user.getId()).orElseThrow();
        assertFalse(loaded.isActive());
        assertEquals(new HashedPassword("bmV3", "bmV3c2FsdA=="), loaded.getPassword());
        assertEquals(1, users.count());
    }

    @Test
    void loginLookupIgnoresCase() {
        User user = User.newCustomer("Иван", "Ivan", PASSWORD, T0);
        users.save(user);

        assertEquals(user, users.findByLogin("iVAN").orElseThrow());
        assertTrue(users.existsByLogin("IVAN"));
        assertFalse(users.existsByLogin("anna"));
    }

    @Test
    void sameLoginInOtherCaseIsDuplicate() {
        users.save(User.newCustomer("Иван", "Ivan", PASSWORD, T0));

        assertThrows(DuplicateKeyException.class,
                () -> users.save(User.newCustomer("Другой Иван", "IVAN", PASSWORD, T0)));
        assertEquals(1, users.count());
    }

    @Test
    void queriesByRoleAndOrder() {
        User admin = User.newStaff("Админ", "admin", PASSWORD, Role.ADMIN, T0);
        User ivan = User.newCustomer("Иван", "ivan", PASSWORD, T0.plusSeconds(1));
        User anna = User.newCustomer("Анна", "anna", PASSWORD, T0.plusSeconds(2));
        users.save(anna);
        users.save(ivan);
        users.save(admin);

        assertEquals(List.of(admin, ivan, anna), users.findAll());
        assertEquals(List.of(ivan, anna), users.findByRole(Role.CUSTOMER));
        assertTrue(users.existsByRole(Role.ADMIN));
        assertFalse(users.existsByRole(Role.EMPLOYEE));
        assertEquals(3, users.count());
    }

    @Test
    void deleteRemovesUser() {
        User user = User.newCustomer("Иван", "ivan", PASSWORD, T0);
        users.save(user);

        users.deleteById(user.getId());

        assertTrue(users.findById(user.getId()).isEmpty());
    }
}
