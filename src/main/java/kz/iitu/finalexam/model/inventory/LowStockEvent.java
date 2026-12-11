package kz.iitu.finalexam.model.inventory;

/**
 * Событие «остаток ниже порога».
 */
public class LowStockEvent {

    private final Ingredient ingredient;
    private final int remaining;
    private final int threshold;

    public LowStockEvent(Ingredient ingredient, int remaining, int threshold) {
        this.ingredient = ingredient;
        this.remaining = remaining;
        this.threshold = threshold;
    }

    public Ingredient getIngredient() {
        return ingredient;
    }

    public int getRemaining() {
        return remaining;
    }

    public int getThreshold() {
        return threshold;
    }
}
