package kz.iitu.finalexam.model.order;

// Состояние заказа (паттерн State): каждый статус — отдельный класс,
// который сам знает, активен ли заказ и какой статус будет следующим.
public interface OrderState {
    // Названия статусов, так они хранятся в базе (поля интерфейса всегда public static final)
    String PREPARING = "Preparing";
    String READY = "Ready";

    // Название статуса для экрана и базы
    String getName();

    // true — заказ ещё в работе (экран Orders), false — готов (экран History)
    boolean isActive();

    // Следующий статус заказа
    OrderState next();
}
