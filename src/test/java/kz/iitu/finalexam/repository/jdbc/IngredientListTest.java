package kz.iitu.finalexam.repository.jdbc;

import kz.iitu.finalexam.model.inventory.Ingredient;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Перевод списка ингредиентов в строку для столбца menu_items.ingredients и обратно (база не нужна).
 */
class IngredientListTest {

    @Test
    void ingredientListConversion() {
        assertEquals("MILK_OAT,CUP_L", JdbcMenuItemRepository.joinIngredients(
                List.of(Ingredient.MILK_OAT, Ingredient.CUP_L)));
        assertEquals(List.of(Ingredient.MILK_OAT, Ingredient.CUP_L),
                JdbcMenuItemRepository.splitIngredients("MILK_OAT, CUP_L"));
        assertTrue(JdbcMenuItemRepository.splitIngredients("").isEmpty());
    }
}
