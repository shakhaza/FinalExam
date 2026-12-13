package kz.iitu.finalexam.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;
import javafx.stage.Stage;

import kz.iitu.finalexam.authentication.SupabaseAuth;
import kz.iitu.finalexam.authentication.UserSession;

import java.io.IOException;
import java.util.Optional;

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

    private SupabaseAuth supabaseAuth;
    private boolean registerMode = false;


    public LoginController() {
        supabaseAuth = new SupabaseAuth();
    }

    @FXML
    public void initialize() {
        errorLabel.setText("");
    }

    // Registration account
    private void handleRegistration() {

        String fullName = fullNameField.getText();
        String email = loginField.getText();
        String password = passwordField.getText();
        String repeatPassword = repeatField.getText();

        // Check passwords
        if (fullName.isEmpty() || email.isEmpty() || password.isEmpty() || repeatPassword.isEmpty()) {
            errorLabel.setText("Please fill in all fields");
            return;
        }

        if (!password.equals(repeatPassword)) {
            errorLabel.setText("Password do not match!");
            return;
        }

        try {
            supabaseAuth.signUp(fullName, email, password);

            errorLabel.setText("Verifaciton code sent to you email checking");

            TextInputDialog dialog = new TextInputDialog();
            dialog.setTitle("Email Verifaction");
            dialog.setHeaderText("Enter your 8-digit code");
            dialog.setContentText("Verification code");

            Optional<String> result = dialog.showAndWait();

            if (result.isPresent()) {
                String code = result.get();

                supabaseAuth.verifyOtp(email, code);

                errorLabel.setText("Email verified! You can login now.");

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
            }

        } catch (IOException e) {
            e.printStackTrace();
            errorLabel.setText("Registration or verification failed!");
        } catch (InterruptedException e) {

            errorLabel.setText("Request interrupted!");
        }

    }


    // Login
    @FXML
    public void onLogin() {

        if (registerMode) {
            errorLabel.setText("Please finish registration first!");
            return;
        }

        String email = loginField.getText();
        String password = passwordField.getText();

        if (email.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Please enter email and password!");
            return;
        }

        try {
            UserSession userSession  = supabaseAuth.login(email,password);
            System.out.println("Login successful!");
            System.out.println("User ID: " + userSession.getUserId());
            System.out.println("Name: " + userSession.getName());
            System.out.println("Email: " + userSession.getEmail());

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/kz/iitu/finalexam/fxml/DashBoard.fxml"));

            Scene scene = new Scene(loader.load(), 1200, 750);

            DashboardController controller = loader.getController();
            controller.

            Stage stage = (Stage) loginField.getScene().getWindow();
            stage.setScene(scene);
        } catch (IOException e) {
            e.printStackTrace();
            errorLabel.setText("Incorrect email or password!");

        } catch (InterruptedException e) {
            errorLabel.setText("Something went wrong!");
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
