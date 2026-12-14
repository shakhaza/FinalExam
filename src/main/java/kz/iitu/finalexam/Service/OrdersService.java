package kz.iitu.finalexam.Service;

import kz.iitu.finalexam.authentication.UserSession;
import kz.iitu.finalexam.model.Order;
import kz.iitu.finalexam.model.OrderItem;
import kz.iitu.finalexam.model.Receipt;
import kz.iitu.finalexam.repository.OrderRepository;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;

// Логика заказов: создать заказ из корзины, запустить его приготовление, получить активные заказы и историю.
// Сам SQL здесь не пишем — для этого есть OrderRepository.
public class OrdersService {
    // Сколько секунд готовится заказ, пока не станет Ready
    public static final int PREPARATION_SECONDS = 5;

    private OrderRepository orderRepository;

    public OrdersService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    // Создаёт заказ для пользователя из позиций корзины, сохраняет его в базе и запускает таймер приготовления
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
        startTimer(order);
        return order;
    }

    // Чек для готового заказа: имя клиента берём у пользователя (если имени нет — email)
    public Receipt createReceipt(Order order, UserSession user) {
        String name = user.getName();
        if (name == null || name.trim().isEmpty())
            name = user.getEmail();

        return new Receipt(order, name);
    }

    // Запускает отдельный поток, который через PREPARATION_SECONDS секунд переведёт заказ в Ready.
    // Daemon-поток не мешает закрыть приложение.
    private void startTimer(Order order) {
        Thread thread = new Thread(new PreparationTimer(order, orderRepository, PREPARATION_SECONDS));
        thread.setDaemon(true);
        thread.start();
    }

    // Заказы, которые ещё готовятся — статус Preparing (кнопка Orders)
    public ArrayList<Order> getActiveOrders(String userId) throws SQLException, IOException {
        return filterOrders(orderRepository.findByUserId(userId), true);
    }

    // Готовые заказы — статус Ready (кнопка History)
    public ArrayList<Order> getHistory(String userId) throws SQLException, IOException {
        return filterOrders(orderRepository.findByUserId(userId), false);
    }

    // Оставляет только активные (active = true) или только готовые (active = false) заказы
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