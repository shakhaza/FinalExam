package kz.iitu.finalexam.model.beverage;

import kz.iitu.finalexam.model.inventory.Ingredient;

import java.util.HashMap;
import java.util.Map;

/**
 * Американо: шот эспрессо, разбавленный водой (вода не учитывается на складе).
 */
public class Americano extends BaseBeverage {

    public Americano(MenuItem menuItem) {
        super(menuItem);
    }

    @Override
    public Map<Ingredient, Integer> getIngredients() {
        Map<Ingredient, Integer> recipe = new HashMap<>();
        recipe.put(Ingredient.ESPRESSO_BEANS, ESPRESSO_SHOT_GRAMS);
        return recipe;
    }
}
