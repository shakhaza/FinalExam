package kz.iitu.finalexam.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;

import kz.iitu.finalexam.authentication.Session;
import kz.iitu.finalexam.authentication.UserSession;

// Экран Profile: показывает имя и email пользователя, который сейчас вошёл.
// Данные берём из Session, сам контроллер ничего не хранит.
public class ProfileController {

    @FXML
    private Label nameLabel;

    @FXML
    private Label emailLabel;

    @FXML
    public void initialize() {
        UserSession user = Session.getCurrentUser();

        if (user == null) {
            nameLabel.setText("You are not logged in");
            emailLabel.setText("-");
            return;
        }

        nameLabel.setText(user.getName());
        emailLabel.setText(user.getEmail());
    }
}
