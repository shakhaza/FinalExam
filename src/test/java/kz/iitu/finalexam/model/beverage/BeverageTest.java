package kz.iitu.finalexam.model.beverage;

import kz.iitu.finalexam.model.inventory.Ingredient;
import kz.iitu.finalexam.testsupport.TestCatalog;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * Decorator: каждый слой добавляет свою цену, калории, время и ингредиенты.
 */
class BeverageTest {

    private final Menu menu = TestCatalog.menu();
    private final BeverageFactory factory = new BeverageFactory(menu);

    @Test
    void plainEspressoIsSizeS() {
        Beverage espresso = factory.newDrink(BeverageFactory.ESPRESSO).build();

        assertEquals("Эспрессо S", espresso.getName());
        assertEquals(new BigDecimal("700.00"), espresso.getPrice());
        assertEquals(30, espresso.getPrepTimeSeconds());
        assertEquals(Map.of(Ingredient.ESPRESSO_BEANS, 9, Ingredient.CUP_S, 1), espresso.getIngredients());
    }

    @Test
    void latteWithOatMilkAndCaramelSumsAllLayers() {
        Beverage latte = factory.newDrink(BeverageFactory.LATTE)
                .size(Size.M).milk(MilkType.OAT).syrup(SyrupType.CARAMEL).build();

        assertEquals("Латте M, овсяное молоко, карамель", latte.getName());
        // 1300 × 1.3 = 1690, + овсяное 250, + карамель 200
        assertEquals(new BigDecimal("2140.00"), latte.getPrice());
        // 70 × 1.3 = 91, + 70, + 60
        assertEquals(221, latte.getCalories());
        // 70 + 0 + 5
        assertEquals(75, latte.getPrepTimeSeconds());
        Map<Ingredient, Integer> ingredients = latte.getIngredients();
        assertEquals(12, ingredients.get(Ingredient.ESPRESSO_BEANS)); // 9 × 1.3 = 11.7 → 12
        assertEquals(1, ingredients.get(Ingredient.CUP_M));
        assertEquals(150, ingredients.get(Ingredient.MILK_OAT));
        assertEquals(20, ingredients.get(Ingredient.SYRUP_CARAMEL));
        assertNull(ingredients.get(Ingredient.MILK_REGULAR));
    }

    @Test
    void sizesMultiplyBaseDrink() {
        assertEquals(new BigDecimal("900.00"), americano(Size.S).getPrice());
        assertEquals(new BigDecimal("1170.00"), americano(Size.M).getPrice());
        assertEquals(new BigDecimal("1440.00"), americano(Size.L).getPrice());
        assertEquals(14, americano(Size.L).getIngredients().get(Ingredient.ESPRESSO_BEANS)); // 9 × 1.6 = 14.4
        assertEquals(1, americano(Size.L).getIngredients().get(Ingredient.CUP_L));
        assertEquals(16, americano(Size.L).getCalories()); // 10 × 1.6
    }

    private Beverage americano(Size size) {
        return factory.newDrink(BeverageFactory.AMERICANO).size(size).build();
    }

    @Test
    void severalSyrupsAreSeveralLayers() {
        Beverage drink = factory.newDrink(BeverageFactory.CAPPUCCINO)
                .syrup(SyrupType.VANILLA).syrup(SyrupType.VANILLA).syrup(SyrupType.HAZELNUT).build();

        assertEquals("Капучино S, обычное молоко, ваниль, ваниль, лесной орех", drink.getName());
        assertEquals(new BigDecimal("1800.00"), drink.getPrice()); // 1200 + 0 + 3 × 200
        assertEquals(40, drink.getIngredients().get(Ingredient.SYRUP_VANILLA));
        assertEquals(20, drink.getIngredients().get(Ingredient.SYRUP_HAZELNUT));
        assertEquals(75, drink.getPrepTimeSeconds()); // 60 + 3 × 5
    }

    @Test
    void extraShotsAddBeansAndPrice() {
        Beverage drink = factory.newDrink(BeverageFactory.ESPRESSO).extraShot().extraShot().build();

        assertEquals("Эспрессо S, доп. шот, доп. шот", drink.getName());
        assertEquals(new BigDecimal("1300.00"), drink.getPrice());
        assertEquals(27, drink.getIngredients().get(Ingredient.ESPRESSO_BEANS));
        assertEquals(70, drink.getPrepTimeSeconds());
    }

    @Test
    void milkDrinksGetRegularMilkByDefault() {
        Beverage matcha = factory.newDrink(BeverageFactory.MATCHA).build();
        Beverage filter = factory.newDrink(BeverageFactory.FILTER_COFFEE).build();

        assertEquals("Матча-латте S, обычное молоко", matcha.getName());
        assertEquals(150, matcha.getIngredients().get(Ingredient.MILK_REGULAR));
        assertEquals(4, matcha.getIngredients().get(Ingredient.MATCHA));
        assertFalse(filter.getIngredients().containsKey(Ingredient.MILK_REGULAR));
        assertEquals(15, filter.getIngredients().get(Ingredient.FILTER_BEANS));
    }

    @Test
    void decoratorsCanBeStackedByHand() {
        Beverage base = new Espresso(menu.getItem(BeverageFactory.ESPRESSO));
        Beverage drink = new SyrupDecorator(new MilkDecorator(base, MilkType.COCONUT,
                menu.getItem("MILK_COCONUT")), SyrupType.CARAMEL, menu.getItem("SYRUP_CARAMEL"));

        assertEquals("Эспрессо, кокосовое молоко, карамель", drink.getName());
        assertEquals(new BigDecimal("1200.00"), drink.getPrice()); // 700 + 300 + 200
    }

    @Test
    void newPriceInMenuChangesNewDrinks() {
        menu.getItem(BeverageFactory.ESPRESSO).setPrice(new BigDecimal("750"));

        assertEquals(new BigDecimal("750.00"), factory.newDrink(BeverageFactory.ESPRESSO).build().getPrice());
    }
}
