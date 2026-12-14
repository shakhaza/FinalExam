package kz.iitu.finalexam.controller;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import kz.iitu.finalexam.authentication.UserSession;
import kz.iitu.finalexam.repository.UserRepository;

import java.io.IOException;
import java.sql.SQLException;

public class DashboardAccess {

    // Both sign-in paths must save the profile before opening the dashboard.
    public static String open(Scene scene, UserSession session) {
        UserRepository repository = new UserRepository();
        try {
            // Save Profile
            repository.saveProfile(session);

            // Load Dashborad
            FXMLLoader loader = new FXMLLoader(DashboardAccess.class.getResource("/kz/iitu/finalexam/fxml/DashBoard.fxml"));
            Parent root = loader.load();

            // Send user information to dashboard
            DashboardController controller = loader.getController();
            controller.setUserSession(session);

            scene.setRoot(root);

            return null;
        } catch (SQLException e) {
            return "Database Error!";

        } catch (IOException e) {
            return "Could not load dashboard or database settings!";
        }
    }
}
