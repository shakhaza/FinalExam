package kz.iitu.finalexam.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.util.Duration;

import kz.iitu.finalexam.authentication.AuthService;
import kz.iitu.finalexam.authentication.UserSession;
import kz.iitu.finalexam.authentication.TrustedDevice;

import java.io.IOException;
import java.sql.SQLException;

public class VerifyEmailController {

    @FXML
    private Button logoButton;

    @FXML
    private Button submitButton;

    @FXML
    private TextField codeField;

    @FXML
    private Label emailLabel;

    @FXML
    private Label errorLabel;

    @FXML
    private Label clock;

    @FXML
    private CheckBox rememberDevice;

    private AuthService auth;
    private AuthService.Challenge challenge;
    private UserSession userSession;

    private Timeline timer;
    private long opened;

    public VerifyEmailController() {
        auth = new AuthService();
        timer = new Timeline();
    }


    // Get verification information
    public void setChallenge(AuthService.Challenge challenge) {

        this.challenge = challenge;

        emailLabel.setText(challenge.email());

        if (challenge.registration()) {
            submitButton.setText("Create account");
            rememberDevice.setSelected(false);
        } else {
            submitButton.setText("Verify and sign in");
            rememberDevice.setSelected(true);
        }

        startTimer();
    }


    // Verify code
    @FXML
    private void onSubmit() {

        if (userSession != null) {
            openDashboard();
            return;
        }

        String code = codeField.getText().trim();

        code = code.replaceAll("[\\s-]", "");

        if (code.isEmpty()) {
            showError("Please enter your code!");
            return;
        }

        if (!code.matches("[0-9]{6,10}")) {
            showError("Enter a valid verification code!");
            return;
        }

        try {

            userSession = auth.verify(challenge, code);

            if (rememberDevice.isSelected()) {
                saveDevice();
            }

            timer.stop();

            codeField.setDisable(true);
            rememberDevice.setDisable(true);

            openDashboard();

        } catch (SQLException e) {
            showDatabaseError(e);

        } catch (IOException e) {
            showError("Check your code or connection!");

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            showError("Request interrupted!");
        }
    }


    // Remember device
    private void saveDevice() {

        try {
            TrustedDevice device = new TrustedDevice();

            device.remember(userSession);

        } catch (IOException | SQLException e) {
            System.out.println("Device not saved!");
        }
    }


    // Open dashboard
    private void openDashboard() {

        String error = DashboardAccess.showDashboard(
                submitButton.getScene(), userSession
        );

        if (error != null) {
            showError(error);
            submitButton.setText("Retry");
        }
    }


    // Start timer
    private void startTimer() {

        opened = System.nanoTime();

        updateTimer();

        KeyFrame frame = new KeyFrame(Duration.seconds(1),
                new EventHandler<ActionEvent>() {

                    @Override
                    public void handle(ActionEvent event) {
                        updateTimer();
                    }
                }
        );

        timer.getKeyFrames().setAll(frame);
        timer.setCycleCount(Timeline.INDEFINITE);
        timer.playFromStart();
    }


    // Update timer
    private void updateTimer() {

        long time = (System.nanoTime() - opened) / 1000000000L;

        long minutes = time / 60;
        long seconds = time % 60;

        String text = String.format("%02d:%02d", minutes, seconds);

        clock.setText("Time elapsed  " + text);
    }


    // Back to login
    @FXML
    private void onBack() {

        try {

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/kz/iitu/finalexam/fxml/Login.fxml"));
            Parent root = loader.load();

            timer.stop();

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


    // Database errors
    private void showDatabaseError(SQLException e) {

        String state = e.getSQLState();

        if ("23505".equals(state)) {
            showError("Account already exists!");

        } else if ("P0002".equals(state)) {
            showError("Check your profile information!");

        } else {
            showError("Database error. Please retry!");
        }
    }


    // Show error
    private void showError(String message) {

        errorLabel.setText(message);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }
}