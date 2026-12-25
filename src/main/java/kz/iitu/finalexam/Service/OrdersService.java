package kz.iitu.finalexam.Service;

import kz.iitu.finalexam.authentication.UserSession;
import kz.iitu.finalexam.model.Order;
import kz.iitu.finalexam.model.OrderItem;
import kz.iitu.finalexam.model.Receipt;
import kz.iitu.finalexam.repository.OrderRepository;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;

// Логика заказов: создать заказ из корзины, сделать чек, получить историю заказов.
// Сам SQL здесь не пишем — для этого есть OrderRepository.
public class OrdersService {
    // Сколько секунд готовится заказ, пока не станет Ready
    public static final int PREPARATION_SECONDS = 5;

    private OrderRepository orderRepository;

    public OrdersService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    // Создаёт заказ для пользователя из позиций корзины и сохраняет его в базе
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

    // Чек для готового заказа: имя клиента берём у пользователя (если имени нет — email)
    public Receipt createReceipt(Order order, UserSession user) {
        String name = user.getName();
        if (name == null || name.trim().isEmpty())
            name = user.getEmail();

        return new Receipt(order, name);
    }

    // Все заказы пользователя для экрана History, новые сверху
    public ArrayList<Order> getHistory(String userId) throws SQLException, IOException {
        ArrayList<Order> orders = orderRepository.findByUserId(userId);
        for (int i = 0; i < orders.size(); i++)
            updateStatus(orders.get(i));
        return orders;
    }

    // Если время приготовления прошло, переводим заказ из Preparing в Ready и записываем это в базу.
    // Проверяем в момент открытия истории, поэтому отдельный поток с таймером не нужен.
    private void updateStatus(Order order) throws SQLException, IOException {
        if (order.isActive() && order.isPreparationFinished(PREPARATION_SECONDS)) {
            order.moveToNextStatus();
            orderRepository.updateStatus(order.getId(), order.getStatus());
        }
    }

    // Номер заказа из последних 6 цифр текущего времени, например "#482913"
    private String createOrderNumber() {
        long millis = System.currentTimeMillis();
        return String.format("#%06d", millis % 1000000);
    }
}
