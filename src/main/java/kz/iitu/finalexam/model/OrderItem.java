package kz.iitu.finalexam.model;

// Одна позиция заказа: какой товар, какого размера, сколько штук и по какой цене.
// Цена в тенге целым числом.
public class OrderItem {
    private String name;
    private String size;
    private int quantity;
    private int unitPrice;

    public OrderItem(String name, String size, int quantity, int unitPrice) {
        this.name = name;
        this.size = size;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }

    public String getName() {
        return name;
    }

    public String getSize() {
        return size;
    }

    public int getQuantity() {
        return quantity;
    }

    public int getUnitPrice() {
        return unitPrice;
    }

    // Стоимость позиции: цена за штуку * количество
    public int getTotal() {
        return unitPrice * quantity;
    }
}
