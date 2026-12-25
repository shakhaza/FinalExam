package kz.iitu.finalexam.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.paint.ImagePattern;
import javafx.scene.shape.Circle;
import javafx.stage.FileChooser;
import java.io.File;
import kz.iitu.finalexam.Service.AvatarService;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

import kz.iitu.finalexam.Service.OrdersService;
import kz.iitu.finalexam.authentication.UserSession;
import kz.iitu.finalexam.model.Order;
import kz.iitu.finalexam.repository.OrderRepository;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;


public class ProfileController {

    @FXML
    private VBox profileBox;

    @FXML
    private VBox guestBox;

    @FXML
    private Label avatarLabel;

    @FXML
    private Label nameLabel;

    @FXML
    private Label emailLabel;

    @FXML
    private Label activeCountLabel;

    @FXML
    private Label finishedCountLabel;

    private OrdersService ordersService = new OrdersService(new OrderRepository());

    @FXML private Circle avatarCircle;
    @FXML private Button changePhoto;
    @FXML private Button removePhoto;
    @FXML private Label photoHint;

    private AvatarService avatars = new AvatarService();
    private DashboardController dashboard;
    private String userId;

    public void showProfile(UserSession user, DashboardController dashboard) {
        this.dashboard = dashboard;
        if (user == null) {
            showGuest();
            return;
        }

        String name = user.getName();
        if (name == null || name.isBlank()) {
            name = user.getEmail();
        }

        nameLabel.setText(name);
        emailLabel.setText(user.getEmail());
        avatarLabel.setText(getInitial(name));
        userId = user.getUserId();
        changePhoto.setDisable(userId == null);
        displayPhoto(avatars.load(userId));
        showOrderCounts(userId);
    }

    private void displayPhoto(Image photo) {
        if (photo == null)
            avatarCircle.setFill(Color.web("#e9804f"));
        else
            avatarCircle.setFill(new ImagePattern(photo));

        avatarLabel.setVisible(photo == null);
        removePhoto.setVisible(photo != null);
        removePhoto.setManaged(photo != null);
        changePhoto.setText(photo == null ? "Add photo" : "Change photo");
        photoHint.setText("JPG or PNG · Up to 5 MB · This device only");
        dashboard.updateAvatar(photo);
    }

    @FXML
    private void choosePhoto() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Choose profile photo");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter(
                "JPG and PNG", "*.jpg", "*.jpeg", "*.png", "*.JPG", "*.JPEG", "*.PNG"));
        File selected = chooser.showOpenDialog(changePhoto.getScene().getWindow());
        if (selected == null)
            return;
        try {
            displayPhoto(avatars.save(userId, selected.toPath()));
        } catch (IOException | IllegalArgumentException ex) {
            photoHint.setText("Could not save photo. Try a JPG or PNG up to 5 MB.");
        }
    }

    @FXML
    private void removePhoto() {
        try {
            avatars.remove(userId);
            displayPhoto(null);
        } catch (IOException | IllegalArgumentException ex) {
            photoHint.setText("Could not remove photo.");
        }
    }


    private void showGuest() {
        profileBox.setVisible(false);
        profileBox.setManaged(false);
        guestBox.setVisible(true);
        guestBox.setManaged(true);
    }


    private void showOrderCounts(String userId) {
        try {
            ArrayList<Order> orders = ordersService.getHistory(userId);
            int active = 0;
            for (int i = 0; i < orders.size(); i++) {
                if (orders.get(i).isActive()) {
                    active++;
                }
            }
            int finished = orders.size() - active;
            activeCountLabel.setText(String.valueOf(active));
            finishedCountLabel.setText(String.valueOf(finished));
        } catch (SQLException | IOException | IllegalArgumentException e) {
            activeCountLabel.setText("-");
            finishedCountLabel.setText("-");
        }
    }

    // Первая буква имени (или email) заглавной; если текста нет — знак вопроса
    private String getInitial(String text) {
        if (text == null || text.isBlank()) {
            return "?";
        }
        return text.trim().substring(0, 1).toUpperCase();
    }
}
