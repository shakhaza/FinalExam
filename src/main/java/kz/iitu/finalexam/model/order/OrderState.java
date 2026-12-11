package kz.iitu.finalexam.model.order;

import kz.iitu.finalexam.model.inventory.Inventory;

import java.time.Instant;
import java.util.UUID;

/**
 * Паттерн State: состояние заказа. Каждое состояние — отдельный класс, который разрешает
 * только свои переходы; всё остальное по умолчанию запрещено (IllegalStateException).
 * Так в коде нет длинного switch по статусу — заказ просто передаёт действие своему состоянию.
 */
public abstract class OrderState {

    public abstract OrderStatus getStatus();

    public void pay(Order order, Instant now) {
        throw notAllowed("оплатить");
    }

    public void startPreparation(Order order, Inventory inventory, UUID baristaId, Instant now) {
        throw notAllowed("начать готовить");
    }

    public void markReady(Order order, Instant now) {
        throw notAllowed("отметить готовым");
    }

    public void complete(Order order, Instant now) {
        throw notAllowed("выдать");
    }

    public void cancel(Order order, Instant now) {
        throw notAllowed("отменить");
    }

    private IllegalStateException notAllowed(String action) {
        return new IllegalStateException("Нельзя " + action + " заказ в статусе «"
                + getStatus().getDisplayName() + "»");
    }
}
