package kz.iitu.finalexam.controller;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import kz.iitu.finalexam.authentication.UserSession;

import java.io.IOException;

public class DashboardAccess {

    // Open dashboard
    public static String showDashboard(Scene scene, UserSession session) {

        try {

            FXMLLoader loader = new FXMLLoader(DashboardAccess.class.getResource("/kz/iitu/finalexam/fxml/DashBoard.fxml"));

            Parent root = loader.load();
            DashboardController controller = loader.getController();

            controller.setUserSession(session);

            scene.setRoot(root);

            return null;

        } catch (IOException e) {
            e.printStackTrace();
            return "Could not load dashboard!";
        }
    }
}