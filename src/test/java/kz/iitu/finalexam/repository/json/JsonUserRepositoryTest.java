package kz.iitu.finalexam.repository.json;

import kz.iitu.finalexam.model.user.CustomerProfile;
import kz.iitu.finalexam.model.user.EmployeeProfile;
import kz.iitu.finalexam.model.user.HashedPassword;
import kz.iitu.finalexam.model.user.Position;
import kz.iitu.finalexam.model.user.Role;
import kz.iitu.finalexam.model.user.User;
import kz.iitu.finalexam.repository.DataAccessException;
import kz.iitu.finalexam.repository.DuplicateKeyException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JsonUserRepositoryTest {

    private static final Instant T0 = Instant.parse("2026-11-20T10:00:00Z");
    private static final HashedPassword PASSWORD = new HashedPassword("aGFzaA==", "c2FsdA==");

    @TempDir
    Path dataDirectory;
    private JsonUserRepository users;

    @BeforeEach
    void createRepository() {
        users = new JsonUserRepository(dataDirectory);
    }

    @Test
    void emptyWhenFileDoesNotExist() {
        assertEquals(0, users.count());
        assertTrue(users.findAll().isEmpty());
        assertFalse(Files.exists(dataDirectory.resolve("users.json")));
    }

    @Test
    void customerSurvivesRoundTripThroughFile() {
        User customer = new User(UUID.randomUUID(), "Иван Петров", "ivan", PASSWORD, Role.CUSTOMER, false, T0,
                new CustomerProfile(new BigDecimal("1234.50"), 70, 3, true), null);
        users.save(customer);

        User loaded = new JsonUserRepository(dataDirectory).findById(customer.getId()).orElseThrow();

        assertEquals("Иван Петров", loaded.getFullName());
        assertEquals("ivan", loaded.getLogin());
        assertEquals(PASSWORD, loaded.getPassword());
        assertFalse(loaded.isActive());
        assertEquals(T0, loaded.getCreatedAt());
        CustomerProfile profile = loaded.getCustomerProfile();
        assertEquals(new BigDecimal("1234.50"), profile.getBalance());
        assertEquals(70, profile.getBonusPoints());
        assertEquals(3, profile.getDrinksPurchased());
        assertTrue(profile.isVip());
        assertNull(loaded.getEmployeeProfile());
    }

    @Test
    void staffSurvivesRoundTripThroughFile() {
        User admin = new User(UUID.randomUUID(), "Олег", "oleg", PASSWORD, Role.ADMIN, true, T0,
                null, new EmployeeProfile(Position.CASHIER, 12));
        users.save(admin);

        EmployeeProfile profile = users.findById(admin.getId()).orElseThrow().getEmployeeProfile();

        assertEquals(Position.CASHIER, profile.getPosition());
        assertEquals(12, profile.getCompletedOrders());
    }

    @Test
    void saveUpdatesExistingUser() {
        User user = User.newCustomer("Иван", "ivan", PASSWORD, T0);
        users.save(user);

        user.setActive(false);
        users.save(user);

        assertEquals(1, users.count());
        assertFalse(users.findById(user.getId()).orElseThrow().isActive());
    }

    @Test
    void changesAreNotStoredWithoutSave() {
        User user = User.newCustomer("Иван", "ivan", PASSWORD, T0);
        users.save(user);

        users.findById(user.getId()).orElseThrow().setActive(false);

        assertTrue(users.findById(user.getId()).orElseThrow().isActive());
    }

    @Test
    void loginIsUniqueIgnoringCase() {
        users.save(User.newCustomer("Иван", "Ivan", PASSWORD, T0));

        assertThrows(DuplicateKeyException.class, () -> users.save(User.newCustomer("Другой", "IVAN", PASSWORD, T0)));
        assertEquals(1, users.count());
    }

    @Test
    void searchByLoginAndRole() {
        User ivan = User.newCustomer("Иван", "Ivan", PASSWORD, T0);
        users.save(ivan);
        users.save(User.newStaff("Анна", "anna", PASSWORD, Role.EMPLOYEE, T0));

        assertEquals(ivan, users.findByLogin("iVAN").orElseThrow());
        assertTrue(users.existsByLogin("ANNA"));
        assertFalse(users.existsByLogin("oleg"));
        assertEquals(1, users.findByRole(Role.EMPLOYEE).size());
        assertTrue(users.existsByRole(Role.CUSTOMER));
        assertFalse(users.existsByRole(Role.ADMIN));
    }

    @Test
    void deleteRemovesUser() {
        User user = User.newCustomer("Иван", "ivan", PASSWORD, T0);
        users.save(user);

        users.deleteById(user.getId());

        assertTrue(users.findById(user.getId()).isEmpty());
    }

    @Test
    void brokenFileIsReportedAsDataAccessError() throws Exception {
        Files.writeString(dataDirectory.resolve("users.json"), "{ это не JSON", StandardCharsets.UTF_8);

        assertThrows(DataAccessException.class, () -> users.findAll());
    }

    @Test
    void noTemporaryFileIsLeftAfterSave() {
        users.save(User.newCustomer("Иван", "ivan", PASSWORD, T0));

        assertTrue(Files.exists(dataDirectory.resolve("users.json")));
        assertFalse(Files.exists(dataDirectory.resolve("users.json.tmp")));
    }
}
