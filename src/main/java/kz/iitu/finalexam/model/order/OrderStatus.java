package kz.iitu.finalexam.model.order;

/**
 * Статус заказа — название состояния для интерфейса и хранения.
 */
public enum OrderStatus {
    CREATED("Создан"),
    PAID("Оплачен"),
    IN_PREPARATION("Готовится"),
    READY_FOR_PICKUP("Готов к выдаче"),
    COMPLETED("Выдан"),
    CANCELLED("Отменён");

    private final String displayName;

    OrderStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
