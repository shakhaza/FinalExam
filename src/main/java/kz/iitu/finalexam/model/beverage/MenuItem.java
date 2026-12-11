package kz.iitu.finalexam.model.beverage;

import kz.iitu.finalexam.model.inventory.Ingredient;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Позиция меню: базовый напиток или добавка. Цену и доступность меняет администратор.
 * Список ingredients — без каких ингредиентов позицию нельзя заказать (по нему меню блокирует позицию).
 */
public class MenuItem {

    private final String code;
    private final MenuItemType type;
    private final String name;
    private BigDecimal price;
    private final int calories;
    private final int prepTimeSeconds;
    private boolean available;
    private final List<Ingredient> ingredients;
    /** Есть ли все нужные ингредиенты на складе. Не хранится — его выставляет {@link Menu} по событиям склада. */
    private boolean inStock = true;

    public MenuItem(String code, MenuItemType type, String name, BigDecimal price, int calories,
                    int prepTimeSeconds, boolean available, List<Ingredient> ingredients) {
        if (code == null || code.isBlank() || type == null || name == null || name.isBlank()) {
            throw new IllegalArgumentException("У позиции меню должны быть код, вид и название");
        }
        if (calories < 0 || prepTimeSeconds < 0) {
            throw new IllegalArgumentException("Калории и время не могут быть отрицательными");
        }
        this.code = code;
        this.type = type;
        this.name = name;
        this.calories = calories;
        this.prepTimeSeconds = prepTimeSeconds;
        this.available = available;
        this.ingredients = new ArrayList<>(ingredients);
        setPrice(price);
    }

    /** Новая цена: не отрицательная, не больше 2 знаков после запятой. */
    public void setPrice(BigDecimal price) {
        if (price == null || price.signum() < 0) {
            throw new IllegalArgumentException("Цена не может быть пустой или отрицательной");
        }
        if (price.stripTrailingZeros().scale() > 2) {
            throw new IllegalArgumentException("Цена должна быть с точностью до 2 знаков после запятой");
        }
        this.price = price.setScale(2);
    }

    /** Включить или выключить позицию в меню (решение администратора). */
    public void setAvailable(boolean available) {
        this.available = available;
    }

    void setInStock(boolean inStock) {
        this.inStock = inStock;
    }

    /** Можно ли заказать: администратор не выключил и все ингредиенты есть на складе. */
    public boolean isOrderable() {
        return available && inStock;
    }

    public String getCode() {
        return code;
    }

    public MenuItemType getType() {
        return type;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public int getCalories() {
        return calories;
    }

    public int getPrepTimeSeconds() {
        return prepTimeSeconds;
    }

    public boolean isAvailable() {
        return available;
    }

    public boolean isInStock() {
        return inStock;
    }

    public List<Ingredient> getIngredients() {
        return new ArrayList<>(ingredients);
    }

    @Override
    public String toString() {
        return "MenuItem[" + code + ", " + price + "]";
    }
}
