package kz.iitu.finalexam.model.order;

// Статус «Preparing»: заказ готовится. Следующий статус — Ready.
public class PreparingState implements OrderState {

    @Override
    public String getName() {
        return PREPARING;
    }

    @Override
    public boolean isActive() {
        return true;
    }

    @Override
    public OrderState next() {
        return new ReadyState();
    }
}
