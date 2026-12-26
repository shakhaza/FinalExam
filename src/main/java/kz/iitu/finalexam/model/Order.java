package kz.iitu.finalexam.model;

import kz.iitu.finalexam.model.order.OrderState;
import kz.iitu.finalexam.model.order.PreparingState;
import kz.iitu.finalexam.model.order.ReadyState;

import java.util.ArrayList;


public class Order {
    private int id;
    private String userId;
    private String number;
    private OrderState state;
    private int total;
    private String createdAt;
    private long createdMillis;
    private ArrayList<OrderItem> items = new ArrayList<>();


    public Order(String userId, String number) {
        this.userId = userId;
        this.number = number;
        this.state = new PreparingState();
    }


    public Order(int id, String userId, String number, String status, int total, String createdAt, long createdMillis) {
        this.id = id;
        this.userId = userId;
        this.number = number;
        if (OrderState.READY.equals(status))
            this.state = new ReadyState();
        else
            this.state = new PreparingState();
        this.total = total;
        this.createdAt = createdAt;
        this.createdMillis = createdMillis;
    }

    public void addItem(OrderItem item) {
        items.add(item);
    }

    public int calculateTotal() {
        int sum = 0;
        for (int i = 0; i < items.size(); i++)
            sum = sum + items.get(i).getTotal();

        total = sum;
        return total;
    }

    public boolean isActive() {
        return state.isActive();
    }

    public boolean isPreparationFinished(int seconds) {
        long passed = System.currentTimeMillis() - createdMillis;
        return passed >= seconds * 1000L;
    }


    public String getStatus() {
        return state.getName();
    }


    public void moveToNextStatus() {
        state = state.next();
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getUserId() {
        return userId;
    }

    public String getNumber() {
        return number;
    }

    public int getTotal() {
        return total;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt, long createdMillis) {
        this.createdAt = createdAt;
        this.createdMillis = createdMillis;
    }

    public ArrayList<OrderItem> getItems() {
        return items;
    }
}
