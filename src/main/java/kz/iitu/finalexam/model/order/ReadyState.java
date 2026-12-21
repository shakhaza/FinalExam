package kz.iitu.finalexam.model.order;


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
