package kz.iitu.finalexam.model.order;

// Статус «Ready»: заказ готов. Это последний статус, дальше переходить некуда.
public class ReadyState implements OrderState {

    @Override
    public String getName() {
        return READY;
    }

    @Override
    public boolean isActive() {
        return false;
    }

    @Override
    public OrderState next() {
        throw new IllegalStateException("The order is already ready");
    }
}
