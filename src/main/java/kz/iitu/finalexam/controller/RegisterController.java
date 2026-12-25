package kz.iitu.finalexam.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import kz.iitu.finalexam.authentication.AuthService;

import java.io.IOException;
import java.sql.SQLException;

public class RegisterController {

    @FXML
    private Button logoButton;

    @FXML
    private TextField fullNameField;

    @FXML
    private TextField emailField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private PasswordField repeatField;

    @FXML
    private Label errorLabel;

    @FXML
    private Button submitButton;

    private AuthService auth;

    public RegisterController() {
        auth = new AuthService();
    }

    // Registration
    @FXML
    private void onSubmit() {
        String fullName = fullNameField.getText().trim();
        String email = emailField.getText().trim();
        String password = passwordField.getText();
        String repeatPassword = repeatField.getText();

        // Check empty fields
        if (fullName.isEmpty() || email.isEmpty() || password.isEmpty() || repeatPassword.isEmpty()) {
            showError("Please fill in all fields!");
            return;
        }

        // Check passwords
        if (!password.equals(repeatPassword)) {
            showError("Passwords do not match!");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/kz/iitu/finalexam/fxml/VerifyEmail.fxml"));
            Parent root = loader.load();
            VerifyEmailController controller = loader.getController();


            AuthService.Challenge challenge = auth.register(fullName, email, password);
            controller.setChallenge(challenge);
            submitButton.getScene().setRoot(root);

        } catch (IllegalArgumentException e) {
            showError(e.getMessage());

        } catch (SQLException e) {
            showError("Database error!");

        } catch (IOException e) {
            showError("Registration or verification page error!");

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            showError("Request interrupted!");
        }
    }

    // Back to login
    @FXML
    private void onBack() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/kz/iitu/finalexam/fxml/Login.fxml"));
            Parent root = loader.load();
            submitButton.getScene().setRoot(root);
        } catch (IOException e) {
            showError("Could not open login page!");
        }
    }


    @FXML
    private void showBack() {
        logoButton.setText("← Back");
    }

    @FXML
    private void showLogo() {
        logoButton.setText("COFFEE HOUSE");
    }


    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }
}