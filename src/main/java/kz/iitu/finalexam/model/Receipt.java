package kz.iitu.finalexam.model;

import java.util.ArrayList;

// Чек заказа: собирается из готового заказа и имени клиента.
// Здесь только данные и текст, ничего про экран: как показывать чек, решает интерфейс.
public class Receipt {
    private Order order;
    private String customerName;

    public Receipt(Order order, String customerName) {
        this.order = order;
        this.customerName = customerName;
    }

    public String getNumber() {
        return order.getNumber();
    }

    public String getCreatedAt() {
        return order.getCreatedAt();
    }

    public String getCustomerName() {
        return customerName;
    }

    public ArrayList<OrderItem> getItems() {
        return order.getItems();
    }

    public int getTotal() {
        return order.getTotal();
    }

    // Строка для одной позиции, например "2 x Milk Coffee (L)  6560 KZT"
    public String getItemLine(OrderItem item) {
        String line = item.getQuantity() + " x " + item.getName();
        if (item.getSize() != null)
            line = line + " (" + item.getSize() + ")";

        return line + "  " + item.getTotal() + " KZT";
    }

    // Весь чек одним текстом (пригодится для проверки и для печати)
    public String getText() {
        ArrayList<OrderItem> items = order.getItems();
        String text = "Coffee House\n";
        text = text + "Order " + order.getNumber() + "  " + order.getCreatedAt() + "\n";
        text = text + "Customer: " + customerName + "\n";
        text = text + "------------------------------\n";

        for (int i = 0; i < items.size(); i++)
            text = text + getItemLine(items.get(i)) + "\n";

        text = text + "------------------------------\n";
        text = text + "Total: " + order.getTotal() + " KZT";
        return text;
    }
}