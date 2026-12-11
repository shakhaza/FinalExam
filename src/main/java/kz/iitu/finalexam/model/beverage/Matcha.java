package kz.iitu.finalexam.model.beverage;

import kz.iitu.finalexam.model.inventory.Ingredient;

import java.util.HashMap;
import java.util.Map;

/**
 * Матча-латте: порошок матча и молоко (вид молока выбирает клиент).
 */
public class Matcha extends BaseBeverage {

    public Matcha(MenuItem menuItem) {
        super(menuItem);
    }

    @Override
    public boolean needsMilk() {
        return true;
    }

    @Override
    public Map<Ingredient, Integer> getIngredients() {
        Map<Ingredient, Integer> recipe = new HashMap<>();
        recipe.put(Ingredient.MATCHA, 4);
        return recipe;
    }
}
