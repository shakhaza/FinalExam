package kz.iitu.finalexam.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;

import kz.iitu.finalexam.authentication.UserSession;

// Экран Profile: показывает имя и email пользователя, который сейчас вошёл.
public class ProfileController {

    @FXML
    private Label nameLabel;

    @FXML
    private Label emailLabel;

    @FXML
    public void showProfile(UserSession user) {

        if (user == null) {
            nameLabel.setText("You are not logged in");
            emailLabel.setText("-");
            return;
        }

        String name = user.getName();
        nameLabel.setText(name == null || name.isBlank() ? user.getEmail() : name);
        emailLabel.setText(user.getEmail());
    }
}
