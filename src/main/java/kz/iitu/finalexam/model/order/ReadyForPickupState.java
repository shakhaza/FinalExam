package kz.iitu.finalexam.model.order;

import java.time.Instant;

/**
 * Заказ готов и ждёт на выдаче: можно только выдать клиенту.
 */
public class ReadyForPickupState extends OrderState {

    @Override
    public OrderStatus getStatus() {
        return OrderStatus.READY_FOR_PICKUP;
    }

    @Override
    public void complete(Order order, Instant now) {
        order.changeState(new CompletedState(), now);
    }
}
