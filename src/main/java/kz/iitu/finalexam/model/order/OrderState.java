package kz.iitu.finalexam.model.order;


public interface OrderState {

    String PREPARING = "Preparing";
    String READY = "Ready";

    String getName();
    boolean isActive();
    OrderState next();
}
