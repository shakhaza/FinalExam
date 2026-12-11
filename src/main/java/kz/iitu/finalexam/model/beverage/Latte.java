package kz.iitu.finalexam.model.beverage;

import kz.iitu.finalexam.model.inventory.Ingredient;

import java.util.HashMap;
import java.util.Map;

/**
 * Латте: шот эспрессо и много молока (вид молока выбирает клиент).
 */
public class Latte extends BaseBeverage {

    public Latte(MenuItem menuItem) {
        super(menuItem);
    }

    @Override
    public boolean needsMilk() {
        return true;
    }

    @Override
    public Map<Ingredient, Integer> getIngredients() {
        Map<Ingredient, Integer> recipe = new HashMap<>();
        recipe.put(Ingredient.ESPRESSO_BEANS, ESPRESSO_SHOT_GRAMS);
        return recipe;
    }
}
