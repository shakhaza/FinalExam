package kz.iitu.finalexam.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import kz.iitu.finalexam.authentication.SupabaseAuth;
import kz.iitu.finalexam.authentication.UserSession;

import java.io.IOException;

public class LoginController {

    @FXML
    private TextField emailField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Label errorLabel;

    @FXML
    private Button submitButton;

    private SupabaseAuth supabaseAuth;

    public LoginController() {
        supabaseAuth = new SupabaseAuth();
    }

    // Show error message
    public void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }

    // Open registration page
    @FXML
    public void onRegister() throws IOException {

        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/kz/iitu/finalexam/fxml/Register.fxml")
        );

        Parent root = loader.load();
        submitButton.getScene().setRoot(root);
    }

    // Open verification page
    private void openVerifyEmail(UserSession userSession) throws IOException {

        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/kz/iitu/finalexam/fxml/VerifyEmail.fxml")
        );

        Parent root = loader.load();

        VerifyEmailController controller = loader.getController();
        controller.setUserSession(userSession);

        submitButton.getScene().setRoot(root);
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

        UserSession userSession;

        try {
            userSession = supabaseAuth.login(email, password);

            System.out.println("Password verified!");

        } catch (IOException e) {
            showError("Check your email, password or connection.");
            return;
        } catch (InterruptedException e) {
            showError("Request interrupted!");
            return;
        }

        try {
            supabaseAuth.sendLoginOtp(userSession.getEmail());

            System.out.println("Verification code sent!");

        } catch (IOException e) {
            e.printStackTrace();
            showError("Could not send verification code.");
            return;
        } catch (InterruptedException e) {
            showError("Request interrupted!");
            return;
        }

        try {
            openVerifyEmail(userSession);

        } catch (IOException e) {
            e.printStackTrace();
            showError("Could not open verification page.");
        }
    }
}