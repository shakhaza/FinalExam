package kz.iitu.finalexam.model;

import java.util.ArrayList;

// Заказ пользователя: номер, статус, сумма, время создания и список позиций.
public class Order {
    // Статусы заказа (вместо enum — строковые константы)
    public static final String STATUS_NEW = "New";
    public static final String STATUS_COMPLETED = "Completed";
    public static final String STATUS_CANCELLED = "Cancelled";

    private int id;
    private int userId;
    private String number;
    private String status;
    private int total;
    private String createdAt;
    private ArrayList<OrderItem> items = new ArrayList<>();

    // Новый заказ, который ещё не сохранён в базе
    public Order(int userId, String number) {
        this.userId = userId;
        this.number = number;
        this.status = STATUS_NEW;
    }

    // Заказ, прочитанный из базы
    public Order(int id, int userId, String number, String status, int total, String createdAt) {
        this.id = id;
        this.userId = userId;
        this.number = number;
        this.status = status;
        this.total = total;
        this.createdAt = createdAt;
    }

    public void addItem(OrderItem item) {
        items.add(item);
    }

    // Считает сумму заказа по всем позициям и запоминает её
    public int calculateTotal() {
        int sum = 0;
        for (int i = 0; i < items.size(); i++)
            sum = sum + items.get(i).getTotal();

        total = sum;
        return total;
    }

    // Активный заказ — тот, который ещё не завершён и не отменён
    public boolean isActive() {
        return !status.equals(STATUS_COMPLETED) && !status.equals(STATUS_CANCELLED);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getUserId() {
        return userId;
    }

    public String getNumber() {
        return number;
    }

    public String getStatus() {
        return status;
    }

    public int getTotal() {
        return total;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public ArrayList<OrderItem> getItems() {
        return items;
    }
}
