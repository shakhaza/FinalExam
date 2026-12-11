package kz.iitu.finalexam.model.inventory;

/**
 * Паттерн Observer: подписчик склада. Склад сам сообщает подписчикам об изменениях,
 * а подписчики (журнал, меню, интерфейс) решают, что с этим делать.
 */
public interface StockObserver {

    /** Остаток опустился ниже порога. */
    void onLowStock(LowStockEvent event);

    /** Ингредиент закончился (остаток 0). */
    void onOutOfStock(OutOfStockEvent event);

    /** Ингредиент пополнили; amount — новый остаток. */
    void onRestocked(Ingredient ingredient, int amount);
}
