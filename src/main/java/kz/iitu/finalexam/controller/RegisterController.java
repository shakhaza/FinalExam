package kz.iitu.finalexam.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import kz.iitu.finalexam.authentication.SupabaseAuth;

import java.io.IOException;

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

    private SupabaseAuth supabaseAuth = new SupabaseAuth();


    // Show Error
    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }


    // Show back button
    @FXML
    private void showBack() {
        logoButton.setText(" ← Back");
    }

    // Show logo
    @FXML
    private void showLogo() {

        logoButton.setText("COFFEE HOUSE");
    }


    // Back to login
    @FXML
    private void onBack() {

        try {
            Parent root = FXMLLoader.load(getClass().getResource("/kz/iitu/finalexam/fxml/Login.fxml"));
            submitButton.getScene().setRoot(root);
        } catch (IOException | IllegalStateException e) {
            showError("Could not open Login.fxml.");
        }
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
            showError("Please fill in all fields.");
            return;
        }


        // Check passwords
        if (!password.equals(repeatPassword)) {
            showError("Passwords do not match.");
            return;
        }


        // Prepare verification page
        Parent root;
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/kz/iitu/finalexam/fxml/VerifyEmail.fxml"));
            root = loader.load();
            VerifyEmailController controller = loader.getController();
            controller.setEmail(email);

        } catch (IOException | IllegalStateException e) {
            showError("Could not open VerifyEmail.fxml.");
            return;
        }


        // Create account
        try {
            supabaseAuth.signUp(fullName, email, password);
            submitButton.getScene().setRoot(root);
        } catch (IOException e) {
            showError("Registration failed. Check your details and connection.");
        } catch (InterruptedException e) {
            showError("Request interrupted.");
        }
    }
}
