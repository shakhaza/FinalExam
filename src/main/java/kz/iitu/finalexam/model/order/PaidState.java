package kz.iitu.finalexam.model.order;

import kz.iitu.finalexam.model.inventory.Ingredient;
import kz.iitu.finalexam.model.inventory.Inventory;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Заказ оплачен и ждёт бариста: можно начать готовить (списав ингредиенты) или отменить с возвратом.
 */
public class PaidState extends OrderState {

    @Override
    public OrderStatus getStatus() {
        return OrderStatus.PAID;
    }

    /** Ингредиенты списываются здесь. Если чего-то не хватает — заказ остаётся оплаченным. */
    @Override
    public void startPreparation(Order order, Inventory inventory, UUID baristaId, Instant now) {
        if (!inventory.reserve(order.getRequiredIngredients())) {
            List<Ingredient> missing = inventory.findMissing(order.getRequiredIngredients());
            throw new IllegalStateException("Не хватает ингредиентов: " + names(missing));
        }
        order.assignBarista(baristaId);
        order.changeState(new InPreparationState(), now);
    }

    /** Деньги уже списаны — отмечаем, что нужен возврат (его выполнит сервис заказов). */
    @Override
    public void cancel(Order order, Instant now) {
        order.markRefundDue();
        order.changeState(new CancelledState(), now);
    }

    private static String names(List<Ingredient> ingredients) {
        StringBuilder text = new StringBuilder();
        for (Ingredient ingredient : ingredients) {
            if (text.length() > 0) {
                text.append(", ");
            }
            text.append(ingredient.getDisplayName());
        }
        return text.toString();
    }
}
