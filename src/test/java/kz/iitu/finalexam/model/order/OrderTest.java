package kz.iitu.finalexam.model.order;

import kz.iitu.finalexam.model.beverage.BeverageFactory;
import kz.iitu.finalexam.model.beverage.MilkType;
import kz.iitu.finalexam.model.beverage.Size;
import kz.iitu.finalexam.model.inventory.Ingredient;
import kz.iitu.finalexam.model.inventory.Inventory;
import kz.iitu.finalexam.testsupport.TestCatalog;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * State: заказ проходит путь Создан → Оплачен → Готовится → Готов → Выдан; лишние переходы запрещены.
 */
class OrderTest {

    private static final Instant T0 = Instant.parse("2026-11-20T10:00:00Z");
    private static final UUID BARISTA = UUID.randomUUID();

    private final Inventory inventory = TestCatalog.inventory();
    private final BeverageFactory factory = new BeverageFactory(TestCatalog.menuWatching(inventory));

    /** Заказ: 2 латте M на овсяном и 1 эспрессо S. */
    private Order newOrder() {
        OrderItem lattes = OrderItem.of(factory.newDrink("LATTE").size(Size.M).milk(MilkType.OAT).build(), 2);
        OrderItem espresso = OrderItem.of(factory.newDrink("ESPRESSO").build(), 1);
        return new Order(UUID.randomUUID(), "A-001", null, List.of(lattes, espresso), OrderPriority.NORMAL, T0);
    }

    @Test
    void newOrderIsCreatedWithTotals() {
        Order order = newOrder();

        assertEquals(OrderStatus.CREATED, order.getStatus());
        assertTrue(order.isGuest());
        // латте M на овсяном: 1690 + 250 = 1940; ×2 = 3880; + эспрессо 700
        assertEquals(new BigDecimal("4580.00"), order.getSubtotal());
        assertEquals(new BigDecimal("4580.00"), order.getTotal());
        assertEquals(2 * 70 + 30, order.getTotalPrepTimeSeconds());
        Map<Ingredient, Integer> needed = order.getRequiredIngredients();
        assertEquals(2 * 12 + 9, needed.get(Ingredient.ESPRESSO_BEANS));
        assertEquals(300, needed.get(Ingredient.MILK_OAT));
        assertEquals(2, needed.get(Ingredient.CUP_M));
        assertEquals(1, needed.get(Ingredient.CUP_S));
        assertEquals(T0, order.getStatusTime(OrderStatus.CREATED));
    }

    @Test
    void fullHappyPath() {
        Order order = newOrder();

        order.pay(T0.plusSeconds(10));
        order.startPreparation(inventory, BARISTA, T0.plusSeconds(20));
        order.markReady(T0.plusSeconds(200));
        order.complete(T0.plusSeconds(260));

        assertEquals(OrderStatus.COMPLETED, order.getStatus());
        assertEquals(BARISTA, order.getBaristaId());
        assertEquals(T0.plusSeconds(20), order.getStatusTime(OrderStatus.IN_PREPARATION));
        assertEquals(T0.plusSeconds(260), order.getStatusTime(OrderStatus.COMPLETED));
        assertFalse(order.isRefundDue());
    }

    @Test
    void ingredientsAreTakenOnlyWhenPreparationStarts() {
        Order order = newOrder();
        order.pay(T0);
        assertEquals(3000, inventory.getAmount(Ingredient.MILK_OAT));

        order.startPreparation(inventory, BARISTA, T0);

        assertEquals(2700, inventory.getAmount(Ingredient.MILK_OAT));
        assertEquals(2000 - 33, inventory.getAmount(Ingredient.ESPRESSO_BEANS));
    }

    @Test
    void notEnoughIngredientsKeepsOrderPaid() {
        Order order = newOrder();
        order.pay(T0);
        inventory.reserve(Map.of(Ingredient.MILK_OAT, 2800)); // осталось 200 мл, а нужно 300

        IllegalStateException error = assertThrows(IllegalStateException.class,
                () -> order.startPreparation(inventory, BARISTA, T0));

        assertEquals("Не хватает ингредиентов: Молоко овсяное", error.getMessage());
        assertEquals(OrderStatus.PAID, order.getStatus());
        assertEquals(200, inventory.getAmount(Ingredient.MILK_OAT));
        assertEquals(2000, inventory.getAmount(Ingredient.ESPRESSO_BEANS));
        assertNull(order.getBaristaId());
    }

    @Test
    void cancelBeforePaymentNeedsNoRefund() {
        Order order = newOrder();

        order.cancel(T0);

        assertEquals(OrderStatus.CANCELLED, order.getStatus());
        assertFalse(order.isRefundDue());
    }

    @Test
    void cancelAfterPaymentNeedsRefund() {
        Order order = newOrder();
        order.pay(T0);

        order.cancel(T0);

        assertEquals(OrderStatus.CANCELLED, order.getStatus());
        assertTrue(order.isRefundDue());
    }

    @Test
    void wrongTransitionsAreRejected() {
        Order order = newOrder();
        assertThrows(IllegalStateException.class, () -> order.markReady(T0));
        assertThrows(IllegalStateException.class, () -> order.complete(T0));
        assertThrows(IllegalStateException.class, () -> order.startPreparation(inventory, BARISTA, T0));

        order.pay(T0);
        assertThrows(IllegalStateException.class, () -> order.pay(T0));

        order.startPreparation(inventory, BARISTA, T0);
        IllegalStateException error = assertThrows(IllegalStateException.class, () -> order.cancel(T0));
        assertEquals("Нельзя отменить заказ в статусе «Готовится»", error.getMessage());

        order.markReady(T0);
        assertThrows(IllegalStateException.class, () -> order.cancel(T0));
        order.complete(T0);
        assertThrows(IllegalStateException.class, () -> order.complete(T0));
    }

    @Test
    void cancelledOrderIsFinal() {
        Order order = newOrder();
        order.cancel(T0);

        assertThrows(IllegalStateException.class, () -> order.pay(T0));
        assertThrows(IllegalStateException.class, () -> order.cancel(T0));
    }

    @Test
    void discountOnlyBeforePaymentAndNotAboveSubtotal() {
        Order order = newOrder();
        assertThrows(IllegalArgumentException.class,
                () -> order.applyDiscount(new BigDecimal("5000"), "Слишком много"));
        assertThrows(IllegalArgumentException.class, () -> order.applyDiscount(new BigDecimal("-1"), "Минус"));

        order.applyDiscount(new BigDecimal("458.00"), "Скидка 10%");

        assertEquals(new BigDecimal("4122.00"), order.getTotal());
        assertEquals("Скидка 10%", order.getDiscountDescription());
        order.pay(T0);
        assertThrows(IllegalStateException.class, () -> order.applyDiscount(BigDecimal.ONE, "Поздно"));
    }

    @Test
    void orderNeedsItemsAndNumber() {
        assertThrows(IllegalArgumentException.class,
                () -> new Order(UUID.randomUUID(), "A-002", null, List.of(), OrderPriority.VIP, T0));
        OrderItem item = OrderItem.of(factory.newDrink("ESPRESSO").build(), 1);
        assertThrows(IllegalArgumentException.class,
                () -> new Order(UUID.randomUUID(), " ", null, List.of(item), OrderPriority.VIP, T0));
        assertThrows(IllegalArgumentException.class,
                () -> OrderItem.of(factory.newDrink("ESPRESSO").build(), 0));
    }

    @Test
    void orderItemIsSnapshotOfPrice() {
        OrderItem item = OrderItem.of(factory.newDrink("ESPRESSO").build(), 3);

        assertEquals(new BigDecimal("2100.00"), item.getLineTotal());
        assertEquals("Эспрессо S", item.getDescription());
        assertEquals(27, item.getTotalIngredients().get(Ingredient.ESPRESSO_BEANS));
    }
}
