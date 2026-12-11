package kz.iitu.finalexam.repository;

import kz.iitu.finalexam.model.beverage.MenuItem;

/**
 * Хранилище позиций меню (идентификатор — код позиции, например LATTE).
 */
public interface MenuItemRepository extends Repository<MenuItem, String> {
}
