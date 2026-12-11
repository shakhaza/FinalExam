package kz.iitu.finalexam.model.order;

import java.time.Instant;

/**
 * Заказ создан, но не оплачен: можно оплатить или отменить (без возврата — платить было нечего).
 */
public class CreatedState extends OrderState {

    @Override
    public OrderStatus getStatus() {
        return OrderStatus.CREATED;
    }

    @Override
    public void pay(Order order, Instant now) {
        order.changeState(new PaidState(), now);
    }

    @Override
    public void cancel(Order order, Instant now) {
        order.changeState(new CancelledState(), now);
    }
}
