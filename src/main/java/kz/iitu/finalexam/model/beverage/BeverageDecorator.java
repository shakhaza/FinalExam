package kz.iitu.finalexam.model.beverage;

import kz.iitu.finalexam.model.inventory.Ingredient;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

/**
 * Паттерн Decorator: добавка оборачивает другой напиток и сама тоже является напитком.
 * По умолчанию всё берётся у внутреннего напитка; каждая добавка меняет только то, что добавляет.
 */
public abstract class BeverageDecorator implements Beverage {

    protected final Beverage inner;

    protected BeverageDecorator(Beverage inner) {
        if (inner == null) {
            throw new IllegalArgumentException("Добавке нужен напиток, который она оборачивает");
        }
        this.inner = inner;
    }

    @Override
    public String getName() {
        return inner.getName();
    }

    @Override
    public BigDecimal getPrice() {
        return inner.getPrice();
    }

    @Override
    public int getCalories() {
        return inner.getCalories();
    }

    @Override
    public int getPrepTimeSeconds() {
        return inner.getPrepTimeSeconds();
    }

    @Override
    public Map<Ingredient, Integer> getIngredients() {
        return inner.getIngredients();
    }

    /** Ингредиенты внутреннего напитка плюс ещё amount ингредиента ingredient. */
    protected Map<Ingredient, Integer> innerIngredientsPlus(Ingredient ingredient, int amount) {
        Map<Ingredient, Integer> result = new HashMap<>(inner.getIngredients());
        result.put(ingredient, result.getOrDefault(ingredient, 0) + amount);
        return result;
    }
}
