package kz.iitu.finalexam.model.beverage;

import kz.iitu.finalexam.model.inventory.Ingredient;

import java.util.HashMap;
import java.util.Map;

/**
 * Капучино: шот эспрессо и молоко (вид молока выбирает клиент).
 */
public class Cappuccino extends BaseBeverage {

    public Cappuccino(MenuItem menuItem) {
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
