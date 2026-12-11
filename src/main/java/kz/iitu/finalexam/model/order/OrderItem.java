package kz.iitu.finalexam.model.order;

import kz.iitu.finalexam.model.beverage.Beverage;
import kz.iitu.finalexam.model.inventory.Ingredient;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Позиция заказа — «снимок» напитка на момент заказа: описание, цена, время и ингредиенты
 * одной порции и количество. Если потом поменять цену в меню, старый заказ не изменится.
 */
public class OrderItem {

    private final String description;
    private final BigDecimal unitPrice;
    private final int prepTimeSeconds;
    private final Map<Ingredient, Integer> ingredients;
    private final int quantity;

    public OrderItem(String description, BigDecimal unitPrice, int prepTimeSeconds,
                     Map<Ingredient, Integer> ingredients, int quantity) {
        if (description == null || description.isBlank() || unitPrice == null || unitPrice.signum() < 0) {
            throw new IllegalArgumentException("У позиции заказа должны быть описание и цена");
        }
        if (quantity < 1) {
            throw new IllegalArgumentException("Количество — минимум 1");
        }
        this.description = description;
        this.unitPrice = unitPrice;
        this.prepTimeSeconds = prepTimeSeconds;
        this.ingredients = new HashMap<>(ingredients);
        this.quantity = quantity;
    }

    /** Позиция из собранного напитка. */
    public static OrderItem of(Beverage beverage, int quantity) {
        return new OrderItem(beverage.getName(), beverage.getPrice(), beverage.getPrepTimeSeconds(),
                beverage.getIngredients(), quantity);
    }

    /** Цена позиции: цена одной порции × количество. */
    public BigDecimal getLineTotal() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }

    /** Ингредиенты на все порции позиции. */
    public Map<Ingredient, Integer> getTotalIngredients() {
        Map<Ingredient, Integer> result = new HashMap<>();
        for (Map.Entry<Ingredient, Integer> entry : ingredients.entrySet()) {
            result.put(entry.getKey(), entry.getValue() * quantity);
        }
        return result;
    }

    /** Сумма цен всех позиций. */
    public static BigDecimal sumPrices(List<OrderItem> items) {
        BigDecimal sum = BigDecimal.ZERO;
        for (OrderItem item : items) {
            sum = sum.add(item.getLineTotal());
        }
        return sum;
    }

    /** Все ингредиенты всех позиций, сложенные вместе. */
    public static Map<Ingredient, Integer> sumIngredients(List<OrderItem> items) {
        Map<Ingredient, Integer> result = new HashMap<>();
        for (OrderItem item : items) {
            for (Map.Entry<Ingredient, Integer> entry : item.getTotalIngredients().entrySet()) {
                result.put(entry.getKey(), result.getOrDefault(entry.getKey(), 0) + entry.getValue());
            }
        }
        return result;
    }

    /** Общее время приготовления всех порций, секунды. */
    public static int sumPrepTimeSeconds(List<OrderItem> items) {
        int seconds = 0;
        for (OrderItem item : items) {
            seconds += item.getPrepTimeSeconds() * item.getQuantity();
        }
        return seconds;
    }

    public String getDescription() {
        return description;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public int getPrepTimeSeconds() {
        return prepTimeSeconds;
    }

    /** Ингредиенты одной порции. */
    public Map<Ingredient, Integer> getIngredients() {
        return new HashMap<>(ingredients);
    }

    public int getQuantity() {
        return quantity;
    }
}
