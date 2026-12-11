package kz.iitu.finalexam.model.beverage;

import kz.iitu.finalexam.model.inventory.Ingredient;

import java.math.BigDecimal;
import java.util.Map;

/**
 * Базовый напиток — «сердцевина», которую оборачивают декораторы.
 * Название, цена, калории и время берутся из позиции меню, рецепт задаёт каждый напиток сам.
 */
public abstract class BaseBeverage implements Beverage {

    /** Порция зёрен на один шот эспрессо, г. */
    public static final int ESPRESSO_SHOT_GRAMS = 9;

    private final MenuItem menuItem;

    protected BaseBeverage(MenuItem menuItem) {
        this.menuItem = menuItem;
    }

    public MenuItem getMenuItem() {
        return menuItem;
    }

    /** Нужно ли напитку молоко (если клиент не выбрал — добавится обычное). */
    public boolean needsMilk() {
        return false;
    }

    @Override
    public String getName() {
        return menuItem.getName();
    }

    @Override
    public BigDecimal getPrice() {
        return menuItem.getPrice();
    }

    @Override
    public int getCalories() {
        return menuItem.getCalories();
    }

    @Override
    public int getPrepTimeSeconds() {
        return menuItem.getPrepTimeSeconds();
    }

    /** Рецепт: каждый вызов возвращает новую карту, которую можно спокойно менять. */
    @Override
    public abstract Map<Ingredient, Integer> getIngredients();
}
