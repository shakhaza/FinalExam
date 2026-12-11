package kz.iitu.finalexam.model.beverage;

import kz.iitu.finalexam.model.inventory.Ingredient;

import java.util.HashMap;
import java.util.Map;

/**
 * Фильтр-кофе: заваривается из отдельных зёрен для фильтра.
 */
public class FilterCoffee extends BaseBeverage {

    public FilterCoffee(MenuItem menuItem) {
        super(menuItem);
    }

    @Override
    public Map<Ingredient, Integer> getIngredients() {
        Map<Ingredient, Integer> recipe = new HashMap<>();
        recipe.put(Ingredient.FILTER_BEANS, 15);
        return recipe;
    }
}
