package kz.iitu.finalexam.model.inventory;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Склад: остатки ингредиентов. Паттерн Observer — после каждого изменения склад
 * оповещает подписчиков ({@link StockObserver}) о нехватке, нуле и пополнении.
 * Методы synchronized: заказы может списывать несколько бариста одновременно,
 * и проверка «хватает ли» и само списание не должны перемешаться между потоками.
 */
public class Inventory {

    private final Map<Ingredient, StockItem> items = new EnumMap<>(Ingredient.class);
    private final List<StockObserver> observers = new ArrayList<>();

    public Inventory(List<StockItem> stockItems) {
        for (StockItem item : stockItems) {
            items.put(item.getIngredient(), item);
        }
    }

    /** Подписать наблюдателя. Он сразу узнаёт, какие ингредиенты уже закончились. */
    public synchronized void addObserver(StockObserver observer) {
        observers.add(observer);
        for (StockItem item : items.values()) {
            if (item.getAmount() == 0) {
                observer.onOutOfStock(new OutOfStockEvent(item.getIngredient()));
            }
        }
    }

    public synchronized int getAmount(Ingredient ingredient) {
        StockItem item = items.get(ingredient);
        return item == null ? 0 : item.getAmount();
    }

    /** Все позиции склада (для экрана склада и для сохранения). */
    public synchronized List<StockItem> getItems() {
        return new ArrayList<>(items.values());
    }

    /** Хватит ли остатков на рецепт: ингредиент → количество. */
    public synchronized boolean canFulfill(Map<Ingredient, Integer> required) {
        return findMissing(required).isEmpty();
    }

    /** Каких ингредиентов не хватает на рецепт; пустой список — хватает всего. */
    public synchronized List<Ingredient> findMissing(Map<Ingredient, Integer> required) {
        List<Ingredient> missing = new ArrayList<>();
        for (Map.Entry<Ingredient, Integer> entry : required.entrySet()) {
            if (getAmount(entry.getKey()) < entry.getValue()) {
                missing.add(entry.getKey());
            }
        }
        return missing;
    }

    /**
     * Списать всё или ничего: сначала проверяем все ингредиенты, и только если хватает
     * каждого — списываем. Возвращает false, если чего-то не хватило (склад не изменился).
     */
    public synchronized boolean reserve(Map<Ingredient, Integer> required) {
        if (!canFulfill(required)) {
            return false;
        }
        for (Map.Entry<Ingredient, Integer> entry : required.entrySet()) {
            StockItem item = items.get(entry.getKey());
            boolean wasLow = item.isLow();
            item.take(entry.getValue());
            notifyAfterTaking(item, wasLow);
        }
        return true;
    }

    /** Пополнить склад (право проверяет сервис — это может только администратор). */
    public synchronized void restock(Ingredient ingredient, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Количество для пополнения должно быть больше нуля");
        }
        StockItem item = items.get(ingredient);
        if (item == null) {
            item = new StockItem(ingredient, 0, 0);
            items.put(ingredient, item);
        }
        item.add(quantity);
        for (StockObserver observer : observers) {
            observer.onRestocked(ingredient, item.getAmount());
        }
    }

    /** Событие «закончилось» — при нуле; «мало» — только в момент, когда остаток впервые опустился ниже порога. */
    private void notifyAfterTaking(StockItem item, boolean wasLow) {
        for (StockObserver observer : observers) {
            if (item.getAmount() == 0) {
                observer.onOutOfStock(new OutOfStockEvent(item.getIngredient()));
            } else if (item.isLow() && !wasLow) {
                observer.onLowStock(new LowStockEvent(item.getIngredient(), item.getAmount(), item.getThreshold()));
            }
        }
    }
}
