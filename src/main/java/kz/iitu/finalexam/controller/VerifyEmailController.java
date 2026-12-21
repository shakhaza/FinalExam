package kz.iitu.finalexam.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.layout.HBox;
import javafx.geometry.Pos;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.util.Duration;
import javafx.application.Platform;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.scene.input.MouseEvent;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.beans.InvalidationListener;
import javafx.beans.Observable;

import kz.iitu.finalexam.authentication.AuthService;
import kz.iitu.finalexam.authentication.UserSession;
import kz.iitu.finalexam.authentication.TrustedDevice;

import java.io.IOException;
import java.sql.SQLException;
import java.util.function.UnaryOperator;

public class VerifyEmailController {

    @FXML
    private Button logoButton;

    @FXML
    private TextField codeField;

    @FXML
    private Label errorLabel;

    @FXML
    private Button submitButton;

    @FXML
    private CheckBox rememberDevice;

    @FXML
    private Label emailLabel;

    @FXML
    private Label clock;

    @FXML
    private HBox digits;

    private AuthService auth;
    private AuthService.Challenge challenge;
    private UserSession userSession;

    private Timeline timer;
    private long opened;
    private boolean verified;

    public VerifyEmailController() {
        auth = new AuthService();
        timer = new Timeline();
    }

    // Initialize page
    @FXML
    private void initialize() {
        setupCodeField();
        renderDigits();
        setupTimer();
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
    }

    // Verify code
    @FXML
    private void onSubmit() {

        if (verified) {
            finishLogin();
            return;
        }

        String code = codeField.getText().trim();

        if (code.isEmpty()) {
            showError("Please enter your code!");
            return;
        }

        try {

            userSession = auth.verify(challenge, code);

            if (rememberDevice.isSelected()) {
                saveDevice();
            }

            verified = true;

            timer.stop();

            codeField.setDisable(true);
            rememberDevice.setDisable(true);

            finishLogin();

        } catch (SQLException e) {
            showDatabaseError(e);

        } catch (IOException e) {
            showError("Check your code and internet connection!");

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

        } catch (SQLException | IOException e) {
            System.err.println("Could not remember device!");
        }
    }

    // Open dashboard
    private void finishLogin() {

        String error = DashboardAccess.showDashboard(
                submitButton.getScene(), userSession
        );

        if (error != null) {
            showError(error);
            submitButton.setText("Retry");
        }
    }

    // Setup verification field
    private void setupCodeField() {

        TextFormatter<String> formatter = new TextFormatter<>(
                new UnaryOperator<TextFormatter.Change>() {

                    @Override
                    public TextFormatter.Change apply(
                            TextFormatter.Change change) {

                        return checkCode(change);
                    }
                }
        );

        codeField.setTextFormatter(formatter);

        InvalidationListener listener = new InvalidationListener() {

            @Override
            public void invalidated(Observable observable) {
                renderDigits();
            }
        };

        codeField.textProperty().addListener(listener);
        codeField.focusedProperty().addListener(listener);
        codeField.selectionProperty().addListener(listener);

        codeField.setOnMouseClicked(
                new EventHandler<MouseEvent>() {

                    @Override
                    public void handle(MouseEvent event) {
                        selectDigit(event.getX());
                    }
                }
        );
    }

    // Allow only numbers
    private TextFormatter.Change checkCode(
            TextFormatter.Change change) {

        if (!change.isContentChange()) {
            return change;
        }

        String text = change.getText();

        text = text.replaceAll("[\\s-]", "");

        if (!text.matches("[0-9]*")) {
            return null;
        }

        // Paste full OTP code
        if (text.length() >= 6) {
            change.setRange(0, change.getControlText().length());
        }

        change.setText(text);

        int position = change.getRangeStart() + text.length();

        change.selectRange(position, position);

        if (change.getControlNewText().length() > 10) {
            return null;
        }

        return change;
    }

    // Select digit
    private void selectDigit(double mouseX) {

        for (int i = 0; i < digits.getChildren().size(); i++) {

            Label box = (Label) digits.getChildren().get(i);

            double start = box.getBoundsInParent().getMinX();
            double end = box.getBoundsInParent().getMaxX();

            if (mouseX >= start && mouseX <= end) {

                if (i < codeField.getLength()) {
                    codeField.selectRange(i, i + 1);
                } else {
                    codeField.end();
                }

                return;
            }
        }

        codeField.end();
    }

    // Show OTP boxes
    private void renderDigits() {

        String code = codeField.getText();

        int count = Math.max(6, code.length());

        digits.getChildren().clear();

        for (int i = 0; i < count; i++) {

            Label box = new Label();

            if (i < code.length()) {
                box.setText(String.valueOf(code.charAt(i)));
            }

            box.setAlignment(Pos.CENTER);

            int width = Math.min(48, 390 / count - 6);

            box.setPrefSize(width, 50);
            box.setMinWidth(0);

            box.getStyleClass().add("otp-box");

            int start = codeField.getSelection().getStart();
            int end = codeField.getSelection().getEnd();

            if (i >= start && i < end) {
                box.getStyleClass().add("otp-selected");
            }

            int position = Math.min(
                    codeField.getCaretPosition(), count - 1
            );

            if (codeField.isFocused() && i == position) {
                box.getStyleClass().add("otp-active");
            }

            digits.getChildren().add(box);
        }
    }

    // Setup timer
    private void setupTimer() {

        KeyFrame frame = new KeyFrame(
                Duration.seconds(1),
                new EventHandler<ActionEvent>() {

                    @Override
                    public void handle(ActionEvent event) {
                        updateTimer();
                    }
                }
        );

        timer.getKeyFrames().add(frame);

        timer.setCycleCount(Timeline.INDEFINITE);

        codeField.sceneProperty().addListener(
                new ChangeListener<Scene>() {

                    @Override
                    public void changed(
                            ObservableValue<? extends Scene> observable,
                            Scene oldScene,
                            Scene newScene) {

                        if (newScene == null) {
                            timer.stop();
                        } else {
                            startTimer();
                        }
                    }
                }
        );
    }

    // Start timer
    private void startTimer() {

        opened = System.nanoTime();

        timer.playFromStart();

        Platform.runLater(new Runnable() {

            @Override
            public void run() {
                codeField.requestFocus();
            }
        });
    }

    // Update timer
    private void updateTimer() {

        long time = (System.nanoTime() - opened) / 1000000000L;

        long minutes = time / 60;
        long seconds = time % 60;

        String text = String.format(
                "Time elapsed  %02d:%02d", minutes, seconds
        );

        clock.setText(text);
    }

    // Back to login
    @FXML
    private void onBack() {

        try {

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/kz/iitu/finalexam/fxml/Login.fxml"
                    )
            );

            Parent root = loader.load();

            submitButton.getScene().setRoot(root);

        } catch (IOException e) {
            showError("Could not open login page!");
        }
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

    // Database errors
    private void showDatabaseError(SQLException e) {

        if ("P0002".equals(e.getSQLState())) {

            showError("Check profile email and ID!");

        } else if ("23505".equals(e.getSQLState())) {

            showError("Account already exists!");

        } else {

            showError("Database error. Please retry!");
        }
    }

    // Show error message
    private void showError(String message) {

        errorLabel.setText(message);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }
}