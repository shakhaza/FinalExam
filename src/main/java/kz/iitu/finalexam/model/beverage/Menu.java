package kz.iitu.finalexam.model.beverage;

import kz.iitu.finalexam.model.inventory.Ingredient;
import kz.iitu.finalexam.model.inventory.LowStockEvent;
import kz.iitu.finalexam.model.inventory.OutOfStockEvent;
import kz.iitu.finalexam.model.inventory.StockObserver;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Меню: все позиции по коду. Подписчик склада (Observer): когда ингредиент заканчивается,
 * меню блокирует позиции, которым он нужен, а после пополнения — снова открывает их.
 */
public class Menu implements StockObserver {

    private final Map<String, MenuItem> itemsByCode = new LinkedHashMap<>();
    private final Set<Ingredient> outOfStock = EnumSet.noneOf(Ingredient.class);

    public Menu(List<MenuItem> items) {
        for (MenuItem item : items) {
            itemsByCode.put(item.getCode(), item);
        }
    }

    /** Позиция по коду; неизвестный код — ошибка. */
    public synchronized MenuItem getItem(String code) {
        MenuItem item = itemsByCode.get(code);
        if (item == null) {
            throw new IllegalArgumentException("В меню нет позиции " + code);
        }
        return item;
    }

    public synchronized List<MenuItem> getItems() {
        return new ArrayList<>(itemsByCode.values());
    }

    public synchronized List<MenuItem> getItems(MenuItemType type) {
        List<MenuItem> result = new ArrayList<>();
        for (MenuItem item : itemsByCode.values()) {
            if (item.getType() == type) {
                result.add(item);
            }
        }
        return result;
    }

    /** Есть ли ингредиент на складе (нужно, например, для стаканчиков разных размеров). */
    public synchronized boolean isInStock(Ingredient ingredient) {
        return !outOfStock.contains(ingredient);
    }

    @Override
    public void onLowStock(LowStockEvent event) {
        // ингредиент ещё есть — позиции не блокируем
    }

    @Override
    public synchronized void onOutOfStock(OutOfStockEvent event) {
        outOfStock.add(event.getIngredient());
        refreshStockFlags();
    }

    @Override
    public synchronized void onRestocked(Ingredient ingredient, int amount) {
        outOfStock.remove(ingredient);
        refreshStockFlags();
    }

    /** Позиция в наличии, если ни один её ингредиент не закончился. */
    private void refreshStockFlags() {
        for (MenuItem item : itemsByCode.values()) {
            boolean allPresent = true;
            for (Ingredient ingredient : item.getIngredients()) {
                if (outOfStock.contains(ingredient)) {
                    allPresent = false;
                }
            }
            item.setInStock(allPresent);
        }
    }
}
