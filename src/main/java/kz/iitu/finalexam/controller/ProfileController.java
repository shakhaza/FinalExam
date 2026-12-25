package kz.iitu.finalexam.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

import kz.iitu.finalexam.Service.OrdersService;
import kz.iitu.finalexam.authentication.UserSession;
import kz.iitu.finalexam.model.Order;
import kz.iitu.finalexam.repository.OrderRepository;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;

// Экран Profile: аватар с буквой имени, имя, email и число активных и завершённых заказов.
// Если пользователь не вошёл, показываем только карточку с просьбой войти.
public class ProfileController {

    @FXML
    private VBox profileBox;

    @FXML
    private VBox guestBox;

    @FXML
    private Label avatarLabel;

    @FXML
    private Label nameLabel;

    @FXML
    private Label emailLabel;

    @FXML
    private Label activeCountLabel;

    @FXML
    private Label finishedCountLabel;

    private OrdersService ordersService = new OrdersService(new OrderRepository());

    public void showProfile(UserSession user) {
        if (user == null) {
            showGuest();
            return;
        }

        String name = user.getName();
        if (name == null || name.isBlank()) {
            name = user.getEmail();
        }

        nameLabel.setText(name);
        emailLabel.setText(user.getEmail());
        avatarLabel.setText(getInitial(name));
        showOrderCounts(user.getUserId());
    }

    // Прячем блок профиля и показываем карточку "Please log in..."
    private void showGuest() {
        profileBox.setVisible(false);
        profileBox.setManaged(false);
        guestBox.setVisible(true);
        guestBox.setManaged(true);
    }

    // Числа для плиток берём из базы; если база недоступна, оставляем "-" без окна с ошибкой
    private void showOrderCounts(String userId) {
        try {
            ArrayList<Order> orders = ordersService.getHistory(userId);
            int active = 0;
            for (int i = 0; i < orders.size(); i++) {
                if (orders.get(i).isActive()) {
                    active++;
                }
            }
            int finished = orders.size() - active;
            activeCountLabel.setText(String.valueOf(active));
            finishedCountLabel.setText(String.valueOf(finished));
        } catch (SQLException | IOException | IllegalArgumentException e) {
            // IllegalArgumentException — если id пользователя не похож на UUID
            activeCountLabel.setText("-");
            finishedCountLabel.setText("-");
        }
    }

    // Первая буква имени (или email) заглавной; если текста нет — знак вопроса
    private String getInitial(String text) {
        if (text == null || text.isBlank()) {
            return "?";
        }
        return text.trim().substring(0, 1).toUpperCase();
    }
}
