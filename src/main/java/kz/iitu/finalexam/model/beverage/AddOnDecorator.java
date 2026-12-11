package kz.iitu.finalexam.model.beverage;

import java.math.BigDecimal;

/**
 * Добавка из меню (молоко, сироп, шот): к напитку прибавляются её цена, калории и время
 * из позиции меню. Подклассы задают только своё название и ингредиенты.
 */
public abstract class AddOnDecorator extends BeverageDecorator {

    private final MenuItem menuItem;

    protected AddOnDecorator(Beverage inner, MenuItem menuItem) {
        super(inner);
        if (menuItem == null) {
            throw new IllegalArgumentException("Добавке нужна позиция меню с ценой");
        }
        this.menuItem = menuItem;
    }

    @Override
    public BigDecimal getPrice() {
        return inner.getPrice().add(menuItem.getPrice());
    }

    @Override
    public int getCalories() {
        return inner.getCalories() + menuItem.getCalories();
    }

    @Override
    public int getPrepTimeSeconds() {
        return inner.getPrepTimeSeconds() + menuItem.getPrepTimeSeconds();
    }
}
