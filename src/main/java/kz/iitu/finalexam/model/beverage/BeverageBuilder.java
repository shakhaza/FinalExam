package kz.iitu.finalexam.model.beverage;

import java.util.ArrayList;
import java.util.List;

/**
 * Пошаговая сборка напитка: размер, молоко, сиропы, доп. шоты. build() оборачивает базовый
 * напиток декораторами всегда в одном порядке: размер → молоко → сиропы → шоты.
 * Размер умножает только базовый напиток; добавки стоят одинаково в любом размере.
 */
public class BeverageBuilder {

    private final Menu menu;
    private final BaseBeverage base;
    private Size size = Size.S;
    private MilkType milk;
    private final List<SyrupType> syrups = new ArrayList<>();
    private int extraShots;

    BeverageBuilder(Menu menu, BaseBeverage base) {
        this.menu = menu;
        this.base = base;
    }

    public BeverageBuilder size(Size size) {
        this.size = size;
        return this;
    }

    /** Вид молока. Если не выбрать, молочный напиток получит обычное молоко. */
    public BeverageBuilder milk(MilkType milk) {
        this.milk = milk;
        return this;
    }

    /** Добавить сироп; можно вызвать несколько раз. */
    public BeverageBuilder syrup(SyrupType syrup) {
        syrups.add(syrup);
        return this;
    }

    public BeverageBuilder extraShot() {
        extraShots++;
        return this;
    }

    /** Собрать напиток. Недоступная позиция (выключена или нет ингредиентов) — IllegalStateException. */
    public Beverage build() {
        requireOrderable(base.getMenuItem());
        if (!menu.isInStock(size.getCup())) {
            throw new IllegalStateException("Закончились стаканчики размера " + size.name());
        }
        Beverage drink = new SizeDecorator(base, size);

        MilkType chosenMilk = milk;
        if (chosenMilk == null && base.needsMilk()) {
            chosenMilk = MilkType.REGULAR;
        }
        if (chosenMilk != null) {
            drink = new MilkDecorator(drink, chosenMilk, orderableItem(chosenMilk.getMenuCode()));
        }
        for (SyrupType syrup : syrups) {
            drink = new SyrupDecorator(drink, syrup, orderableItem(syrup.getMenuCode()));
        }
        for (int i = 0; i < extraShots; i++) {
            drink = new ExtraShotDecorator(drink, orderableItem(BeverageFactory.EXTRA_SHOT));
        }
        return drink;
    }

    private MenuItem orderableItem(String code) {
        MenuItem item = menu.getItem(code);
        requireOrderable(item);
        return item;
    }

    private static void requireOrderable(MenuItem item) {
        if (!item.isOrderable()) {
            throw new IllegalStateException("Сейчас нельзя заказать: " + item.getName());
        }
    }
}
