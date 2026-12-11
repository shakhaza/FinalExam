package kz.iitu.finalexam;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import static kz.iitu.finalexam.DataBase.DataBaseConnection.getConnection;

public class Main extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(Main.class.getResource("/kz/iitu/finalexam/fxml/DashBoard.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 1200, 750);
        stage.setTitle("Coffee House");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) throws SQLException {
        try (Connection con = getConnection()) {
            System.out.println("Connected to the Database Successfully!");
        } catch (Exception e) {
            System.out.println("Database connection failed" + e.getMessage());
        }
        launch(args);


    }
}