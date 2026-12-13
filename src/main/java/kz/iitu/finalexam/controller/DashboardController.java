package kz.iitu.finalexam.controller;

import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.shape.Rectangle;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.scene.control.Toggle;

import kz.iitu.finalexam.authentication.UserSession;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class DashboardController {

    @FXML
    private TilePane productContainer;

    @FXML
    private VBox cartContainer;

    @FXML
    private Label totalLabel;

    @FXML
    private Label countLabel;

    @FXML
    private Label userNameLabel;

    @FXML
    private Button orderButton;

    @FXML
    private TextField searchField;

    @FXML
    private VBox sidebar;

    @FXML
    private Button menuToggle;

    private UserSession userSession;


    private class Product {
        String name;
        int stock;
        double price;
        String imagePath;

        public Product(String name, int stock, double price, String imagePath) {
            this.name = name;
            this.stock = stock;
            this.price = price;
            this.imagePath = imagePath;
        }
    }


    private class CartItem {
        String name;
        String size;
        double price;
        int amount;

        public CartItem(String name, String size, double price, int amount) {
            this.name = name;
            this.size = size;
            this.price = price;
            this.amount = amount;
        }
    }


    private List<Product> products = new ArrayList<>();
    private Map<String, CartItem> cart = new LinkedHashMap<>();


    //Current User
    public void setUserSession(UserSession userSession) {
        this.userSession = userSession;

        userNameLabel.setText("👤 " + userSession.getName() + "  ⌄");
    }



    @FXML
    public void initialize() {


    }

}
