package kz.iitu.finalexam.model.user;

import java.math.BigDecimal;

/**
 * Профиль клиента: баланс демо-карты, бонусные баллы, счётчик купленных напитков, VIP-статус.
 * Список заказов клиента хранится в заказах (ссылка на клиента), а не здесь.
 */
public class CustomerProfile {

    /** Приветственные бонусы при регистрации. */
    public static final int WELCOME_BONUS_POINTS = 100;
    /** Стартовый баланс демо-карты, ₸. */
    public static final BigDecimal STARTING_BALANCE = new BigDecimal("5000.00");

    private BigDecimal balance;
    private int bonusPoints;
    private int drinksPurchased;
    private boolean vip;

    public CustomerProfile(BigDecimal balance, int bonusPoints, int drinksPurchased, boolean vip) {
        if (balance == null || balance.signum() < 0) {
            throw new IllegalArgumentException("Баланс не может быть пустым или отрицательным");
        }
        // Деньги — с точностью до тиын: больше двух знаков после запятой считаем ошибкой, а не округляем
        if (balance.stripTrailingZeros().scale() > 2) {
            throw new IllegalArgumentException("Сумма должна быть с точностью до 2 знаков после запятой: " + balance);
        }
        if (bonusPoints < 0 || drinksPurchased < 0) {
            throw new IllegalArgumentException("Бонусы и счётчик напитков не могут быть отрицательными");
        }
        this.balance = balance.setScale(2);
        this.bonusPoints = bonusPoints;
        this.drinksPurchased = drinksPurchased;
        this.vip = vip;
    }

    /** Профиль только что зарегистрированного клиента. */
    public static CustomerProfile newCustomer() {
        return new CustomerProfile(STARTING_BALANCE, WELCOME_BONUS_POINTS, 0, false);
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public int getBonusPoints() {
        return bonusPoints;
    }

    public int getDrinksPurchased() {
        return drinksPurchased;
    }

    public boolean isVip() {
        return vip;
    }
}
