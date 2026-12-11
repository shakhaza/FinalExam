package kz.iitu.finalexam.service;

import kz.iitu.finalexam.model.beverage.Menu;
import kz.iitu.finalexam.model.inventory.Inventory;
import kz.iitu.finalexam.repository.json.JsonMenuItemRepository;
import kz.iitu.finalexam.repository.json.JsonStockRepository;

import java.nio.file.Path;

/**
 * Меню и склад на JSON-хранилище во временной папке, заполненные демо-данными, плюс вход из {@link AuthFixture}.
 */
final class CatalogFixture {

    final AuthFixture authFixture;
    final JsonMenuItemRepository menuItems;
    final JsonStockRepository stock;
    final Menu menu;
    final Inventory inventory;
    final MenuService menuService;
    final InventoryService inventoryService;

    CatalogFixture(Path dataDirectory) {
        authFixture = new AuthFixture(dataDirectory);
        menuItems = new JsonMenuItemRepository(dataDirectory);
        stock = new JsonStockRepository(dataDirectory);
        new CatalogBootstrap(menuItems, stock, authFixture.transactions).run();
        menu = new Menu(menuItems.findAll());
        inventory = new Inventory(stock.findAll());
        inventory.addObserver(menu);
        menuService = new MenuService(authFixture.auth, menuItems, menu);
        inventoryService = new InventoryService(authFixture.auth, stock, inventory);
    }
}
