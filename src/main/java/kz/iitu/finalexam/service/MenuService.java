package kz.iitu.finalexam.service;

import kz.iitu.finalexam.model.beverage.Menu;
import kz.iitu.finalexam.model.beverage.MenuItem;
import kz.iitu.finalexam.model.user.Permission;
import kz.iitu.finalexam.repository.MenuItemRepository;

import java.math.BigDecimal;
import java.util.List;

/**
 * Меню: смотреть могут все, менять цены и доступность позиций — только администратор.
 * Изменения сразу видны в объекте {@link Menu} и сохраняются в хранилище.
 */
public class MenuService {

    private final AuthService auth;
    private final MenuItemRepository menuItems;
    private final Menu menu;

    public MenuService(AuthService auth, MenuItemRepository menuItems, Menu menu) {
        this.auth = auth;
        this.menuItems = menuItems;
        this.menu = menu;
    }

    public List<MenuItem> getItems() {
        return menu.getItems();
    }

    public void changePrice(String code, BigDecimal newPrice) {
        auth.requirePermission(Permission.MANAGE_MENU);
        if (newPrice == null || newPrice.signum() < 0) {
            throw ValidationException.of(FormField.PRICE, "Цена не может быть пустой или отрицательной");
        }
        if (newPrice.stripTrailingZeros().scale() > 2) {
            throw ValidationException.of(FormField.PRICE, "Цена — не больше 2 знаков после запятой");
        }
        MenuItem item = menu.getItem(code);
        item.setPrice(newPrice);
        menuItems.save(item);
    }

    /** Включить или выключить позицию: выключенную нельзя заказать, даже если ингредиенты есть. */
    public void setAvailable(String code, boolean available) {
        auth.requirePermission(Permission.MANAGE_MENU);
        MenuItem item = menu.getItem(code);
        item.setAvailable(available);
        menuItems.save(item);
    }
}
