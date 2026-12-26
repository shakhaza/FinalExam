package kz.iitu.finalexam.Service;

import kz.iitu.finalexam.authentication.UserSession;
import kz.iitu.finalexam.model.Order;
import kz.iitu.finalexam.model.OrderItem;
import kz.iitu.finalexam.model.Receipt;
import kz.iitu.finalexam.repository.OrderRepository;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;


public class OrdersService {
    public static final int PREPARATION_SECONDS = 5;
    private OrderRepository orderRepository;


    public OrdersService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    public Order placeOrder(UserSession user, ArrayList<OrderItem> items) throws SQLException, IOException {
        if (user == null)
            throw new IllegalStateException("Please log in first");

        if (items == null || items.isEmpty())
            throw new IllegalStateException("The cart is empty");

        Order order = new Order(user.getUserId(), createOrderNumber());
        for (int i = 0; i < items.size(); i++)
            order.addItem(items.get(i));

        order.calculateTotal();
        orderRepository.save(order);
        return order;
    }


    public Receipt createReceipt(Order order, UserSession user) {
        String name = user.getName();
        if (name == null || name.trim().isEmpty())
            name = user.getEmail();

        return new Receipt(order, name);
    }


    public ArrayList<Order> getHistory(String userId) throws SQLException, IOException {
        ArrayList<Order> orders = orderRepository.findByUserId(userId);
        for (int i = 0; i < orders.size(); i++)
            updateStatus(orders.get(i));
        return orders;
    }


    private void updateStatus(Order order) throws SQLException, IOException {
        if (order.isActive() && order.isPreparationFinished(PREPARATION_SECONDS)) {
            order.moveToNextStatus();
            orderRepository.updateStatus(order.getId(), order.getStatus());
        }
    }


    private String createOrderNumber() {
        long millis = System.currentTimeMillis();
        return String.format("#%06d", millis % 1000000);
    }
}
