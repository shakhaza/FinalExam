package kz.iitu.finalexam.model.inventory;

import java.util.ArrayList;
import java.util.List;

/**
 * Журнал событий склада — один из подписчиков склада (Observer).
 * Хранит понятные сообщения, которые потом покажет экран склада.
 */
public class StockEventLog implements StockObserver {

    private final List<String> messages = new ArrayList<>();

    @Override
    public synchronized void onLowStock(LowStockEvent event) {
        Ingredient ingredient = event.getIngredient();
        messages.add("Заканчивается: " + ingredient.getDisplayName() + " — осталось " + event.getRemaining()
                + " " + ingredient.getUnit() + " (порог " + event.getThreshold() + ")");
    }

    @Override
    public synchronized void onOutOfStock(OutOfStockEvent event) {
        messages.add("Закончилось: " + event.getIngredient().getDisplayName());
    }

    @Override
    public synchronized void onRestocked(Ingredient ingredient, int amount) {
        messages.add("Пополнено: " + ingredient.getDisplayName() + " — теперь " + amount + " " + ingredient.getUnit());
    }

    public synchronized List<String> getMessages() {
        return new ArrayList<>(messages);
    }
}
