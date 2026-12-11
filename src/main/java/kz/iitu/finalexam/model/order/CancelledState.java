package kz.iitu.finalexam.model.order;

/**
 * Заказ отменён — конечное состояние, переходов нет.
 */
public class CancelledState extends OrderState {

    @Override
    public OrderStatus getStatus() {
        return OrderStatus.CANCELLED;
    }
}
