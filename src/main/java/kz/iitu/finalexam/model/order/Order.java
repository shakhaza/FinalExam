package kz.iitu.finalexam.model.order;

import kz.iitu.finalexam.model.inventory.Ingredient;
import kz.iitu.finalexam.model.inventory.Inventory;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Заказ. Что с ним можно сделать сейчас, решает его состояние ({@link OrderState}, паттерн State):
 * методы pay, startPreparation, markReady, complete, cancel просто передают вызов состоянию.
 */
public class Order {

    private final UUID id;
    private final String number;
    private final UUID customerId;
    private final List<OrderItem> items;
    private final OrderPriority priority;
    private final Instant createdAt;
    private BigDecimal discountAmount = BigDecimal.ZERO;
    private String discountDescription = "Без скидки";
    private OrderState state = new CreatedState();
    private final Map<OrderStatus, Instant> statusTimes = new EnumMap<>(OrderStatus.class);
    private UUID baristaId;
    private boolean refundDue;

    /** Новый заказ в статусе «Создан». customerId = null — гость на кассе. */
    public Order(UUID id, String number, UUID customerId, List<OrderItem> items, OrderPriority priority,
                 Instant createdAt) {
        if (id == null || number == null || number.isBlank() || priority == null || createdAt == null) {
            throw new IllegalArgumentException("У заказа должны быть id, номер, приоритет и время создания");
        }
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("В заказе должна быть хотя бы одна позиция");
        }
        this.id = id;
        this.number = number;
        this.customerId = customerId;
        this.items = new ArrayList<>(items);
        this.priority = priority;
        this.createdAt = createdAt;
        statusTimes.put(OrderStatus.CREATED, createdAt);
    }

    public void pay(Instant now) {
        state.pay(this, now);
    }

    public void startPreparation(Inventory inventory, UUID baristaId, Instant now) {
        state.startPreparation(this, inventory, baristaId, now);
    }

    public void markReady(Instant now) {
        state.markReady(this, now);
    }

    public void complete(Instant now) {
        state.complete(this, now);
    }

    public void cancel(Instant now) {
        state.cancel(this, now);
    }

    /** Вызывают только классы состояний: сменить состояние и запомнить время. */
    void changeState(OrderState next, Instant now) {
        state = next;
        statusTimes.put(next.getStatus(), now);
    }

    void assignBarista(UUID baristaId) {
        this.baristaId = baristaId;
    }

    void markRefundDue() {
        this.refundDue = true;
    }

    /** Сумма позиций без скидки. */
    public BigDecimal getSubtotal() {
        return OrderItem.sumPrices(items);
    }

    /** Применить скидку — только пока заказ не оплачен. Скидка не больше суммы заказа. */
    public void applyDiscount(BigDecimal amount, String description) {
        if (getStatus() != OrderStatus.CREATED) {
            throw new IllegalStateException("Скидку можно применить только до оплаты");
        }
        if (amount == null || amount.signum() < 0 || amount.compareTo(getSubtotal()) > 0) {
            throw new IllegalArgumentException("Скидка должна быть от нуля до суммы заказа");
        }
        this.discountAmount = amount;
        this.discountDescription = description;
    }

    /** Итог к оплате: сумма минус скидка. */
    public BigDecimal getTotal() {
        return getSubtotal().subtract(discountAmount);
    }

    /** Все ингредиенты заказа — столько спишется со склада при начале приготовления. */
    public Map<Ingredient, Integer> getRequiredIngredients() {
        return OrderItem.sumIngredients(items);
    }

    /** Сколько секунд готовить весь заказ. */
    public int getTotalPrepTimeSeconds() {
        return OrderItem.sumPrepTimeSeconds(items);
    }

    public OrderStatus getStatus() {
        return state.getStatus();
    }

    /** Когда заказ перешёл в статус; null — ещё не переходил. */
    public Instant getStatusTime(OrderStatus status) {
        return statusTimes.get(status);
    }

    public UUID getId() {
        return id;
    }

    public String getNumber() {
        return number;
    }

    /** Клиент; null — гость. */
    public UUID getCustomerId() {
        return customerId;
    }

    public boolean isGuest() {
        return customerId == null;
    }

    public List<OrderItem> getItems() {
        return new ArrayList<>(items);
    }

    public OrderPriority getPriority() {
        return priority;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public BigDecimal getDiscountAmount() {
        return discountAmount;
    }

    public String getDiscountDescription() {
        return discountDescription;
    }

    /** Кто готовил; null — ещё никто. */
    public UUID getBaristaId() {
        return baristaId;
    }

    /** Заказ отменён после оплаты — клиенту нужно вернуть деньги и бонусы. */
    public boolean isRefundDue() {
        return refundDue;
    }
}
