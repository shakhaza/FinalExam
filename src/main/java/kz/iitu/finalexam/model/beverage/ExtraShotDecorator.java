package kz.iitu.finalexam.model.beverage;

import kz.iitu.finalexam.model.inventory.Ingredient;

import java.util.Map;

/**
 * Дополнительный шот эспрессо: ещё порция зёрен, цена, калории и время.
 */
public class ExtraShotDecorator extends AddOnDecorator {

    public ExtraShotDecorator(Beverage inner, MenuItem menuItem) {
        super(inner, menuItem);
    }

    @Override
    public String getName() {
        return inner.getName() + ", доп. шот";
    }

    @Override
    public Map<Ingredient, Integer> getIngredients() {
        return innerIngredientsPlus(Ingredient.ESPRESSO_BEANS, BaseBeverage.ESPRESSO_SHOT_GRAMS);
    }
}
