package kz.iitu.finalexam.controller;

import kz.iitu.finalexam.model.Order;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;

// Экран History (History.fxml): завершённые и отменённые заказы.
public class HistoryController extends OrderListController {

    @Override
    protected ArrayList<Order> loadOrders(int userId) throws SQLException, IOException {
        return ordersService.getHistory(userId);
    }

    @Override
    protected String getEmptyText() {
        return "Your history is empty. Finished orders will appear here.";
    }
}
