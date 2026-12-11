package kz.iitu.finalexam.model.order;

/**
 * Приоритет заказа в очереди бариста.
 */
public enum OrderPriority {
    NORMAL("Обычный"),
    VIP("VIP"),
    MOBILE_PREORDER("Предзаказ");

    private final String displayName;

    OrderPriority(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
