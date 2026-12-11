package kz.iitu.finalexam.model.beverage;

import kz.iitu.finalexam.model.inventory.Ingredient;
import kz.iitu.finalexam.model.inventory.Inventory;
import kz.iitu.finalexam.testsupport.TestCatalog;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Меню как подписчик склада и фабрика напитков, которая не собирает недоступные позиции.
 */
class MenuTest {

    private final Inventory inventory = TestCatalog.inventory();
    private final Menu menu = TestCatalog.menuWatching(inventory);
    private final BeverageFactory factory = new BeverageFactory(menu);

    private void useUp(Ingredient ingredient) {
        inventory.reserve(Map.of(ingredient, inventory.getAmount(ingredient)));
    }

    @Test
    void itemsWithoutIngredientAreBlocked() {
        useUp(Ingredient.ESPRESSO_BEANS);

        assertFalse(menu.getItem("LATTE").isOrderable());
        assertFalse(menu.getItem("EXTRA_SHOT").isOrderable());
        assertTrue(menu.getItem("MATCHA").isOrderable());
        IllegalStateException error = assertThrows(IllegalStateException.class,
                () -> factory.newDrink("LATTE").build());
        assertEquals("Сейчас нельзя заказать: Латте", error.getMessage());
    }

    @Test
    void restockUnblocksItems() {
        useUp(Ingredient.ESPRESSO_BEANS);

        inventory.restock(Ingredient.ESPRESSO_BEANS, 500);

        assertTrue(menu.getItem("LATTE").isOrderable());
        assertDoesNotThrow(() -> factory.newDrink("LATTE").build());
    }

    @Test
    void missingModifierBlocksOnlyThatModifier() {
        useUp(Ingredient.MILK_OAT);

        assertFalse(menu.getItem("MILK_OAT").isOrderable());
        assertThrows(IllegalStateException.class, () -> factory.newDrink("LATTE").milk(MilkType.OAT).build());
        assertDoesNotThrow(() -> factory.newDrink("LATTE").milk(MilkType.COCONUT).build());
    }

    @Test
    void missingCupsBlockOnlyThatSize() {
        useUp(Ingredient.CUP_L);

        assertFalse(menu.isInStock(Ingredient.CUP_L));
        assertThrows(IllegalStateException.class, () -> factory.newDrink("ESPRESSO").size(Size.L).build());
        assertDoesNotThrow(() -> factory.newDrink("ESPRESSO").size(Size.M).build());
    }

    @Test
    void adminSwitchedOffItemCannotBeOrdered() {
        menu.getItem("SYRUP_HAZELNUT").setAvailable(false);

        assertFalse(menu.getItem("SYRUP_HAZELNUT").isOrderable());
        assertTrue(menu.getItem("SYRUP_HAZELNUT").isInStock());
        assertThrows(IllegalStateException.class,
                () -> factory.newDrink("LATTE").syrup(SyrupType.HAZELNUT).build());
    }

    @Test
    void unknownOrWrongCodesAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> factory.newDrink("MOCHA"));
        assertThrows(IllegalArgumentException.class, () -> factory.newDrink("MILK_OAT"));
    }

    @Test
    void itemsCanBeListedByType() {
        assertEquals(6, menu.getItems(MenuItemType.DRINK).size());
        assertEquals(3, menu.getItems(MenuItemType.MILK).size());
        assertEquals(3, menu.getItems(MenuItemType.SYRUP).size());
        assertEquals(13, menu.getItems().size());
    }

    @Test
    void menuItemValidatesPrice() {
        MenuItem item = menu.getItem("LATTE");

        assertThrows(IllegalArgumentException.class, () -> item.setPrice(new BigDecimal("-1")));
        assertThrows(IllegalArgumentException.class, () -> item.setPrice(new BigDecimal("1.005")));
        item.setPrice(new BigDecimal("1450.5"));
        assertEquals(new BigDecimal("1450.50"), item.getPrice());
        assertThrows(IllegalArgumentException.class, () -> new MenuItem("", MenuItemType.DRINK, "Без кода",
                BigDecimal.ONE, 0, 0, true, List.of()));
    }
}
