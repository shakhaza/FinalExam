package kz.iitu.finalexam.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;

import kz.iitu.finalexam.authentication.Session;
import kz.iitu.finalexam.model.User;

// Экран Profile: показывает имя и email пользователя, который сейчас вошёл.
// Данные берём из Session, сам контроллер ничего не хранит.
public class ProfileController {

    @FXML
    private Label nameLabel;

    @FXML
    private Label emailLabel;

    @FXML
    public void initialize() {
        User user = Session.getCurrentUser();

        if (user == null) {
            nameLabel.setText("You are not logged in");
            emailLabel.setText("-");
            return;
        }

        nameLabel.setText(user.getFullName());
        emailLabel.setText(user.getEmail());
    }
}
