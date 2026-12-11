package kz.iitu.finalexam.model.order;

/**
 * Заказ выдан — конечное состояние, переходов нет.
 */
public class CompletedState extends OrderState {

    @Override
    public OrderStatus getStatus() {
        return OrderStatus.COMPLETED;
    }
}
