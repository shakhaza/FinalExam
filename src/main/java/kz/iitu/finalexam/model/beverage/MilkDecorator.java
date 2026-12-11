package kz.iitu.finalexam.model.beverage;

import kz.iitu.finalexam.model.inventory.Ingredient;

import java.util.Map;

/**
 * Молоко (обычное / овсяное / кокосовое): добавляет порцию молока, его цену, калории и время.
 */
public class MilkDecorator extends AddOnDecorator {

    /** Порция молока, мл. */
    public static final int PORTION_ML = 150;

    private final MilkType milkType;

    public MilkDecorator(Beverage inner, MilkType milkType, MenuItem menuItem) {
        super(inner, menuItem);
        this.milkType = milkType;
    }

    @Override
    public String getName() {
        return inner.getName() + ", " + milkType.getLabel();
    }

    @Override
    public Map<Ingredient, Integer> getIngredients() {
        return innerIngredientsPlus(milkType.getIngredient(), PORTION_ML);
    }
}
