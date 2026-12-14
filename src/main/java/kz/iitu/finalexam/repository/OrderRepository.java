package kz.iitu.finalexam.repository;

import kz.iitu.finalexam.DataBase.DataBaseConnection;
import kz.iitu.finalexam.model.Order;
import kz.iitu.finalexam.model.OrderItem;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.UUID;

// Хранилище заказов (паттерн Repository): весь SQL для таблиц orders и order_items.
public class OrderRepository {

    // Сохраняет заказ вместе с позициями в одной транзакции: либо всё, либо ничего
    public void save(Order order) throws SQLException, IOException {
        try (Connection connection = DataBaseConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                int orderId = insertOrder(connection, order);
                insertItems(connection, orderId, order.getItems());
                connection.commit();
                order.setId(orderId);
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        }
    }

    // Все заказы пользователя, новые сверху. userId — UUID строкой, в базе колонка типа uuid
    public ArrayList<Order> findByUserId(String userId) throws SQLException, IOException {
        String sql = "SELECT id, user_id, number, status, total, created_at FROM orders "
                + "WHERE user_id = ? ORDER BY created_at DESC, id DESC";
        ArrayList<Order> orders = new ArrayList<>();

        try (Connection connection = DataBaseConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setObject(1, UUID.fromString(userId));

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next())
                    orders.add(readOrder(rs));
            }

            for (int i = 0; i < orders.size(); i++)
                loadItems(connection, orders.get(i));
        }

        return orders;
    }

    // Записывает новый статус заказа (его вызывает поток таймера, когда заказ готов)
    public void updateStatus(int orderId, String status) throws SQLException, IOException {
        String sql = "UPDATE orders SET status = ? WHERE id = ?";

        try (Connection connection = DataBaseConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, status);
            ps.setInt(2, orderId);

            ps.executeUpdate();
        }
    }

    // Вставляет строку в orders и возвращает id, который выдала база
    private int insertOrder(Connection connection, Order order) throws SQLException {
        String sql = "INSERT INTO orders (user_id, number, status, total, created_at) "
                + "VALUES (?, ?, ?, ?, ?) RETURNING id";
        Timestamp now = new Timestamp(System.currentTimeMillis());

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            // колонка user_id типа uuid: передаём объект UUID, а не строку
            ps.setObject(1, UUID.fromString(order.getUserId()));
            ps.setString(2, order.getNumber());
            ps.setString(3, order.getStatus());
            ps.setInt(4, order.getTotal());
            ps.setTimestamp(5, now);

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                order.setCreatedAt(formatTime(now));
                return rs.getInt("id");
            }
        }
    }

    // Вставляет все позиции заказа одним пакетом (batch)
    private void insertItems(Connection connection, int orderId, ArrayList<OrderItem> items) throws SQLException {
        String sql = "INSERT INTO order_items (order_id, name, size, quantity, unit_price) VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            for (int i = 0; i < items.size(); i++) {
                OrderItem item = items.get(i);
                ps.setInt(1, orderId);
                ps.setString(2, item.getName());
                ps.setString(3, item.getSize());
                ps.setInt(4, item.getQuantity());
                ps.setInt(5, item.getUnitPrice());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    // Читает позиции одного заказа и добавляет их в объект Order
    private void loadItems(Connection connection, Order order) throws SQLException {
        String sql = "SELECT name, size, quantity, unit_price FROM order_items WHERE order_id = ? ORDER BY id";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, order.getId());

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    OrderItem item = new OrderItem(
                            rs.getString("name"),
                            rs.getString("size"),
                            rs.getInt("quantity"),
                            rs.getInt("unit_price")
                    );
                    order.addItem(item);
                }
            }
        }
    }

    // Создаёт объект Order из текущей строки результата
    private Order readOrder(ResultSet rs) throws SQLException {
        return new Order(
                rs.getInt("id"),
                rs.getString("user_id"),
                rs.getString("number"),
                rs.getString("status"),
                rs.getInt("total"),
                formatTime(rs.getTimestamp("created_at"))
        );
    }

    // Время в виде "2026-12-12 16:45" (без секунд)
    private String formatTime(Timestamp time) {
        if (time == null)
            return "";
        return time.toString().substring(0, 16);
    }
}
