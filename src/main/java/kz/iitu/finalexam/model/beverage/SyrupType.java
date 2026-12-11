package kz.iitu.finalexam.model.beverage;

import kz.iitu.finalexam.model.inventory.Ingredient;

/**
 * Вид сиропа: код позиции меню (там цена), подпись в названии напитка и ингредиент склада.
 */
public enum SyrupType {
    CARAMEL("SYRUP_CARAMEL", "карамель", Ingredient.SYRUP_CARAMEL),
    VANILLA("SYRUP_VANILLA", "ваниль", Ingredient.SYRUP_VANILLA),
    HAZELNUT("SYRUP_HAZELNUT", "лесной орех", Ingredient.SYRUP_HAZELNUT);

    private final String menuCode;
    private final String label;
    private final Ingredient ingredient;

    SyrupType(String menuCode, String label, Ingredient ingredient) {
        this.menuCode = menuCode;
        this.label = label;
        this.ingredient = ingredient;
    }

    public String getMenuCode() {
        return menuCode;
    }

    public String getLabel() {
        return label;
    }

    public Ingredient getIngredient() {
        return ingredient;
    }
}
