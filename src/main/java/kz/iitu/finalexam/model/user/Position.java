package kz.iitu.finalexam.model.user;

/**
 * Должность сотрудника или администратора.
 */
public enum Position {
    BARISTA("Бариста"),
    CASHIER("Кассир"),
    MANAGER("Управляющий");

    private final String displayName;

    Position(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
