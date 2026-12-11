package kz.iitu.finalexam.repository;

import kz.iitu.finalexam.model.inventory.Ingredient;
import kz.iitu.finalexam.model.inventory.StockItem;

/**
 * Хранилище остатков склада (идентификатор — ингредиент).
 */
public interface StockRepository extends Repository<StockItem, Ingredient> {
}
