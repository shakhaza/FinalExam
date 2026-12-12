package kz.iitu.finalexam.Service;

import kz.iitu.finalexam.model.Order;
import kz.iitu.finalexam.model.OrderItem;
import kz.iitu.finalexam.model.User;
import kz.iitu.finalexam.repository.OrderRepository;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;

// Логика заказов: создать заказ из корзины, получить активные заказы и историю.
// Сам SQL здесь не пишем — для этого есть OrderRepository.
public class OrdersService {
    private OrderRepository orderRepository;

    public OrdersService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    // Создаёт заказ для пользователя из позиций корзины и сохраняет его в базе
    public Order placeOrder(User user, ArrayList<OrderItem> items) throws SQLException, IOException {
        if (user == null)
            throw new IllegalStateException("Please log in first");

        if (items == null || items.isEmpty())
            throw new IllegalStateException("The cart is empty");

        Order order = new Order(user.getId(), createOrderNumber());
        for (int i = 0; i < items.size(); i++)
            order.addItem(items.get(i));

        order.calculateTotal();
        orderRepository.save(order);
        return order;
    }

    // Заказы, которые ещё не завершены и не отменены (кнопка Orders)
    public ArrayList<Order> getActiveOrders(int userId) throws SQLException, IOException {
        return filterOrders(orderRepository.findByUserId(userId), true);
    }

    // Завершённые и отменённые заказы (кнопка History)
    public ArrayList<Order> getHistory(int userId) throws SQLException, IOException {
        return filterOrders(orderRepository.findByUserId(userId), false);
    }

    // Оставляет только активные (active = true) или только завершённые (active = false) заказы
    private ArrayList<Order> filterOrders(ArrayList<Order> orders, boolean active) {
        ArrayList<Order> result = new ArrayList<>();
        for (int i = 0; i < orders.size(); i++) {
            if (orders.get(i).isActive() == active)
                result.add(orders.get(i));
        }
        return result;
    }

    // Номер заказа из последних 6 цифр текущего времени, например "#482913"
    private String createOrderNumber() {
        long millis = System.currentTimeMillis();
        return String.format("#%06d", millis % 1000000);
    }
}
