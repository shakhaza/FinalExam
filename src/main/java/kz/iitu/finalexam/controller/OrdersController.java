package kz.iitu.finalexam.controller;

import kz.iitu.finalexam.model.Order;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;

// Экран Orders (Orders.fxml): активные заказы — те, что ещё готовятся (статус Preparing).
public class OrdersController extends OrderListController {

    @Override
    protected ArrayList<Order> loadOrders(String userId) throws SQLException, IOException {
        return ordersService.getActiveOrders(userId);
    }

    @Override
    protected String getEmptyText() {
        return "You have no active orders yet.";
    }
}
