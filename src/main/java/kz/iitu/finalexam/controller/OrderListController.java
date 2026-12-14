package kz.iitu.finalexam.controller;

import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import kz.iitu.finalexam.Service.OrdersService;
import kz.iitu.finalexam.authentication.Session;
import kz.iitu.finalexam.authentication.UserSession;
import kz.iitu.finalexam.model.Order;
import kz.iitu.finalexam.model.OrderItem;
import kz.iitu.finalexam.repository.OrderRepository;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;

// Общая часть экранов Orders и History: берёт заказы вошедшего пользователя и рисует их карточками.
// Какие именно заказы показать, решает наследник через метод loadOrders (полиморфизм).
public abstract class OrderListController {

    @FXML
    protected VBox ordersContainer;

    protected OrdersService ordersService = new OrdersService(new OrderRepository());

    // Наследник возвращает свои заказы: активные (Orders) или завершённые (History)
    protected abstract ArrayList<Order> loadOrders(String userId) throws SQLException, IOException;

    // Текст, который показываем, если заказов нет
    protected abstract String getEmptyText();

    @FXML
    public void initialize() {
        UserSession user = Session.getCurrentUser();
        if (user == null) {
            showText("You are not logged in");
            return;
        }

        try {
            ArrayList<Order> orders = loadOrders(user.getUserId());
            if (orders.isEmpty())
                showText(getEmptyText());

            for (int i = 0; i < orders.size(); i++)
                ordersContainer.getChildren().add(createOrderCard(orders.get(i)));

        } catch (SQLException e) {
            e.printStackTrace();
            showText("Database error! Could not load orders.");

        } catch (IOException e) {
            e.printStackTrace();
            showText("Configuration file error!");
        }
    }

    private void showText(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("secondary-text");
        ordersContainer.getChildren().add(label);
    }

    // Карточка заказа: номер и статус, время, позиции, итоговая сумма
    private VBox createOrderCard(Order order) {
        Label dateLabel = new Label(order.getCreatedAt());
        dateLabel.getStyleClass().add("secondary-text");

        VBox card = new VBox(6);
        card.getStyleClass().add("cart-item");
        card.getChildren().addAll(createHeader(order), dateLabel);
        addItemLines(card, order.getItems());

        Label totalLabel = new Label("Total: " + order.getTotal() + " ₸");
        totalLabel.getStyleClass().add("product-price");
        card.getChildren().add(totalLabel);
        return card;
    }

    // Верх карточки: номер заказа слева, статус справа
    private HBox createHeader(Order order) {
        Label numberLabel = new Label("Order " + order.getNumber());
        numberLabel.getStyleClass().add("product-name");

        Label statusLabel = new Label(order.getStatus());
        statusLabel.getStyleClass().add("product-stock");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox header = new HBox(10);
        header.setAlignment(Pos.CENTER_LEFT);
        header.getChildren().addAll(numberLabel, spacer, statusLabel);
        return header;
    }

    // По одной строке на позицию: "2 x Milk Coffee (M)   6560 ₸"
    private void addItemLines(VBox card, ArrayList<OrderItem> items) {
        for (int i = 0; i < items.size(); i++) {
            OrderItem item = items.get(i);
            String text = item.getQuantity() + " x " + item.getName() + " (" + item.getSize() + ")   "
                    + item.getTotal() + " ₸";

            Label line = new Label(text);
            line.getStyleClass().add("product-stock");
            card.getChildren().add(line);
        }
    }
}
