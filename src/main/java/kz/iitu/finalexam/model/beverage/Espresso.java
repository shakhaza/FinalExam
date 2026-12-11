package kz.iitu.finalexam.model.beverage;

import kz.iitu.finalexam.model.inventory.Ingredient;

import java.util.HashMap;
import java.util.Map;

/**
 * Эспрессо: один шот.
 */
public class Espresso extends BaseBeverage {

    public Espresso(MenuItem menuItem) {
        super(menuItem);
    }

    @Override
    public Map<Ingredient, Integer> getIngredients() {
        Map<Ingredient, Integer> recipe = new HashMap<>();
        recipe.put(Ingredient.ESPRESSO_BEANS, ESPRESSO_SHOT_GRAMS);
        return recipe;
    }
}
