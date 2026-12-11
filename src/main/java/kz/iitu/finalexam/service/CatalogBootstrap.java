package kz.iitu.finalexam.service;

import kz.iitu.finalexam.model.beverage.MenuItem;
import kz.iitu.finalexam.model.beverage.MenuItemType;
import kz.iitu.finalexam.model.inventory.Ingredient;
import kz.iitu.finalexam.model.inventory.StockItem;
import kz.iitu.finalexam.repository.MenuItemRepository;
import kz.iitu.finalexam.repository.StockRepository;
import kz.iitu.finalexam.repository.TransactionRunner;

import java.math.BigDecimal;
import java.util.List;

import static kz.iitu.finalexam.model.inventory.Ingredient.*;

/**
 * Демо-данные при первом запуске: меню с ценами и заполненный склад.
 * Создаются только в пустом хранилище — изменения администратора не затираются.
 */
public class CatalogBootstrap {

    private final MenuItemRepository menuItems;
    private final StockRepository stock;
    private final TransactionRunner transactions;

    public CatalogBootstrap(MenuItemRepository menuItems, StockRepository stock, TransactionRunner transactions) {
        this.menuItems = menuItems;
        this.stock = stock;
        this.transactions = transactions;
    }

    public void run() {
        transactions.runInTransaction(() -> {
            if (menuItems.findAll().isEmpty()) {
                for (MenuItem item : demoMenu()) {
                    menuItems.save(item);
                }
            }
            if (stock.findAll().isEmpty()) {
                for (StockItem item : demoStock()) {
                    stock.save(item);
                }
            }
        });
    }

    /** Демо-меню: код, вид, название, цена ₸, калории, секунды, ингредиенты, без которых позицию не заказать. */
    public static List<MenuItem> demoMenu() {
        return List.of(
                item("ESPRESSO", MenuItemType.DRINK, "Эспрессо", "700", 5, 30, ESPRESSO_BEANS),
                item("AMERICANO", MenuItemType.DRINK, "Американо", "900", 10, 40, ESPRESSO_BEANS),
                item("CAPPUCCINO", MenuItemType.DRINK, "Капучино", "1200", 60, 60, ESPRESSO_BEANS),
                item("LATTE", MenuItemType.DRINK, "Латте", "1300", 70, 70, ESPRESSO_BEANS),
                item("MATCHA", MenuItemType.DRINK, "Матча-латте", "1500", 40, 75, MATCHA),
                item("FILTER_COFFEE", MenuItemType.DRINK, "Фильтр-кофе", "1000", 5, 90, FILTER_BEANS),
                item("MILK_REGULAR", MenuItemType.MILK, "Обычное молоко", "0", 95, 0, MILK_REGULAR),
                item("MILK_OAT", MenuItemType.MILK, "Овсяное молоко", "250", 70, 0, MILK_OAT),
                item("MILK_COCONUT", MenuItemType.MILK, "Кокосовое молоко", "300", 60, 0, MILK_COCONUT),
                item("SYRUP_CARAMEL", MenuItemType.SYRUP, "Сироп «Карамель»", "200", 60, 5, SYRUP_CARAMEL),
                item("SYRUP_VANILLA", MenuItemType.SYRUP, "Сироп «Ваниль»", "200", 55, 5, SYRUP_VANILLA),
                item("SYRUP_HAZELNUT", MenuItemType.SYRUP, "Сироп «Лесной орех»", "200", 60, 5, SYRUP_HAZELNUT),
                item("EXTRA_SHOT", MenuItemType.EXTRA_SHOT, "Доп. шот", "300", 5, 20, ESPRESSO_BEANS));
    }

    /** Демо-склад: ингредиент, остаток, порог «заканчивается». */
    public static List<StockItem> demoStock() {
        return List.of(
                new StockItem(ESPRESSO_BEANS, 2000, 300),
                new StockItem(FILTER_BEANS, 1500, 300),
                new StockItem(MATCHA, 500, 100),
                new StockItem(MILK_REGULAR, 5000, 1000),
                new StockItem(MILK_OAT, 3000, 600),
                new StockItem(MILK_COCONUT, 3000, 600),
                new StockItem(SYRUP_CARAMEL, 1000, 200),
                new StockItem(SYRUP_VANILLA, 1000, 200),
                new StockItem(SYRUP_HAZELNUT, 1000, 200),
                new StockItem(CUP_S, 200, 30),
                new StockItem(CUP_M, 200, 30),
                new StockItem(CUP_L, 200, 30));
    }

    private static MenuItem item(String code, MenuItemType type, String name, String price, int calories,
                                 int seconds, Ingredient ingredient) {
        return new MenuItem(code, type, name, new BigDecimal(price), calories, seconds, true, List.of(ingredient));
    }
}
