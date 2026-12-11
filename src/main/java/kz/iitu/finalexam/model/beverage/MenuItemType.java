package kz.iitu.finalexam.model.beverage;

/**
 * Вид позиции меню.
 */
public enum MenuItemType {
    DRINK("Напиток"),
    MILK("Молоко"),
    SYRUP("Сироп"),
    EXTRA_SHOT("Доп. шот");

    private final String displayName;

    MenuItemType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
