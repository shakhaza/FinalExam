package kz.iitu.finalexam.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import kz.iitu.finalexam.authentication.AuthService;
import kz.iitu.finalexam.authentication.PasswordService;
import kz.iitu.finalexam.authentication.Session;
import kz.iitu.finalexam.model.User;
import kz.iitu.finalexam.repository.UserRepository;

import java.io.IOException;
import java.sql.SQLException;

public class LoginController {

    @FXML
    private Label titleLabel;

    @FXML
    private TextField fullNameField;

    @FXML
    private TextField loginField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private PasswordField repeatField;

    @FXML
    private Label errorLabel;

    private AuthService authService;
    private boolean registerMode = false;

    public LoginController() {
        UserRepository userRepository = new UserRepository();
        PasswordService passwordService = new PasswordService();

        authService = new AuthService(userRepository, passwordService);
    }

    @FXML
    public void initialize() {
        errorLabel.setText("");
    }

    // Registration
    private void handleRegistration() {

        String fullName = fullNameField.getText();
        String email = loginField.getText();
        String password = passwordField.getText();
        String repeatPassword = repeatField.getText();

        // Check passwords
        if (!password.equals(repeatPassword)) {
            errorLabel.setText("Passwords do not match!");
            return;
        }

        try {
            boolean registered = authService.register(fullName, email, password);

            if (registered) {

                errorLabel.setText("Registration successful!");

                registerMode = false;
                titleLabel.setText("Welcome back!");

                fullNameField.setVisible(false);
                fullNameField.setManaged(false);

                repeatField.setVisible(false);
                repeatField.setManaged(false);

                fullNameField.clear();
                loginField.clear();
                passwordField.clear();
                repeatField.clear();

            } else
                errorLabel.setText("Email already exists or check your fields!");
        } catch (SQLException e) {
            e.printStackTrace();
            errorLabel.setText("Database error!");

        } catch (IOException e) {
            e.printStackTrace();
            errorLabel.setText("Configuration file error!");
        }
    }


    // Login
    @FXML
    public void onLogin() {

        if (registerMode == true) {
            errorLabel.setText("Please create your account first!");
            return;
        }

        String email = loginField.getText();
        String password = passwordField.getText();

        try {
            User user = authService.login(email, password);
            if (user != null) {
                Session.login(user);

                FXMLLoader loader = new FXMLLoader(getClass().getResource("/kz/iitu/finalexam/fxml/DashBoard.fxml"));

                Scene scene = new Scene(loader.load(), 1200, 750);

                Stage stage = (Stage) loginField.getScene().getWindow();

                stage.setScene(scene);

            } else
                errorLabel.setText("Incorrect email or password!");


        } catch (SQLException e) {
            e.printStackTrace();
            errorLabel.setText("Database error!");

        } catch (IOException e) {
            e.printStackTrace();
            errorLabel.setText("Configuration file error!");
        }
    }


    // Register button
    @FXML
    public void onRegister() {

        if (registerMode == false) {

            registerMode = true;
            titleLabel.setText("Create account");

            fullNameField.setVisible(true);
            fullNameField.setManaged(true);

            repeatField.setVisible(true);
            repeatField.setManaged(true);

            errorLabel.setText("");

        } else
            handleRegistration();

    }
}
