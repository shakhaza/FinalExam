package kz.iitu.finalexam.model.beverage;

import kz.iitu.finalexam.model.inventory.Ingredient;

import java.math.BigDecimal;
import java.util.Map;

/**
 * Напиток. Паттерн Decorator: и базовый напиток, и каждая добавка (размер, молоко, сироп, шот)
 * реализуют этот интерфейс, поэтому добавки можно «наворачивать» друг на друга в любом количестве.
 */
public interface Beverage {

    /** Описание вида «Латте M, овсяное молоко, карамель». */
    String getName();

    BigDecimal getPrice();

    int getCalories();

    int getPrepTimeSeconds();

    /** Сколько каждого ингредиента уходит на напиток. */
    Map<Ingredient, Integer> getIngredients();
}
