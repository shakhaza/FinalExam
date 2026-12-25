package kz.iitu.finalexam.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import kz.iitu.finalexam.authentication.AuthService;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Locale;

public class ForgotPasswordController {

    @FXML
    private Label heading;

    @FXML
    private Label hint;

    @FXML
    private Label errorLabel;

    @FXML
    private TextField emailField;

    @FXML
    private VBox passwordBox;

    @FXML
    private PasswordField password;

    @FXML
    private PasswordField repeat;

    @FXML
    private Button submit;

    private AuthService verifiedAuth;



    public void setEmail(String email) {
        emailField.setText(email);
    }


    public void showNewPassword(AuthService verified) {
        verifiedAuth = verified;
        heading.setText("New password");
        hint.setText("Use at least 8 characters. Save within 5 minutes.");

        display(emailField, false);
        display(passwordBox, true);
        submit.setText("Save password");
    }


    @FXML
    private void onSubmit() {
        if (verifiedAuth == null)
            sendCode();
        else
            savePassword();

    }



    private void sendCode() {
        String email = emailField.getText().trim().toLowerCase(Locale.ROOT);

        if (!AuthService.isValidEmail(email)) {
            showError("Enter a valid email address.");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/kz/iitu/finalexam/fxml/VerifyEmail.fxml"));
            Parent root = loader.load();
            VerifyEmailController controller = loader.getController();

            controller.startRecovery(email);
            submit.getScene().setRoot(root);

        } catch (IllegalArgumentException e) {
            showError(e.getMessage());

        } catch (IOException | SQLException e) {
            showError("Could not request a code. Try again later.");

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            showError("Request interrupted.");
        }
    }


    private void savePassword() {
        String newPassword = password.getText();
        String confirmation = repeat.getText();

        try {
            verifiedAuth.resetPassword(newPassword, confirmation);
            showSuccess();
        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
        } catch (IllegalStateException e) {
            showError(e.getMessage());
        } catch (IOException e) {
            showError("Could not read configuration file!");
        } catch (SQLException e) {
            showError("Database error!");
        }
    }


    private void showSuccess() {
        password.clear();
        repeat.clear();

        display(passwordBox, false);
        display(errorLabel, false);

        submit.setDisable(true);
        display(submit, false);
        heading.setText("Password updated");
        hint.setText("Sign in with your new password. All remembered devices have been cleared.");
    }


    @FXML
    private void onBack() {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/kz/iitu/finalexam/fxml/Login.fxml"));
            submit.getScene().setRoot(root);
        } catch (IOException e) {
            showError("Could not load sign in.");
        }
    }


    private void showError(String message) {
        errorLabel.setText(message);
        display(errorLabel, true);
    }


    private void display(Node node, boolean show) {
        node.setVisible(show);
        node.setManaged(show);
    }
}