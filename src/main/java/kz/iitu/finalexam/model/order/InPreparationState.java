package kz.iitu.finalexam.model.order;

import java.time.Instant;

/**
 * Бариста готовит заказ: можно только отметить «готов». Отменить уже нельзя — ингредиенты потрачены.
 */
public class InPreparationState extends OrderState {

    @Override
    public OrderStatus getStatus() {
        return OrderStatus.IN_PREPARATION;
    }

    @Override
    public void markReady(Order order, Instant now) {
        order.changeState(new ReadyForPickupState(), now);
    }
}
