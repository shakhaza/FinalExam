package kz.iitu.finalexam.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

import kz.iitu.finalexam.Service.UserService;
import kz.iitu.finalexam.authentication.UserSession;

import java.io.IOException;
import java.sql.SQLException;

// Экран Settings (Settings.fxml): пользователь может поменять своё имя.
public class SettingsController {

    @FXML
    private TextField nameField;

    @FXML
    private Label emailLabel;

    @FXML
    private Label messageLabel;

    @FXML
    private Button saveButton;

    private UserService userService = new UserService();
    private UserSession user;
    private DashboardController dashboard;

    // Dashboard передаёт пользователя и себя, чтобы после сохранения обновить имя в шапке
    public void showSettings(UserSession user, DashboardController dashboard) {
        this.user = user;
        this.dashboard = dashboard;

        if (user == null) {
            nameField.setDisable(true);
            saveButton.setDisable(true);
            messageLabel.setText("You are not logged in.");
            return;
        }

        nameField.setText(user.getName());
        emailLabel.setText(user.getEmail());
    }

    @FXML
    private void saveName() {
        try {
            String name = userService.changeName(user, nameField.getText());
            nameField.setText(name);
            dashboard.updateUserName(name);
            messageLabel.setText("Your name is saved.");

        } catch (IllegalArgumentException | IllegalStateException e) {
            messageLabel.setText(e.getMessage());

        } catch (SQLException e) {
            messageLabel.setText("Database error! Could not save your name.");

        } catch (IOException e) {
            messageLabel.setText("Configuration file error!");
        }
    }
}
