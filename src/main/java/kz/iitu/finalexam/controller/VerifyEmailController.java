package kz.iitu.finalexam.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.geometry.Pos;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.beans.InvalidationListener;
import javafx.beans.Observable;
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
    private Button resend;

    @FXML
    private TextField codeField;

    @FXML
    private Label emailLabel;

    @FXML
    private Label errorLabel;

    @FXML
    private Label hint;

    @FXML
    private Label clock;

    @FXML
    private CheckBox rememberDevice;

    @FXML
    private HBox digits;

    private AuthService auth;
    private AuthService.Challenge challenge;
    private UserSession userSession;
    private Timeline timer;
    private long opened;
    private String recoveryEmail;
    private Label[] boxes = new Label[6];


    public VerifyEmailController() {
        auth = new AuthService();
        timer = new Timeline();
    }


    @FXML
    private void initialize() {

        for (int i = 0; i < boxes.length; i++) {
            boxes[i] = new Label();
            boxes[i].setPrefSize(48, 52);
            boxes[i].setAlignment(Pos.CENTER);
            boxes[i].getStyleClass().add("otp-box");
            digits.getChildren().add(boxes[i]);
        }

        codeField.textProperty().addListener(
                new InvalidationListener() {
                    @Override
                    public void invalidated(Observable value) {
                        renderDigits();
                    }
                }
        );

        renderDigits();
    }


    private void renderDigits() {
        String code = codeField.getText();
        code = code.replaceAll("[^0-9]", "");

        if (code.length() > 6)
            code = code.substring(0, 6);


        if (!codeField.getText().equals(code)) {
            codeField.setText(code);
            codeField.end();
        }


        for (int i = 0; i < 6; i++) {
            if (i < code.length())
                boxes[i].setText(code.substring(i, i + 1));
            else
                boxes[i].setText("");
        }
    }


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


    // Forgot password
    public void startRecovery(String email) throws IOException, SQLException, InterruptedException {
        auth.requestReset(email);
        recoveryEmail = email;

        emailLabel.setText(email);
        hint.setText("We sent a password reset code to");

        rememberDevice.setVisible(false);
        rememberDevice.setManaged(false);

        submitButton.setText("Verify code");

        startTimer();
    }


    @FXML
    private void onSubmit() {

        if (userSession != null) {
            openDashboard();
            return;
        }

        String code = codeField.getText();
        if (!code.matches("[0-9]{6}")) {
            showError("Enter 6 digits!");
            return;
        }

        try {
            if (recoveryEmail != null) {
                openPasswordForm(code);
                return;
            }

            userSession = auth.verify(challenge, code);
            if (rememberDevice.isSelected())
                saveDevice();


            timer.stop();
            resend.setDisable(true);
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


    private void saveDevice() {
        try {
            TrustedDevice device = new TrustedDevice();
            device.remember(userSession);

        } catch (IOException e) {
            System.out.println("Device not saved!");

        } catch (SQLException e) {
            System.out.println("Database error!");
        }
    }


    private void openDashboard() {
        String error = DashboardAccess.showDashboard(submitButton.getScene(), userSession);

        if (error != null) {
            showError(error);
            submitButton.setText("Retry");
        }
    }


    private void openPasswordForm(String code) throws IOException, InterruptedException {

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/kz/iitu/finalexam/fxml/ForgotPassword.fxml"));
        Parent root = loader.load();

        auth.verifyReset(recoveryEmail, code);
        ForgotPasswordController controller = loader.getController();

        controller.showNewPassword(auth);
        timer.stop();

        submitButton.getScene().setRoot(root);
    }


    @FXML
    private void onResend() {

        if (resend.isDisabled())
            return;

        try {
            if (recoveryEmail != null)
                auth.requestReset(recoveryEmail);
            else
                auth.resend(challenge);


            codeField.clear();

            errorLabel.setVisible(false);
            errorLabel.setManaged(false);

            focusCode();
            startTimer();

        } catch (IllegalArgumentException e) {
            showError(e.getMessage());

        } catch (IllegalStateException e) {
            showError(e.getMessage());

        } catch (SQLException e) {
            showDatabaseError(e);

        } catch (IOException e) {
            showError("Could not resend the code!");

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            showError("Request interrupted!");
        }
    }



    private void startTimer() {
        timer.stop();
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
        timer.play();
    }



    private void updateTimer() {

        long passed = (System.nanoTime() - opened) / 1000000000L;

        long left = 60 - passed;

        if (left <= 0) {

            timer.stop();
            resend.setDisable(false);
            clock.setText("Didn't get a code?");

        } else {

            resend.setDisable(true);

            long minutes = left / 60;
            long seconds = left % 60;

            String text = String.format("%02d:%02d", minutes, seconds);

            clock.setText("Resend in " + text);
        }
    }



    @FXML
    private void focusCode() {
        codeField.requestFocus();
        codeField.end();
    }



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



    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }
}