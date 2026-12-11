package kz.iitu.finalexam.testsupport;

import kz.iitu.finalexam.model.beverage.Menu;
import kz.iitu.finalexam.model.inventory.Inventory;
import kz.iitu.finalexam.service.CatalogBootstrap;

/**
 * Свежие демо-меню и демо-склад для тестов (каждый вызов — новые объекты).
 */
public final class TestCatalog {

    private TestCatalog() {
    }

    public static Menu menu() {
        return new Menu(CatalogBootstrap.demoMenu());
    }

    public static Inventory inventory() {
        return new Inventory(CatalogBootstrap.demoStock());
    }

    /** Меню, подписанное на склад, — как в приложении. */
    public static Menu menuWatching(Inventory inventory) {
        Menu menu = menu();
        inventory.addObserver(menu);
        return menu;
    }
}
