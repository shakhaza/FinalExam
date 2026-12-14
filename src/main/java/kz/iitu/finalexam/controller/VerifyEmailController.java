package kz.iitu.finalexam.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

import kz.iitu.finalexam.authentication.SupabaseAuth;
import kz.iitu.finalexam.authentication.UserSession;
import kz.iitu.finalexam.repository.UserRepository;

import java.io.IOException;
import java.sql.SQLException;

public class VerifyEmailController {

    @FXML
    private Button logoButton;

    @FXML
    private TextField codeField;

    @FXML
    private Label errorLabel;

    @FXML
    private Button submitButton;

    private String email;
    private boolean loginMode = false;

    private UserSession userSession;
    private SupabaseAuth supabaseAuth;
    private UserRepository userRepository;

    public VerifyEmailController() {
        supabaseAuth = new SupabaseAuth();
        userRepository = new UserRepository();
    }

    // Registration
    public void setEmail(String email) {
        this.email = email;
        loginMode = false;
    }

    // Login
    public void setUserSession(UserSession userSession) {
        this.userSession = userSession;
        this.email = userSession.getEmail();
        loginMode = true;

        submitButton.setText("Verify and sign in");
    }

    // Show error message
    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }

    // Show back button
    @FXML
    private void showBack() {
        logoButton.setText("← Back");
    }

    // Show logo
    @FXML
    private void showLogo() {
        logoButton.setText("COFFEE HOUSE");
    }

    // Open login page
    @FXML
    private void onBack() {

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/kz/iitu/finalexam/fxml/Login.fxml")
            );

            Parent root = loader.load();
            submitButton.getScene().setRoot(root);

        } catch (IOException e) {
            e.printStackTrace();
            showError("Could not open login page.");
        }
    }

    // Open dashboard
    private void openDashBoard() throws IOException {

        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/kz/iitu/finalexam/fxml/DashBoard.fxml")
        );

        Parent root = loader.load();

        DashboardController controller = loader.getController();
        controller.setUserSession(userSession);

        submitButton.getScene().setRoot(root);
    }

    // Save profile using JDBC
    private void saveProfile() {

        try {
            userRepository.saveProfile(userSession);

            System.out.println("Profile saved successfully!");

        } catch (SQLException e) {
            e.printStackTrace();
            showError("Database error. Please sign in again.");
            return;
        } catch (IOException e) {
            e.printStackTrace();
            showError("Could not save profile. Please sign in again.");
            return;
        }

        try {
            openDashBoard();

        } catch (IOException e) {
            e.printStackTrace();
            showError("Could not open dashboard.");
        }
    }

    // Verify code
    @FXML
    private void onSubmit() {

        String code = codeField.getText().trim();

        if (code.isEmpty()) {
            showError("Please enter verification code!");
            return;
        }

        if (email == null || email.isEmpty()) {
            showError("Email is missing.");
            return;
        }

        try {

            if (loginMode) {

                supabaseAuth.verifyLoginOtp(email, code);

                System.out.println("Login verified successfully!");

                submitButton.setDisable(true);
                saveProfile();

            } else {

                supabaseAuth.verifyOtp(email, code);

                System.out.println("Email verified successfully!");

                onBack();
            }

        } catch (IOException e) {
            showError("Check your code and internet connection.");
        } catch (InterruptedException e) {
            showError("Request interrupted!");
        }
    }
}