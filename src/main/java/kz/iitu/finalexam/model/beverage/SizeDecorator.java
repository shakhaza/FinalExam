package kz.iitu.finalexam.model.beverage;

import kz.iitu.finalexam.model.inventory.Ingredient;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

/**
 * Размер S / M / L: умножает цену, калории и ингредиенты внутреннего напитка
 * (×1.0 / ×1.3 / ×1.6) и добавляет стаканчик нужного размера. Время приготовления не меняется.
 */
public class SizeDecorator extends BeverageDecorator {

    private final Size size;

    public SizeDecorator(Beverage inner, Size size) {
        super(inner);
        this.size = size;
    }

    public Size getSize() {
        return size;
    }

    @Override
    public String getName() {
        return inner.getName() + " " + size.name();
    }

    @Override
    public BigDecimal getPrice() {
        return size.scale(inner.getPrice());
    }

    @Override
    public int getCalories() {
        return size.scale(inner.getCalories());
    }

    @Override
    public Map<Ingredient, Integer> getIngredients() {
        Map<Ingredient, Integer> result = new HashMap<>();
        for (Map.Entry<Ingredient, Integer> entry : inner.getIngredients().entrySet()) {
            result.put(entry.getKey(), size.scale(entry.getValue()));
        }
        result.put(size.getCup(), result.getOrDefault(size.getCup(), 0) + 1);
        return result;
    }
}
