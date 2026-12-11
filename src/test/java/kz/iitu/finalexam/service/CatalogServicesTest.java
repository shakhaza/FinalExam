package kz.iitu.finalexam.service;

import kz.iitu.finalexam.model.beverage.MenuItem;
import kz.iitu.finalexam.model.inventory.Ingredient;
import kz.iitu.finalexam.model.inventory.StockItem;
import kz.iitu.finalexam.model.user.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Сервисы меню и склада: права, сохранение изменений, демо-данные.
 */
class CatalogServicesTest {

    @TempDir
    Path dataDirectory;

    private CatalogFixture fixture;

    @BeforeEach
    void createServices() {
        fixture = new CatalogFixture(dataDirectory);
    }

    @Test
    void bootstrapFillsEmptyStorageOnce() {
        assertEquals(13, fixture.menuItems.findAll().size());
        assertEquals(12, fixture.stock.findAll().size());
        fixture.authFixture.loginAs(Role.ADMIN);
        fixture.menuService.changePrice("LATTE", new BigDecimal("1400"));

        new CatalogBootstrap(fixture.menuItems, fixture.stock, fixture.authFixture.transactions).run();

        assertEquals(13, fixture.menuItems.findAll().size());
        assertEquals(new BigDecimal("1400.00"), fixture.menuItems.findById("LATTE").orElseThrow().getPrice());
    }

    @Test
    void everyoneSeesMenu() {
        assertEquals(13, fixture.menuService.getItems().size());
    }

    @Test
    void adminChangesPriceAndAvailability() {
        fixture.authFixture.loginAs(Role.ADMIN);

        fixture.menuService.changePrice("ESPRESSO", new BigDecimal("750.50"));
        fixture.menuService.setAvailable("MATCHA", false);

        MenuItem saved = fixture.menuItems.findById("ESPRESSO").orElseThrow();
        assertEquals(new BigDecimal("750.50"), saved.getPrice());
        assertFalse(fixture.menuItems.findById("MATCHA").orElseThrow().isAvailable());
        assertFalse(fixture.menu.getItem("MATCHA").isOrderable());
    }

    @Test
    void wrongPriceIsValidationError() {
        fixture.authFixture.loginAs(Role.ADMIN);

        ValidationException negative = assertThrows(ValidationException.class,
                () -> fixture.menuService.changePrice("ESPRESSO", new BigDecimal("-5")));
        assertEquals(1, negative.messagesFor(FormField.PRICE).size());
        assertThrows(ValidationException.class,
                () -> fixture.menuService.changePrice("ESPRESSO", new BigDecimal("1.999")));
    }

    @Test
    void employeeAndCustomerCannotChangeMenu() {
        fixture.authFixture.loginAs(Role.EMPLOYEE);
        assertThrows(AccessDeniedException.class,
                () -> fixture.menuService.changePrice("ESPRESSO", BigDecimal.TEN));
        fixture.authFixture.auth.logout();

        fixture.authFixture.loginAs(Role.CUSTOMER);
        assertThrows(AccessDeniedException.class, () -> fixture.menuService.setAvailable("ESPRESSO", false));
        assertEquals(new BigDecimal("700.00"), fixture.menu.getItem("ESPRESSO").getPrice());
    }

    @Test
    void employeeSeesStockButCannotRestock() {
        fixture.authFixture.loginAs(Role.EMPLOYEE);

        assertEquals(12, fixture.inventoryService.getStock().size());
        assertThrows(AccessDeniedException.class,
                () -> fixture.inventoryService.restock(Ingredient.MILK_OAT, 100));
    }

    @Test
    void customerCannotSeeStock() {
        fixture.authFixture.loginAs(Role.CUSTOMER);

        assertThrows(AccessDeniedException.class, () -> fixture.inventoryService.getStock());
    }

    @Test
    void adminRestockIsSavedAndUnblocksMenu() {
        fixture.authFixture.loginAs(Role.ADMIN);
        fixture.inventory.reserve(Map.of(Ingredient.MATCHA, 500));
        assertFalse(fixture.menu.getItem("MATCHA").isOrderable());

        fixture.inventoryService.restock(Ingredient.MATCHA, 250);

        assertTrue(fixture.menu.getItem("MATCHA").isOrderable());
        StockItem saved = fixture.stock.findById(Ingredient.MATCHA).orElseThrow();
        assertEquals(250, saved.getAmount());
        assertThrows(ValidationException.class, () -> fixture.inventoryService.restock(Ingredient.MATCHA, 0));
    }

    @Test
    void saveStockWritesTakenIngredients() {
        fixture.inventory.reserve(Map.of(Ingredient.CUP_M, 5));

        fixture.inventoryService.saveStock();

        assertEquals(195, fixture.stock.findById(Ingredient.CUP_M).orElseThrow().getAmount());
    }
}
