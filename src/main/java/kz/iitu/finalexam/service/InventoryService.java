package kz.iitu.finalexam.service;

import kz.iitu.finalexam.model.inventory.Ingredient;
import kz.iitu.finalexam.model.inventory.Inventory;
import kz.iitu.finalexam.model.inventory.StockItem;
import kz.iitu.finalexam.model.user.Permission;
import kz.iitu.finalexam.repository.StockRepository;

import java.util.List;

/**
 * Склад: остатки видят сотрудник и администратор, пополняет только администратор.
 */
public class InventoryService {

    private final AuthService auth;
    private final StockRepository stock;
    private final Inventory inventory;

    public InventoryService(AuthService auth, StockRepository stock, Inventory inventory) {
        this.auth = auth;
        this.stock = stock;
        this.inventory = inventory;
    }

    public List<StockItem> getStock() {
        auth.requirePermission(Permission.VIEW_INVENTORY);
        return inventory.getItems();
    }

    public void restock(Ingredient ingredient, int quantity) {
        auth.requirePermission(Permission.RESTOCK_INVENTORY);
        if (quantity <= 0) {
            throw ValidationException.of(FormField.AMOUNT, "Количество должно быть больше нуля");
        }
        inventory.restock(ingredient, quantity);
        saveStock();
    }

    /** Сохранить все остатки — после пополнения и после списания на заказы. */
    public void saveStock() {
        for (StockItem item : inventory.getItems()) {
            stock.save(item);
        }
    }
}
