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

import java.io.InputStream;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javafx.scene.input.MouseEvent;
import javafx.animation.TranslateTransition;
import javafx.animation.FadeTransition;
import javafx.util.Duration;

import javafx.scene.input.MouseEvent;

import javafx.animation.Timeline;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import kz.iitu.finalexam.authentication.UserSession;
import kz.iitu.finalexam.authentication.Session;
import kz.iitu.finalexam.Service.OrdersService;
import kz.iitu.finalexam.model.Order;
import kz.iitu.finalexam.model.OrderItem;
import kz.iitu.finalexam.model.Receipt;
import kz.iitu.finalexam.repository.OrderRepository;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import java.io.IOException;
import java.sql.SQLException;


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

    private UserSession userSession;

    private boolean basketOpen = true;

    // Исходный центр главного экрана (меню товаров); запоминаем, чтобы кнопка Main могла его вернуть
    private Node homeView;

    // Список корзины и блок с итогами; убираем их из правой панели, пока там показан чек
    private ArrayList<Node> cartViewNodes;

    private OrdersService ordersService = new OrdersService(new OrderRepository());



    private class Product {
        String name;
        int stock;
        double price;
        String imagePath;


        Product(String name, int stock, double price, String imagePath) {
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

        CartItem(String name, String size, double price, int amount) {
            this.name = name;
            this.size = size;
            this.price = price;
            this.amount = amount;
        }
    }


    private List<Product> products = new ArrayList<>();

    private Map<String, CartItem> cart = new LinkedHashMap<>();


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
        homeView = ((BorderPane) sidebar.getParent()).getCenter();
        setupLogoAnimation();
        setupBasketAnimation();
        cartPanel.setMinWidth(0);
        cartPanel.setMaxWidth(360);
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


        orderButton.setOnAction(
                new EventHandler<ActionEvent>() {

                    @Override
                    public void handle(ActionEvent event) {
                        placeOrder();
                    }
                }
        );

        renderCart();
    }


    private void addProducts() {
        products.add(new Product("Caramel Cappuccino", 24, 2450, "/images/cappuccino.png"));
        products.add(new Product("Americano Coffee", 0, 3100, "/images/americano.png"));
        products.add(new Product("Caramel Milk Coffee", 10, 4800, "/images/caramel.png"));
        products.add(new Product("Milk Coffee", 16, 3280, "/images/milk.png"));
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


    // Кнопка Main: возвращаем в центр исходный экран с меню товаров
    @FXML
    private void showHome(ActionEvent event) {
        showInCenter(homeView, event);
    }


    // Кнопка Profile: загружаем Profile.fxml и ставим его в центр
    @FXML
    private void showProfile(ActionEvent event) {
        Node view = loadView("Profile.fxml");
        if (view != null)
            showInCenter(view, event);
    }


    // Кнопка Ordery: заказы, которые ещё готовятся
    @FXML
    private void showOrders(ActionEvent event) {
        Node view = loadView("Orders.fxml");
        if (view != null)
            showInCenter(view, event);
    }


    // Кнопка History: готовые заказы
    @FXML
    private void showHistory(ActionEvent event) {
        Node view = loadView("History.fxml");
        if (view != null)
            showInCenter(view, event);
    }


    // Загружает экран из папки fxml; если файл не загрузился, пишем ошибку в консоль и возвращаем null
    private Node loadView(String fileName) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/kz/iitu/finalexam/fxml/" + fileName));
            return loader.load();
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }


    // Ставит экран в центр BorderPane и переносит подсветку на нажатую кнопку сайдбара
    private void showInCenter(Node view, ActionEvent event) {
        BorderPane mainPane = (BorderPane) sidebar.getParent();
        mainPane.setCenter(view);

        for (int i = 0; i < sidebar.getChildren().size(); i++)
            sidebar.getChildren().get(i).getStyleClass().remove("menu-button-active");

        Button pressedButton = (Button) event.getSource();
        pressedButton.getStyleClass().add("menu-button-active");
    }


    // Кнопка ORDERING: сохраняем заказ вошедшего пользователя, очищаем корзину и показываем чек
    private void placeOrder() {
        try {
            UserSession user = Session.getCurrentUser();
            Order order = ordersService.placeOrder(user, cartToOrderItems());

            cart.clear();
            renderCart();
            showReceipt(ordersService.createReceipt(order, user));

        } catch (IllegalStateException e) {
            showError(e.getMessage());

        } catch (SQLException e) {
            e.printStackTrace();
            showError("Database error! The order was not saved.");

        } catch (IOException e) {
            e.printStackTrace();
            showError("Configuration file error!");
        }
    }


    // Переводит корзину в позиции заказа; цены в корзине double, в заказе — целые тенге
    private ArrayList<OrderItem> cartToOrderItems() {
        ArrayList<OrderItem> items = new ArrayList<>();

        for (Map.Entry<String, CartItem> entry : cart.entrySet()) {
            CartItem cartItem = entry.getValue();
            int unitPrice = (int) Math.round(cartItem.price);
            items.add(new OrderItem(cartItem.name, cartItem.size, cartItem.amount, unitPrice));
        }
        return items;
    }


    // Показывает чек в правой панели: убираем список корзины и итоги, на их место ставим Receipt.fxml
    private void showReceipt(Receipt receipt) {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/kz/iitu/finalexam/fxml/Receipt.fxml"));
        Node receiptView;
        try {
            receiptView = loader.load();
        } catch (IOException e) {
            e.printStackTrace();
            showError("The order " + receipt.getNumber() + " is saved, but the receipt could not be shown.");
            return;
        }

        ReceiptController receiptController = loader.getController();
        receiptController.showReceipt(receipt, this);

        // первый элемент панели — заголовок "Your order", его оставляем
        cartViewNodes = new ArrayList<>(cartPanel.getChildren().subList(1, cartPanel.getChildren().size()));
        cartPanel.getChildren().removeAll(cartViewNodes);
        cartPanel.getChildren().add(receiptView);
        orderNumberLabel.setText(receipt.getNumber());
    }


    // Кнопка New order в чеке: убираем чек и возвращаем корзину на место
    public void closeReceipt() {
        cartPanel.getChildren().remove(1, cartPanel.getChildren().size());
        cartPanel.getChildren().addAll(cartViewNodes);
        orderNumberLabel.setText(" ");
        renderCart();
    }


    // Окно только для ошибок: не вошёл, пустая корзина, ошибка базы
    private void showError(String text) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Coffee House");
        alert.setHeaderText(null);
        alert.setContentText(text);
        alert.showAndWait();
    }


    private void toggleBasket() {

        Timeline animation;

        if (basketOpen) {

            animation = new Timeline(

                    new KeyFrame(
                            Duration.ZERO,
                            new KeyValue(cartPanel.prefWidthProperty(), 360),
                            new KeyValue(cartPanel.maxWidthProperty(), 360)
                    ),

                    new KeyFrame(
                            Duration.millis(350),
                            new KeyValue(cartPanel.prefWidthProperty(), 0),
                            new KeyValue(cartPanel.maxWidthProperty(), 0)
                    )
            );

            basketOpen = false;

        } else {

            animation = new Timeline(

                    new KeyFrame(
                            Duration.ZERO,
                            new KeyValue(cartPanel.prefWidthProperty(), 0),
                            new KeyValue(cartPanel.maxWidthProperty(), 0)
                    ),

                    new KeyFrame(
                            Duration.millis(350),
                            new KeyValue(cartPanel.prefWidthProperty(), 360),
                            new KeyValue(cartPanel.maxWidthProperty(), 360)
                    )
            );

            basketOpen = true;
        }

        animation.play();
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
            VBox card = createProductCard(product.name, product.stock, product.price, image);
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


    private VBox createProductCard(String name, int stock, double price, Image image) {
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


        card.getChildren().addAll(top, options, buttons);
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