package kz.iitu.finalexam.model.inventory;

/**
 * Остаток одного ингредиента на складе и порог «заканчивается».
 * Менять остаток может только {@link Inventory} — чтобы списание всегда шло через его проверки.
 */
public class StockItem {

    private final Ingredient ingredient;
    private int amount;
    private final int threshold;

    public StockItem(Ingredient ingredient, int amount, int threshold) {
        if (ingredient == null) {
            throw new IllegalArgumentException("Не указан ингредиент");
        }
        if (amount < 0 || threshold < 0) {
            throw new IllegalArgumentException("Остаток и порог не могут быть отрицательными");
        }
        this.ingredient = ingredient;
        this.amount = amount;
        this.threshold = threshold;
    }

    public Ingredient getIngredient() {
        return ingredient;
    }

    public int getAmount() {
        return amount;
    }

    public int getThreshold() {
        return threshold;
    }

    /** Остаток ниже порога — пора пополнить. */
    public boolean isLow() {
        return amount < threshold;
    }

    void take(int quantity) {
        amount -= quantity;
    }

    void add(int quantity) {
        amount += quantity;
    }
}
