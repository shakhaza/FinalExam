package kz.iitu.finalexam.model.beverage;

import kz.iitu.finalexam.model.inventory.Ingredient;

/**
 * Вид молока: код позиции меню (там цена), подпись в названии напитка и ингредиент склада.
 */
public enum MilkType {
    REGULAR("MILK_REGULAR", "обычное молоко", Ingredient.MILK_REGULAR),
    OAT("MILK_OAT", "овсяное молоко", Ingredient.MILK_OAT),
    COCONUT("MILK_COCONUT", "кокосовое молоко", Ingredient.MILK_COCONUT);

    private final String menuCode;
    private final String label;
    private final Ingredient ingredient;

    MilkType(String menuCode, String label, Ingredient ingredient) {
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
