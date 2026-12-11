package kz.iitu.finalexam.model.beverage;

/**
 * Фабрика напитков: по коду из меню создаёт нужный базовый напиток. Интерфейс работает только
 * с кодами и {@link BeverageBuilder} и не знает о классах Latte, Espresso и т.д.
 */
public class BeverageFactory {

    public static final String ESPRESSO = "ESPRESSO";
    public static final String AMERICANO = "AMERICANO";
    public static final String CAPPUCCINO = "CAPPUCCINO";
    public static final String LATTE = "LATTE";
    public static final String MATCHA = "MATCHA";
    public static final String FILTER_COFFEE = "FILTER_COFFEE";
    public static final String EXTRA_SHOT = "EXTRA_SHOT";

    private final Menu menu;

    public BeverageFactory(Menu menu) {
        this.menu = menu;
    }

    /** Начать сборку напитка: дальше выбираются размер и добавки, в конце — build(). */
    public BeverageBuilder newDrink(String drinkCode) {
        return new BeverageBuilder(menu, createBase(drinkCode));
    }

    /** Единственное место, где код из меню превращается в конкретный класс напитка. */
    BaseBeverage createBase(String drinkCode) {
        MenuItem item = menu.getItem(drinkCode);
        if (item.getType() != MenuItemType.DRINK) {
            throw new IllegalArgumentException(item.getName() + " — не напиток, а добавка");
        }
        return switch (drinkCode) {
            case ESPRESSO -> new Espresso(item);
            case AMERICANO -> new Americano(item);
            case CAPPUCCINO -> new Cappuccino(item);
            case LATTE -> new Latte(item);
            case MATCHA -> new Matcha(item);
            case FILTER_COFFEE -> new FilterCoffee(item);
            default -> throw new IllegalArgumentException("Неизвестный напиток " + drinkCode);
        };
    }
}
