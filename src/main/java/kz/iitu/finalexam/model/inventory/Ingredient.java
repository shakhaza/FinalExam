package kz.iitu.finalexam.model.inventory;

/**
 * Ингредиент склада: название для интерфейса и единица измерения остатка.
 */
public enum Ingredient {
    ESPRESSO_BEANS("Зёрна для эспрессо", "г"),
    FILTER_BEANS("Зёрна для фильтра", "г"),
    MATCHA("Матча", "г"),
    MILK_REGULAR("Молоко обычное", "мл"),
    MILK_OAT("Молоко овсяное", "мл"),
    MILK_COCONUT("Молоко кокосовое", "мл"),
    SYRUP_CARAMEL("Сироп карамельный", "мл"),
    SYRUP_VANILLA("Сироп ванильный", "мл"),
    SYRUP_HAZELNUT("Сироп «Лесной орех»", "мл"),
    CUP_S("Стаканчик S", "шт"),
    CUP_M("Стаканчик M", "шт"),
    CUP_L("Стаканчик L", "шт");

    private final String displayName;
    private final String unit;

    Ingredient(String displayName, String unit) {
        this.displayName = displayName;
        this.unit = unit;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getUnit() {
        return unit;
    }
}
