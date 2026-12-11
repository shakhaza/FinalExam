package kz.iitu.finalexam.model.beverage;

import kz.iitu.finalexam.model.inventory.Ingredient;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Размер напитка: множитель цены и ингредиентов и стаканчик своего размера.
 */
public enum Size {
    S(new BigDecimal("1.0"), Ingredient.CUP_S),
    M(new BigDecimal("1.3"), Ingredient.CUP_M),
    L(new BigDecimal("1.6"), Ingredient.CUP_L);

    private final BigDecimal multiplier;
    private final Ingredient cup;

    Size(BigDecimal multiplier, Ingredient cup) {
        this.multiplier = multiplier;
        this.cup = cup;
    }

    public BigDecimal getMultiplier() {
        return multiplier;
    }

    public Ingredient getCup() {
        return cup;
    }

    /** Цена с учётом размера, до тиын. */
    public BigDecimal scale(BigDecimal price) {
        return price.multiply(multiplier).setScale(2, RoundingMode.HALF_UP);
    }

    /** Количество (граммы, мл, калории) с учётом размера, округлённое до целого. */
    public int scale(int amount) {
        return BigDecimal.valueOf(amount).multiply(multiplier).setScale(0, RoundingMode.HALF_UP).intValue();
    }
}
