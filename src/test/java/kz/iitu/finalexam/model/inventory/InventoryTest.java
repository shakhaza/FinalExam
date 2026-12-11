package kz.iitu.finalexam.model.inventory;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InventoryTest {

    private Inventory inventory;
    private RecordingObserver observer;

    @BeforeEach
    void createInventory() {
        List<StockItem> items = new ArrayList<>();
        items.add(new StockItem(Ingredient.ESPRESSO_BEANS, 100, 30));
        items.add(new StockItem(Ingredient.MILK_OAT, 300, 100));
        items.add(new StockItem(Ingredient.CUP_S, 2, 1));
        inventory = new Inventory(items);
        observer = new RecordingObserver();
        inventory.addObserver(observer);
    }

    private static Map<Ingredient, Integer> recipe(Ingredient ingredient, int amount) {
        Map<Ingredient, Integer> recipe = new HashMap<>();
        recipe.put(ingredient, amount);
        return recipe;
    }

    @Test
    void canFulfillChecksEveryIngredient() {
        Map<Ingredient, Integer> recipe = recipe(Ingredient.ESPRESSO_BEANS, 100);
        recipe.put(Ingredient.MILK_OAT, 150);

        assertTrue(inventory.canFulfill(recipe));
        recipe.put(Ingredient.MILK_OAT, 301);
        assertFalse(inventory.canFulfill(recipe));
        assertEquals(List.of(Ingredient.MILK_OAT), inventory.findMissing(recipe));
    }

    @Test
    void unknownIngredientCountsAsMissing() {
        assertEquals(0, inventory.getAmount(Ingredient.MATCHA));
        assertFalse(inventory.canFulfill(recipe(Ingredient.MATCHA, 1)));
    }

    @Test
    void reserveTakesEverythingWhenEnough() {
        Map<Ingredient, Integer> recipe = recipe(Ingredient.ESPRESSO_BEANS, 20);
        recipe.put(Ingredient.MILK_OAT, 150);

        assertTrue(inventory.reserve(recipe));

        assertEquals(80, inventory.getAmount(Ingredient.ESPRESSO_BEANS));
        assertEquals(150, inventory.getAmount(Ingredient.MILK_OAT));
    }

    @Test
    void reserveTakesNothingWhenSomethingIsMissing() {
        Map<Ingredient, Integer> recipe = recipe(Ingredient.ESPRESSO_BEANS, 20);
        recipe.put(Ingredient.MILK_OAT, 1000);

        assertFalse(inventory.reserve(recipe));

        assertEquals(100, inventory.getAmount(Ingredient.ESPRESSO_BEANS));
        assertEquals(300, inventory.getAmount(Ingredient.MILK_OAT));
        assertTrue(observer.events.isEmpty());
    }

    @Test
    void lowStockIsReportedOnceWhenCrossingThreshold() {
        inventory.reserve(recipe(Ingredient.ESPRESSO_BEANS, 70)); // 30 — ровно порог, ещё не «мало»
        assertTrue(observer.events.isEmpty());

        inventory.reserve(recipe(Ingredient.ESPRESSO_BEANS, 1)); // 29 — ниже порога
        inventory.reserve(recipe(Ingredient.ESPRESSO_BEANS, 1)); // 28 — уже было «мало», повтора нет

        assertEquals(List.of("low ESPRESSO_BEANS 29"), observer.events);
    }

    @Test
    void zeroIsReportedAsOutOfStock() {
        inventory.reserve(recipe(Ingredient.CUP_S, 2));

        assertEquals(List.of("out CUP_S"), observer.events);
    }

    @Test
    void restockAddsAndNotifies() {
        inventory.restock(Ingredient.MILK_OAT, 200);
        inventory.restock(Ingredient.MATCHA, 50); // ингредиента не было на складе — появится

        assertEquals(500, inventory.getAmount(Ingredient.MILK_OAT));
        assertEquals(50, inventory.getAmount(Ingredient.MATCHA));
        assertEquals(List.of("restocked MILK_OAT 500", "restocked MATCHA 50"), observer.events);
    }

    @Test
    void restockNeedsPositiveQuantity() {
        assertThrows(IllegalArgumentException.class, () -> inventory.restock(Ingredient.MILK_OAT, 0));
        assertThrows(IllegalArgumentException.class, () -> inventory.restock(Ingredient.MILK_OAT, -5));
    }

    @Test
    void newObserverLearnsAboutEmptyIngredients() {
        inventory.reserve(recipe(Ingredient.CUP_S, 2));
        RecordingObserver late = new RecordingObserver();

        inventory.addObserver(late);

        assertEquals(List.of("out CUP_S"), late.events);
    }

    @Test
    void parallelReservesNeverOversell() throws InterruptedException {
        // 100 г зёрен, 10 потоков по 20 попыток взять 1 г — ровно 100 успехов, остаток 0
        AtomicInteger successes = new AtomicInteger();
        List<Thread> threads = new ArrayList<>();
        for (int t = 0; t < 10; t++) {
            Thread thread = new Thread(() -> {
                for (int i = 0; i < 20; i++) {
                    if (inventory.reserve(recipe(Ingredient.ESPRESSO_BEANS, 1))) {
                        successes.incrementAndGet();
                    }
                }
            });
            threads.add(thread);
            thread.start();
        }
        for (Thread thread : threads) {
            thread.join();
        }

        assertEquals(100, successes.get());
        assertEquals(0, inventory.getAmount(Ingredient.ESPRESSO_BEANS));
    }

    @Test
    void eventLogWritesReadableMessages() {
        StockEventLog log = new StockEventLog();
        inventory.addObserver(log);

        inventory.reserve(recipe(Ingredient.MILK_OAT, 250));
        inventory.reserve(recipe(Ingredient.CUP_S, 2));
        inventory.restock(Ingredient.CUP_S, 100);

        assertEquals(List.of(
                "Заканчивается: Молоко овсяное — осталось 50 мл (порог 100)",
                "Закончилось: Стаканчик S",
                "Пополнено: Стаканчик S — теперь 100 шт"), log.getMessages());
    }

    @Test
    void stockItemRejectsNegativeValues() {
        assertThrows(IllegalArgumentException.class, () -> new StockItem(Ingredient.CUP_L, -1, 0));
        assertThrows(IllegalArgumentException.class, () -> new StockItem(Ingredient.CUP_L, 0, -1));
    }

    /** Подписчик, который просто записывает события. */
    private static class RecordingObserver implements StockObserver {
        final List<String> events = new ArrayList<>();

        @Override
        public void onLowStock(LowStockEvent event) {
            events.add("low " + event.getIngredient() + " " + event.getRemaining());
        }

        @Override
        public void onOutOfStock(OutOfStockEvent event) {
            events.add("out " + event.getIngredient());
        }

        @Override
        public void onRestocked(Ingredient ingredient, int amount) {
            events.add("restocked " + ingredient + " " + amount);
        }
    }
}
