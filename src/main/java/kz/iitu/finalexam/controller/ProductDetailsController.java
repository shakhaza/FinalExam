package kz.iitu.finalexam.controller;

import javafx.animation.TranslateTransition;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import java.util.ArrayList;

public class ProductDetailsController {
    @FXML
    private ImageView photo;

    @FXML
    private VBox options;

    @FXML
    private Label title;

    @FXML
    private Label description;

    @FXML
    private Label availability;

    @FXML
    private Label unitPrice;

    @FXML
    private Label quantity;

    @FXML
    private Label total;

    @FXML
    private Button minus;

    @FXML
    private Button plus;

    @FXML
    private Button add;

    @FXML
    private ComboBox<String> serving;

    @FXML
    private ComboBox<String> temperature;

    @FXML
    private HBox servingRow;

    @FXML
    private FlowPane dessertOptions;

    @FXML
    private VBox extrasBox;

    private DashboardController dashboard;
    private DashboardController.Product product;
    private int count = 1;
    private final String[] names = {"Lemon", "Honey", "Mint", "Milk / Cream", "Millet (Tary)", "Extra hot water"};
    private final int[] prices = {200, 350, 250, 325, 400, 0};
    private final ArrayList<CheckBox> extras = new ArrayList<>();

    void display(DashboardController owner, DashboardController.Product selected, Image image) {
        dashboard = owner;
        product = selected;
        photo.setImage(image);
        title.setText(product.name);
        description.setText(product.description);
        availability.setText(product.category + "   •   " + product.stock + " available");
        boolean tea = product.category.equals("Tea");
        extrasBox.setVisible(tea);
        extrasBox.setManaged(tea);
        boolean matcha = product.name.equals("Matcha Latte");
        temperature.setVisible(matcha);
        temperature.setManaged(matcha);
        if (matcha) {
            temperature.getItems().addAll("Hot", "Iced");
            temperature.setValue("Hot");
        }
        boolean dessert = (product.category.equals("Coffee") || product.category.equals("Dessert") || product.category.equals("Snack") || product.category.equals("Ice cream"));
        servingRow.setVisible(!dessert);
        servingRow.setManaged(!dessert);
        dessertOptions.setVisible(dessert);
        dessertOptions.setManaged(dessert);
        if (dessert) {
            setupSizeButtons();
        } else if (tea) {
            serving.getItems().add("Glass");
            if (product.teapotPrice > 0) {
                serving.getItems().add("Teapot");
            }
            serving.setValue("Glass");
            setupExtras();
        } else {
            serving.getItems().addAll("S", "M", "L");
            serving.setValue("M");
        }
        refresh();
        slide(photo, -24);
        slide(options, 24);
    }

    private int pieces = 1;
    private String selectedSize = "S";

    private void setupSizeButtons() {
        ToggleGroup group = new ToggleGroup();
        if (product.cake) {
            for (int i = 1; i <= 8; i++) {
                addSizeButton(group, i + "/8", i);
            }
        } else {
            addSizeButton(group, "S", 1);
            addSizeButton(group, "M", 1);
            addSizeButton(group, "L", 1);
        }
    }

    private void addSizeButton(ToggleGroup group, String text, int part) {
        ToggleButton button = new ToggleButton(text);
        button.setToggleGroup(group);
        button.setPrefSize(68, 36);
        button.setStyle("-fx-background-color: #EFDCBB; -fx-text-fill: #233528; -fx-background-radius: 14;");
        button.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                button.setSelected(true);
                pieces = part;
                selectedSize = text;
                for (Toggle option : group.getToggles()) {
                    ToggleButton item = (ToggleButton) option;
                    if (item.isSelected()) {
                        item.setStyle("-fx-background-color: #315F39; -fx-text-fill: white; -fx-background-radius: 14;");
                    } else {
                        item.setStyle("-fx-background-color: #EFDCBB; -fx-text-fill: #233528; -fx-background-radius: 14;");
                    }
                }
                refresh();
            }
        });
        dessertOptions.getChildren().add(button);
        if ((product.category.equals("Coffee") && text.equals("M")) || (!product.category.equals("Coffee") && group.getToggles().size() == 1)) {
            button.fire();
        }
    }

    private void slide(Node node, int start) {
        TranslateTransition animation = new TranslateTransition(Duration.millis(320), node);
        animation.setFromX(start);
        animation.setToX(0);
        animation.play();
    }

    private void setupExtras() {
        for (int i = 0; i < names.length; i++) {
            if (prices[i] == 0 && product.teapotPrice == 0) {
                continue;
            }
            String cost = prices[i] == 0 ? "Free with teapot" : "+" + prices[i] + " ₸";
            CheckBox box = new CheckBox(names[i] + "   " + cost);
            box.setOnAction(new EventHandler<ActionEvent>() {
                @Override
                public void handle(ActionEvent event) {
                    refresh();
                }
            });
            extras.add(box);
            extrasBox.getChildren().add(box);
        }
    }

    private double price() {
        double value = product.price;
        if (product.cake) {
            return value * pieces;
        }
        if (product.category.equals("Dessert") || product.category.equals("Snack") || product.category.equals("Ice cream")) {
            if (selectedSize.equals("M")) {
                return value + 200;
            }
            if (selectedSize.equals("L")) {
                return value + 400;
            }
            return value;
        }
        if ("Teapot".equals(serving.getValue())) {
            value = product.teapotPrice;
        }
        for (int i = 0; i < extras.size(); i++) {
            if (extras.get(i).isSelected()) {
                value += prices[i];
            }
        }
        return value;
    }

    @FXML
    private void refresh() {
        if (product == null) {
            return;
        }
        for (int i = 0; i < extras.size(); i++) {
            if (prices[i] == 0) {
                boolean glass = !"Teapot".equals(serving.getValue());
                extras.get(i).setDisable(glass);
                if (glass) {
                    extras.get(i).setSelected(false);
                }
            }
        }
        minus.setDisable(count <= 1);
        plus.setDisable(count >= product.stock);
        add.setDisable(product.stock <= 0);
        quantity.setText(String.valueOf(count));
        unitPrice.setText(String.format("%.0f ₸", price()));
        total.setText(String.format("Total   %.0f ₸", price() * count));
    }

    @FXML
    private void increase() {
        if (count < product.stock) {
            count++;
        }
        refresh();
    }

    @FXML
    private void decrease() {
        if (count > 1) {
            count--;
        }
        refresh();
    }

    @FXML
    private void back() {
        dashboard.returnToMenu();
    }

    @FXML
    private void addToCart() {
        String name = product.name;
        if (temperature.getValue() != null) {
            name += " (" + temperature.getValue() + ")";
        }
        for (int i = 0; i < extras.size(); i++) {
            if (extras.get(i).isSelected()) {
                name += " + " + names[i];
            }
        }
        String size = (product.category.equals("Coffee") || product.category.equals("Dessert") || product.category.equals("Snack") || product.category.equals("Ice cream")) ? selectedSize : serving.getValue();
        dashboard.addSelection(name, size, price(), count);
    }
}