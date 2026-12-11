package kz.iitu.finalexam.repository.json;

import kz.iitu.finalexam.model.beverage.MenuItem;
import kz.iitu.finalexam.model.beverage.MenuItemType;
import kz.iitu.finalexam.model.inventory.Ingredient;
import kz.iitu.finalexam.model.inventory.StockItem;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * JSON-хранилища меню и склада.
 */
class JsonCatalogRepositoryTest {

    @TempDir
    Path dataDirectory;

    private static MenuItem latte(String price) {
        return new MenuItem("LATTE", MenuItemType.DRINK, "Латте", new BigDecimal(price), 70, 70, true,
                List.of(Ingredient.ESPRESSO_BEANS, Ingredient.MILK_REGULAR));
    }

    @Test
    void menuItemRoundTrip() {
        JsonMenuItemRepository repository = new JsonMenuItemRepository(dataDirectory);

        repository.save(latte("1300"));
        MenuItem loaded = new JsonMenuItemRepository(dataDirectory).findById("LATTE").orElseThrow();

        assertEquals("Латте", loaded.getName());
        assertEquals(MenuItemType.DRINK, loaded.getType());
        assertEquals(new BigDecimal("1300.00"), loaded.getPrice());
        assertEquals(70, loaded.getCalories());
        assertTrue(loaded.isAvailable());
        assertEquals(List.of(Ingredient.ESPRESSO_BEANS, Ingredient.MILK_REGULAR), loaded.getIngredients());
    }

    @Test
    void menuItemSaveReplacesAndKeepsOrder() {
        JsonMenuItemRepository repository = new JsonMenuItemRepository(dataDirectory);
        repository.save(latte("1300"));
        repository.save(new MenuItem("ESPRESSO", MenuItemType.DRINK, "Эспрессо", new BigDecimal("700"), 5, 30,
                true, List.of(Ingredient.ESPRESSO_BEANS)));

        MenuItem changed = latte("1450.5");
        changed.setAvailable(false);
        repository.save(changed);

        List<MenuItem> all = repository.findAll();
        assertEquals(2, all.size());
        assertEquals("LATTE", all.get(0).getCode());
        assertEquals(new BigDecimal("1450.50"), all.get(0).getPrice());
        assertFalse(all.get(0).isAvailable());

        repository.deleteById("LATTE");
        assertEquals(1, repository.findAll().size());
        assertTrue(repository.findById("LATTE").isEmpty());
    }

    @Test
    void stockRoundTripAndUpdate() {
        JsonStockRepository repository = new JsonStockRepository(dataDirectory);
        repository.save(new StockItem(Ingredient.MILK_OAT, 3000, 600));
        repository.save(new StockItem(Ingredient.CUP_S, 200, 30));

        repository.save(new StockItem(Ingredient.MILK_OAT, 2500, 600));

        JsonStockRepository reopened = new JsonStockRepository(dataDirectory);
        assertEquals(2, reopened.findAll().size());
        StockItem milk = reopened.findById(Ingredient.MILK_OAT).orElseThrow();
        assertEquals(2500, milk.getAmount());
        assertEquals(600, milk.getThreshold());
        assertTrue(reopened.findById(Ingredient.MATCHA).isEmpty());

        reopened.deleteById(Ingredient.CUP_S);
        assertEquals(1, reopened.findAll().size());
    }

    @Test
    void emptyFolderMeansEmptyCatalog() {
        assertTrue(new JsonMenuItemRepository(dataDirectory).findAll().isEmpty());
        assertTrue(new JsonStockRepository(dataDirectory).findAll().isEmpty());
    }
}
