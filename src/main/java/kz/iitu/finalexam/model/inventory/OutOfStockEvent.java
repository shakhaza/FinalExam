package kz.iitu.finalexam.model.inventory;

/**
 * Событие «ингредиент закончился».
 */
public class OutOfStockEvent {

    private final Ingredient ingredient;

    public OutOfStockEvent(Ingredient ingredient) {
        this.ingredient = ingredient;
    }

    public Ingredient getIngredient() {
        return ingredient;
    }
}
