package kz.iitu.finalexam.Service;

import kz.iitu.finalexam.model.Order;
import kz.iitu.finalexam.repository.OrderRepository;

import java.io.IOException;
import java.sql.SQLException;

// Таймер приготовления: работает в отдельном потоке, ждёт несколько секунд,
// потом переводит заказ из Preparing в Ready и записывает новый статус в базу.
public class PreparationTimer implements Runnable {
    private Order order;
    private OrderRepository orderRepository;
    private int seconds;

    public PreparationTimer(Order order, OrderRepository orderRepository, int seconds) {
        this.order = order;
        this.orderRepository = orderRepository;
        this.seconds = seconds;
    }

    @Override
    public void run() {
        try {
            Thread.sleep(seconds * 1000);

            order.moveToNextStatus();
            orderRepository.updateStatus(order.getId(), order.getStatus());

        } catch (InterruptedException e) {
            // Поток попросили остановиться — восстанавливаем флаг прерывания и выходим
            Thread.currentThread().interrupt();

        } catch (SQLException e) {
            System.out.println("Could not save the order status: " + e.getMessage());

        } catch (IOException e) {
            System.out.println("Configuration file error: " + e.getMessage());
        }
    }
}
