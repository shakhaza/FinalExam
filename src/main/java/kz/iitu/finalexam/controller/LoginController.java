package kz.iitu.finalexam.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import kz.iitu.finalexam.authentication.AuthService;
import kz.iitu.finalexam.authentication.TrustedDevice;
import kz.iitu.finalexam.authentication.UserSession;

import java.io.IOException;
import java.sql.SQLException;

public class LoginController {

    @FXML
    private TextField emailField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Label errorLabel;

    @FXML
    private Button submitButton;

    private AuthService auth;

    public LoginController() {
        auth = new AuthService();
    }

    // Login
    @FXML
    public void onSubmit() {

        String email = emailField.getText().trim();
        String password = passwordField.getText();

        if (email.isEmpty() || password.isEmpty()) {
            showError("Please fill in all fields!");
            return;
        }

        try {

            AuthService.LoginAttempt attempt = auth.login(email, password);
            if (attempt == null) {
                showError("Incorrect email or password!");
                return;
            }

            TrustedDevice device = new TrustedDevice();
            UserSession session = attempt.trustedSession(device);

            if (session != null) {
                openDashboard(session);
            } else {
                AuthService.Challenge challenge = auth.beginLogin(attempt);

                openVerifyEmail(challenge);
            }

        } catch (IllegalArgumentException e) {
            showError(e.getMessage());

        } catch (SQLException e) {
            showError("Database error!");

        } catch (IOException e) {
            showError("Check your email, password or connection!");

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            showError("Request interrupted!");
        }
    }

    // Open registration page
    @FXML
    public void onRegister() throws IOException {

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/kz/iitu/finalexam/fxml/Register.fxml"));

        Parent root = loader.load();
        submitButton.getScene().setRoot(root);
    }

    // Open verification page
    private void openVerifyEmail(AuthService.Challenge challenge)
            throws IOException {

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/kz/iitu/finalexam/fxml/VerifyEmail.fxml"));
        Parent root = loader.load();

        VerifyEmailController controller = loader.getController();

        controller.setChallenge(challenge);

        submitButton.getScene().setRoot(root);
    }

    // Open dashboard
    private void openDashboard(UserSession session) {

        String error = DashboardAccess.open(submitButton.getScene(), session);

        if (error != null) {
            showError(error);
        }
    }

    // Show error
    private void showError(String message) {

        errorLabel.setText(message);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }
}