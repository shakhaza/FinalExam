package kz.iitu.finalexam.model.beverage;

import kz.iitu.finalexam.model.inventory.Ingredient;

import java.util.Map;

/**
 * Сироп (карамель / ваниль / лесной орех). Сиропов может быть несколько — это просто несколько слоёв.
 */
public class SyrupDecorator extends AddOnDecorator {

    /** Порция сиропа, мл. */
    public static final int PORTION_ML = 20;

    private final SyrupType syrupType;

    public SyrupDecorator(Beverage inner, SyrupType syrupType, MenuItem menuItem) {
        super(inner, menuItem);
        this.syrupType = syrupType;
    }

    @Override
    public String getName() {
        return inner.getName() + ", " + syrupType.getLabel();
    }

    @Override
    public Map<Ingredient, Integer> getIngredients() {
        return innerIngredientsPlus(syrupType.getIngredient(), PORTION_ML);
    }
}
