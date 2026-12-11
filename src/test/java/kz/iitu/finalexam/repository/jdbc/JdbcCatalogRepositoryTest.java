package kz.iitu.finalexam.repository.jdbc;

import kz.iitu.finalexam.model.beverage.MenuItem;
import kz.iitu.finalexam.model.beverage.MenuItemType;
import kz.iitu.finalexam.model.inventory.Ingredient;
import kz.iitu.finalexam.model.inventory.StockItem;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * JDBC-хранилища меню и склада на настоящей базе (запуск: mvnw test -Pdb).
 */
@Tag("db")
class JdbcCatalogRepositoryTest {

    private static TestDatabase db;
    private static JdbcMenuItemRepository menuItems;
    private static JdbcStockRepository stock;

    @BeforeAll
    static void createSchema() {
        db = TestDatabase.createTemporary();
        menuItems = new JdbcMenuItemRepository(db.jdbc);
        stock = new JdbcStockRepository(db.jdbc);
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

    private static MenuItem item(String code, String price) {
        return new MenuItem(code, MenuItemType.DRINK, "Напиток " + code, new BigDecimal(price), 50, 60, true,
                List.of(Ingredient.ESPRESSO_BEANS, Ingredient.MILK_OAT));
    }

    @Test
    void menuItemRoundTripInInsertOrder() {
        menuItems.save(item("LATTE", "1300"));
        menuItems.save(item("AMERICANO", "900"));

        List<MenuItem> all = menuItems.findAll();
        assertEquals("LATTE", all.get(0).getCode());
        assertEquals("AMERICANO", all.get(1).getCode());
        MenuItem latte = menuItems.findById("LATTE").orElseThrow();
        assertEquals(new BigDecimal("1300.00"), latte.getPrice());
        assertEquals(List.of(Ingredient.ESPRESSO_BEANS, Ingredient.MILK_OAT), latte.getIngredients());
    }

    @Test
    void menuItemUpdateChangesPriceAndAvailability() {
        menuItems.save(item("LATTE", "1300"));
        MenuItem changed = item("LATTE", "1450.50");
        changed.setAvailable(false);

        menuItems.save(changed);

        MenuItem loaded = menuItems.findById("LATTE").orElseThrow();
        assertEquals(new BigDecimal("1450.50"), loaded.getPrice());
        assertFalse(loaded.isAvailable());
        menuItems.deleteById("LATTE");
        assertTrue(menuItems.findById("LATTE").isEmpty());
    }

    @Test
    void stockRoundTripAndUpdate() {
        stock.save(new StockItem(Ingredient.CUP_S, 200, 30));
        stock.save(new StockItem(Ingredient.CUP_S, 150, 40));

        StockItem loaded = stock.findById(Ingredient.CUP_S).orElseThrow();
        assertEquals(150, loaded.getAmount());
        assertEquals(40, loaded.getThreshold());
        assertEquals(1, stock.findAll().size());
        stock.deleteById(Ingredient.CUP_S);
        assertTrue(stock.findAll().isEmpty());
    }
}
