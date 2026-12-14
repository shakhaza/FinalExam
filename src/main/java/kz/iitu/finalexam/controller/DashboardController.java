package kz.iitu.finalexam.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Node;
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

import java.io.IOException;
import java.io.InputStream;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javafx.scene.input.MouseEvent;
import javafx.animation.TranslateTransition;
import javafx.animation.FadeTransition;
import javafx.util.Duration;

import javafx.animation.Timeline;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import kz.iitu.finalexam.Service.OrdersService;
import kz.iitu.finalexam.authentication.Session;
import kz.iitu.finalexam.authentication.UserSession;
import kz.iitu.finalexam.model.Order;
import kz.iitu.finalexam.model.OrderItem;
import kz.iitu.finalexam.model.Receipt;
import kz.iitu.finalexam.repository.OrderRepository;


public class DashboardController {

    @FXML
    private FlowPane productContainer;

    @FXML
    private VBox cartContainer;

    @FXML
    private Label totalLabel;

    @FXML
    private Label countLabel;

    @FXML
    private Label orderNumberLabel;

    @FXML
    private Button orderButton;

    @FXML
    private TextField searchField;

    @FXML
    private VBox sidebar;


    @FXML
    private StackPane logoContainer;

    @FXML
    private Label logoTop;

    @FXML
    private Label logoBottom;

    @FXML
    private Button logoMenuButton;

    @FXML
    private VBox cartPanel;

    @FXML
    private StackPane basketToggle;

    @FXML
    private HBox basketText;

    @FXML
    private Label basketLeft;

    @FXML
    private Label basketRight;

    @FXML
    private ImageView basketIcon;

    @FXML
    private Label userNameLabel;

    @FXML
    private MenuButton notifications;
    @FXML
    private MenuItem emptyNotifications;

    private UserSession userSession;

    private boolean basketOpen;
    private final Timeline basketAnimation = new Timeline();

    // Исходный центр главного экрана (меню товаров); запоминаем, чтобы кнопка Main могла его вернуть
    private Node homeView;

    // Список корзины и блок с итогами; убираем их из правой панели, пока там показан чек
    private ArrayList<Node> cartViewNodes;




    private class Product {
        String name;
        int stock;
        double price;
        String description;
        String imagePath;


        Product(String name, int stock, double price, String description, String imagePath) {
            this.name = name;
            this.stock = stock;
            this.price = price;
            this.description = description;
            this.imagePath = imagePath;
        }
    }


    private class CartItem {
        String name;
        String size;
        double price;
        int amount;

        CartItem(String name, String size, double price, int amount) {
            this.name = name;
            this.size = size;
            this.price = price;
            this.amount = amount;
        }
    }


    private List<Product> products = new ArrayList<>();

    private Map<String, CartItem> cart = new LinkedHashMap<>();

    // Исходный центр главного экрана (меню товаров); запоминаем, чтобы «Басты бет» мог его вернуть;
    private final OrdersService ordersService = new OrdersService(new OrderRepository());


    // Current user
    public void setUserSession(UserSession userSession) {
        this.userSession = userSession;
        Session.login(userSession);

        String name = userSession.getName();

        if (name == null || name.isBlank()) {
            name = userSession.getEmail();
        }

        userNameLabel.setText("👤 " + name + "  ⌄");
    }

    @FXML
    public void initialize() {
        setupSidebar();
        updateMenuIcons();
        setupLogoAnimation();
        setupBasketAnimation();
        cartPanel.setMinWidth(0);
        cartPanel.maxWidthProperty().bind(cartPanel.prefWidthProperty());
        cartPanel.visibleProperty().bind(cartPanel.prefWidthProperty().greaterThan(0));
        cartPanel.managedProperty().bind(cartPanel.visibleProperty());
        Rectangle basketClip = new Rectangle();
        basketClip.widthProperty().bind(cartPanel.widthProperty());
        basketClip.heightProperty().bind(cartPanel.heightProperty());
        cartPanel.setClip(basketClip);
        homeView = ((BorderPane) sidebar.getParent()).getCenter();
        addProducts();
        renderProducts("");


        searchField.textProperty().addListener(
                new ChangeListener<String>() {

                    @Override
                    public void changed(ObservableValue<? extends String> observable, String oldValue, String newValue) {
                        renderProducts(newValue);
                    }
                }
        );


        orderButton.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                placeOrder();
            }
        });

        renderCart();
    }


    private void addProducts() {
        products.add(new Product("Espresso", 20, 1000,
                "A short, concentrated shot with a layer of crema.", "/kz/iitu/finalexam/images/coffee/espresso.jpg"));
        products.add(new Product("Doppio", 20, 1100,
                "A double shot of espresso, served without milk.", "/kz/iitu/finalexam/images/coffee/doppio.jpg"));
        products.add(new Product("Americano", 20, 1200,
                "Espresso topped with hot water.", "/kz/iitu/finalexam/images/coffee/americano.jpg"));
        products.add(new Product("Cappuccino", 20, 1450,
                "Espresso with steamed milk and a thick cap of foam.", "/kz/iitu/finalexam/images/coffee/cappuccino.jpg"));
        products.add(new Product("Caffè Latte", 20, 1475,
                "Espresso softened with steamed milk and light foam.", "/kz/iitu/finalexam/images/coffee/latte.jpg"));
        products.add(new Product("Flat White", 20, 1550,
                "Double espresso with a thin layer of silky microfoam.", "/kz/iitu/finalexam/images/coffee/flat-white.jpg"));
        products.add(new Product("Vanilla Raf", 20, 1850,
                "Espresso, cream and vanilla sugar steamed together.", "/kz/iitu/finalexam/images/coffee/raf-coffee.jpg"));
        products.add(new Product("Mocha / Mochaccino", 20, 1650,
                "Espresso and steamed milk with chocolate.", "/kz/iitu/finalexam/images/coffee/mocha.jpg"));
        products.add(new Product("Macchiato / Cortado", 20, 1250,
                "Espresso with a small amount of foam or warm milk.", "/kz/iitu/finalexam/images/coffee/cortado.jpg"));
        products.add(new Product("Iced Americano", 20, 1250,
                "Espresso poured over cold water and ice.", "/kz/iitu/finalexam/images/coffee/iced-americano.jpg"));
        products.add(new Product("Iced Latte", 20, 1500,
                "Cold milk and espresso served over ice.", "/kz/iitu/finalexam/images/coffee/iced-latte.jpg"));
        products.add(new Product("Espresso Tonic", 20, 1950,
                "Espresso layered over chilled tonic water and ice.", "/kz/iitu/finalexam/images/coffee/espresso-tonic.jpg"));
        products.add(new Product("Bumble / Orange Coffee", 20, 2000,
                "Espresso over orange juice, caramel syrup and ice.", "/kz/iitu/finalexam/images/coffee/bumble-coffee.jpg"));
        products.add(new Product("Frappuccino / Glacé", 20, 2100,
                "A chilled coffee blended with ice or served with ice cream.", "/kz/iitu/finalexam/images/coffee/frappe.jpg"));
        products.add(new Product("Filter Coffee / Batch Brew", 20, 1150,
                "Black coffee brewed by slowly filtering hot water through ground beans.", "/kz/iitu/finalexam/images/coffee/batch-brew.jpg"));
        products.add(new Product("V60 / Chemex Pour-Over", 20, 1400,
                "Hand-poured filter coffee brewed in a V60 or Chemex.", "/kz/iitu/finalexam/images/coffee/pour-over.jpg"));
        products.add(new Product("Cold Brew", 20, 1750,
                "Coffee steeped in cold water for 12 to 24 hours.", "/kz/iitu/finalexam/images/coffee/cold-brew.jpg"));
    }



    private void setupLogoAnimation() {

        logoContainer.setOnMouseEntered(
                new EventHandler<MouseEvent>() {

                    @Override
                    public void handle(MouseEvent event) {

                        TranslateTransition topAnimation =
                                new TranslateTransition(
                                        Duration.millis(300), logoTop
                                );

                        topAnimation.setToY(-18);

                        TranslateTransition bottomAnimation =
                                new TranslateTransition(
                                        Duration.millis(300), logoBottom
                                );

                        bottomAnimation.setToY(18);

                        FadeTransition showMenu =
                                new FadeTransition(
                                        Duration.millis(300), logoMenuButton
                                );

                        logoMenuButton.setVisible(true);
                        showMenu.setToValue(1);

                        topAnimation.play();
                        bottomAnimation.play();
                        showMenu.play();
                    }
                }
        );


        logoContainer.setOnMouseExited(
                new EventHandler<MouseEvent>() {

                    @Override
                    public void handle(MouseEvent event) {

                        TranslateTransition topAnimation =
                                new TranslateTransition(
                                        Duration.millis(300), logoTop
                                );

                        topAnimation.setToY(0);

                        TranslateTransition bottomAnimation =
                                new TranslateTransition(
                                        Duration.millis(300), logoBottom
                                );

                        bottomAnimation.setToY(0);

                        FadeTransition hideMenu =
                                new FadeTransition(
                                        Duration.millis(300), logoMenuButton
                                );

                        hideMenu.setToValue(0);

                        topAnimation.play();
                        bottomAnimation.play();
                        hideMenu.play();

                        hideMenu.setOnFinished(
                                new EventHandler<ActionEvent>() {

                                    @Override
                                    public void handle(ActionEvent event) {
                                        logoMenuButton.setVisible(false);
                                    }
                                }
                        );
                    }
                }
        );
    }





    private void setupBasketAnimation() {

        basketToggle.setOnMouseEntered(
                new EventHandler<MouseEvent>() {

                    @Override
                    public void handle(MouseEvent event) {

                        TranslateTransition left =
                                new TranslateTransition(
                                        Duration.millis(300), basketLeft
                                );

                        left.setToX(-15);

                        TranslateTransition right =
                                new TranslateTransition(
                                        Duration.millis(300), basketRight
                                );

                        right.setToX(15);

                        FadeTransition show =
                                new FadeTransition(
                                        Duration.millis(300), basketIcon
                                );

                        basketIcon.setVisible(true);
                        show.setToValue(1);

                        left.play();
                        right.play();
                        show.play();
                    }
                }
        );


        basketToggle.setOnMouseExited(
                new EventHandler<MouseEvent>() {

                    @Override
                    public void handle(MouseEvent event) {

                        TranslateTransition left =
                                new TranslateTransition(
                                        Duration.millis(300), basketLeft
                                );

                        left.setToX(0);

                        TranslateTransition right =
                                new TranslateTransition(
                                        Duration.millis(300), basketRight
                                );

                        right.setToX(0);

                        FadeTransition hide =
                                new FadeTransition(
                                        Duration.millis(300), basketIcon
                                );

                        hide.setToValue(0);

                        left.play();
                        right.play();
                        hide.play();

                        hide.setOnFinished(
                                new EventHandler<ActionEvent>() {

                                    @Override
                                    public void handle(ActionEvent event) {
                                        basketIcon.setVisible(false);
                                    }
                                }
                        );
                    }
                }
        );


        basketToggle.setOnMouseClicked(
                new EventHandler<MouseEvent>() {

                    @Override
                    public void handle(MouseEvent event) {
                        toggleBasket();
                    }
                }
        );
    }






    private void setupSidebar() {
        Rectangle clip = new Rectangle();
        clip.widthProperty().bind(sidebar.widthProperty());
        clip.heightProperty().bind(sidebar.heightProperty());
        sidebar.setClip(clip);

        for (int i = 0; i < sidebar.getChildren().size(); i++) {

            if (sidebar.getChildren().get(i) instanceof Button) {

                Button button = (Button) sidebar.getChildren().get(i);
                button.setMinWidth(180);
            }
        }

        sidebar.setPrefWidth(0);
        sidebar.setMinWidth(0);
        sidebar.setMaxWidth(0);
    }


    @FXML
    private void toggleSidebar() {

        if (sidebar.getPrefWidth() == 0) {

            sidebar.setPrefWidth(210);
            sidebar.setMinWidth(210);
            sidebar.setMaxWidth(210);


        } else {

            sidebar.setPrefWidth(0);
            sidebar.setMinWidth(0);
            sidebar.setMaxWidth(0);
        }
    }


    private void toggleBasket() {
        double currentWidth = cartPanel.getPrefWidth();
        basketAnimation.stop();
        basketOpen = !basketOpen;
        double targetWidth = 0;
        if (basketOpen) {
            targetWidth = 360;
        }
        basketAnimation.getKeyFrames().setAll(
                new KeyFrame(Duration.ZERO, new KeyValue(cartPanel.prefWidthProperty(), currentWidth)),
                new KeyFrame(Duration.millis(350), new KeyValue(cartPanel.prefWidthProperty(), targetWidth))
        );
        basketAnimation.playFromStart();
    }

    @FXML
    private void showHome(ActionEvent event) {
        showInCenter(homeView, event);
    }

    @FXML
    private void showProfile(ActionEvent event) {
        openView("Profile.fxml", event);
    }

    @FXML
    private void showOrders(ActionEvent event) {
        openView("Orders.fxml", event);
    }

    @FXML
    private void showHistory(ActionEvent event) {
        openView("History.fxml", event);
    }

    private void openView(String fileName, ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/kz/iitu/finalexam/fxml/" + fileName));
            Node view = loader.load();
            Object controller = loader.getController();
            if (controller instanceof ProfileController profileController) {
                profileController.showProfile(userSession);
            } else if (controller instanceof OrderListController orderListController) {
                orderListController.showOrders(userSession);
            }
            showInCenter(view, event);
        } catch (IOException exception) {
            showError("Could not open this page.");
        }
    }

    private void showInCenter(Node view, ActionEvent event) {
        BorderPane mainPane = (BorderPane) sidebar.getParent();
        mainPane.setCenter(view);
        for (Node child : sidebar.getChildren()) {
            child.getStyleClass().remove("menu-button-active");
        }
        ((Button) event.getSource()).getStyleClass().add("menu-button-active");
        updateMenuIcons();
    }

    private void updateMenuIcons() {
        for (Node child : sidebar.getChildren()) {
            if (child instanceof Button) {
                Node icon = ((Button) child).getGraphic();
                if (icon != null) {
                    if (child.getStyleClass().contains("menu-button-active")) {
                        icon.setEffect(new javafx.scene.effect.ColorAdjust(0, 0, 1, 0));
                    } else {
                        icon.setEffect(null);
                    }
                }
            }
        }
    }

    private void placeOrder() {
        if (cart.isEmpty()) {
            return;
        }

        ArrayList<OrderItem> items = new ArrayList<>();
        for (CartItem item : cart.values()) {
            items.add(new OrderItem(item.name, item.size, item.amount, (int) Math.round(item.price)));
        }

        try {
            Order order = ordersService.placeOrder(userSession, items);
            notifications.getItems().remove(emptyNotifications);
            notifications.getItems().add(0, new MenuItem("Order " + order.getNumber() + " placed"));
            orderNumberLabel.setText(order.getNumber());
            cart.clear();
            renderCart();
            showReceipt(ordersService.createReceipt(order, userSession));
        } catch (IllegalStateException exception) {
            showError(exception.getMessage());
        } catch (SQLException | IOException exception) {
            showError("Could not place your order. You can retry from the basket.");
        }
    }

    private void showReceipt(Receipt receipt) {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/kz/iitu/finalexam/fxml/Receipt.fxml"));
        Node receiptView;
        try {
            receiptView = loader.load();
        } catch (IOException exception) {
            showError("Order " + receipt.getNumber() + " was saved, but the receipt could not be shown.");
            return;
        }

        ReceiptController controller = loader.getController();
        controller.showReceipt(receipt, this);
        cartViewNodes = new ArrayList<>(cartPanel.getChildren().subList(1, cartPanel.getChildren().size()));
        cartPanel.getChildren().subList(1, cartPanel.getChildren().size()).clear();
        cartPanel.getChildren().add(receiptView);
    }

    public void closeReceipt() {
        if (cartViewNodes == null) {
            return;
        }
        cartPanel.getChildren().subList(1, cartPanel.getChildren().size()).clear();
        cartPanel.getChildren().addAll(cartViewNodes);
        cartViewNodes = null;
        orderNumberLabel.setText(" ");
        renderCart();
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR, message);
        alert.initOwner(orderButton.getScene().getWindow());
        alert.showAndWait();
    }

    private void renderProducts(String filter) {
        productContainer.getChildren().clear();
        String search = "";
        if (filter != null)
            search = filter.trim().toLowerCase();


        for (int i = 0; i < products.size(); i++) {
            Product product = products.get(i);
            if (!product.name.toLowerCase().contains(search))
                continue;


            Image image = loadImage(product.imagePath);
            VBox card = createProductCard(product.name, product.stock, product.price, image, product.description);
            productContainer.getChildren().add(card);
        }
    }


    private Image loadImage(String path) {
        try {
            InputStream input = getClass().getResourceAsStream(path);
            if (input == null)
                return null;

            Image image = new Image(input);
            input.close();
            return image;

        } catch (Exception e) {
            return null;
        }
    }


    private VBox createProductCard(String name, int stock, double price, Image image, String description) {
        VBox card = new VBox(14);
        card.getStyleClass().add("product-card");
        card.setPrefWidth(250);

        ImageView imageView = new ImageView();

        if (image != null)
            imageView.setImage(image);


        imageView.setFitWidth(64);
        imageView.setFitHeight(64);

        Rectangle imageClip = new Rectangle(64, 64);

        imageClip.setArcWidth(16);
        imageClip.setArcHeight(16);

        imageView.setClip(imageClip);


        Label nameLabel = new Label(name);
        nameLabel.setWrapText(true);

        nameLabel.getStyleClass().add("product-name");


        Label stockLabel = new Label(stock + " remain");
        stockLabel.getStyleClass().add("product-stock");


        Label priceLabel = new Label(String.format("%.0f ₸", price));

        priceLabel.getStyleClass().add("product-price");


        VBox productInfo = new VBox(3);

        productInfo.getChildren().addAll(nameLabel, stockLabel, priceLabel);

        HBox top = new HBox(12);
        top.getChildren().addAll(imageView, productInfo);




//        minus.getStyleClass().add("qty-minus");
//        plus.getStyleClass().add("qty-plus");





        ToggleGroup sizeGroup = new ToggleGroup();
        HBox sizeBox = new HBox(6);
        String[] sizes = {"S", "M", "L"};

        for (int i = 0; i < sizes.length; i++) {

            ToggleButton button = new ToggleButton(sizes[i]);
            button.getStyleClass().add("size-button");
            button.setToggleGroup(sizeGroup);

            if (sizes[i].equals("M"))
                button.setSelected(true);


            sizeBox.getChildren().add(button);
        }


        sizeGroup.selectedToggleProperty().addListener(
                new ChangeListener<Toggle>() {

                    @Override
                    public void changed(
                            ObservableValue<? extends Toggle> observable,
                            Toggle oldValue,
                            Toggle newValue) {

                        if (newValue == null && oldValue != null) {

                            oldValue.setSelected(true);
                        }
                    }
                }
        );


        Label sizeCaption = new Label("size");
        sizeCaption.getStyleClass().add("field-caption");


        VBox sizeSection = new VBox(6);
        sizeSection.getChildren().addAll(sizeCaption, sizeBox);


        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox options = new HBox();
        options.getChildren().addAll(spacer, sizeSection
        );


        Button minus = new Button("-");
        minus.getStyleClass().add("qty-minus");

        Button addButton;

        if (stock > 0)
            addButton = new Button("Add to Cart");
        else
            addButton = new Button("Has been sold");

        addButton.getStyleClass().add("add-button");
        addButton.setMaxWidth(Double.MAX_VALUE);
        addButton.setDisable(stock <= 0);

        minus.setOnAction(
                new EventHandler<ActionEvent>() {

                    @Override
                    public void handle(ActionEvent event) {

                        ToggleButton selectedButton =
                                (ToggleButton) sizeGroup.getSelectedToggle();

                        String size = selectedButton.getText();

                        removeFromCart(name, size);
                    }
                }
        );

        addButton.setOnAction(
                new EventHandler<ActionEvent>() {

                    @Override
                    public void handle(ActionEvent event) {

                        ToggleButton selectedButton =
                                (ToggleButton) sizeGroup.getSelectedToggle();

                        String size = selectedButton.getText();

                        addToCart(name, price, 1, size);
                    }
                }
        );

        HBox buttons = new HBox(8);

        buttons.setAlignment(Pos.CENTER);

        buttons.getChildren().addAll(minus, addButton);

        HBox.setHgrow(addButton, Priority.ALWAYS);

        addButton.getStyleClass().add("add-button");
        addButton.setMaxWidth(Double.MAX_VALUE);
        addButton.setDisable(stock <= 0);


        addButton.setOnAction(new EventHandler<ActionEvent>() {
                                  @Override
                                  public void handle(ActionEvent event) {
                                      ToggleButton selectedButton = (ToggleButton) sizeGroup.getSelectedToggle();
                                      String size = selectedButton.getText();
                                      addToCart(name, price, 1, size);
                                  }
                              }
        );


        Label details = new Label(description);
        details.setWrapText(true);
        details.getStyleClass().add("secondary-text");
        card.getChildren().addAll(top, details, options, buttons);
        return card;
    }


    private void addToCart(
            String name,
            double price,
            int amount,
            String size) {

        String key = name + "|" + size;

        CartItem item = cart.get(key);

        if (item == null) {
            CartItem newItem = new CartItem(name, size, price, amount);
            cart.put(key, newItem);
        } else
            item.amount = item.amount + amount;

        renderCart();
    }


    private void removeFromCart(String name, String size) {

        String key = name + "|" + size;

        CartItem item = cart.get(key);

        if (item != null) {

            if (item.amount > 1) {
                item.amount--;
            } else {
                cart.remove(key);
            }

            renderCart();
        }
    }


    private void renderCart() {
        cartContainer.getChildren().clear();
        if (cart.isEmpty()) {
            Label emptyLabel = new Label("The basket is empty");
            emptyLabel.getStyleClass().add("secondary-text");
            cartContainer.getChildren().add(emptyLabel);
        }


        double total = 0;
        int count = 0;


        for (Map.Entry<String, CartItem> entry : cart.entrySet()) {

            CartItem item = entry.getValue();
            total = total + item.price * item.amount;
            count = count + item.amount;


            Label nameLabel = new Label(item.name);
            nameLabel.getStyleClass().add("product-name");

            Label infoLabel = new Label("Amount: " + item.amount + "  Size: " + item.size);
            infoLabel.getStyleClass().add("product-stock");


            Label priceLabel = new Label(String.format("%.0f ₸", item.price * item.amount));
            priceLabel.getStyleClass().add("product-price");


            Button removeButton = new Button("✕");
            removeButton.getStyleClass().add("qty-minus");


            removeButton.setOnAction(new EventHandler<ActionEvent>() {
                                         @Override
                                         public void handle(ActionEvent event) {
                                             cart.remove(entry.getKey());
                                             renderCart();
                                         }
                                     }
            );


            VBox itemInfo = new VBox(3);
            itemInfo.getChildren().addAll(nameLabel, infoLabel, priceLabel);


            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);


            HBox row = new HBox(10);
            row.setAlignment(Pos.CENTER_LEFT);
            row.getChildren().addAll(itemInfo, spacer, removeButton);
            row.getStyleClass().add("cart-item");

            cartContainer.getChildren().add(row);
        }


        countLabel.setText(String.valueOf(count));
        totalLabel.setText(String.format("%.0f ₸", total));

        orderButton.setDisable(cart.isEmpty());
    }
}