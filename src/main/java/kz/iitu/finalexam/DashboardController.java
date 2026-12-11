package kz.iitu.finalexam;

import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.TilePane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class DashboardController {

    // ===== FXML өрістері =====
    @FXML private TilePane productContainer;
    @FXML private VBox cartContainer;
    @FXML private Label totalLabel;
    @FXML private Label countLabel;
    @FXML private Label orderNumberLabel;
    @FXML private Button orderButton;
    @FXML private TextField searchField;

    @FXML private VBox sidebar;
    @FXML private Button menuToggle;

    // ===== сайдбар =====
    private static final double SIDEBAR_WIDTH = 210;
    private boolean sidebarOpen = false;
    private Timeline sidebarAnim;

    // ===== деректер =====
    private record Product(String name, int stock, double price, String imagePath) {}

    private static class CartItem {
        final String name, size;
        final double price;
        int amount;

        CartItem(String name, String size, double price, int amount) {
            this.name = name;
            this.size = size;
            this.price = price;
            this.amount = amount;
        }
    }

    private final List<Product> products = new ArrayList<>();
    private final Map<String, CartItem> cart = new LinkedHashMap<>();

    // ===== initialize =====
    @FXML
    public void initialize() {
        setupSidebar();

        // демо өнімдер (өз деректеріңе ауыстыра аласың)
        products.add(new Product("Caramel Cappuccino", 24, 2450, "/images/cappuccino.png"));
        products.add(new Product("Americano Coffee", 0, 3100, "/images/americano.png"));
        products.add(new Product("Caramel Milk Coffee", 10, 4800, "/images/caramel.png"));
        products.add(new Product("Milk Coffee", 16, 3280, "/images/milk.png"));

        renderProducts("");
        searchField.textProperty().addListener((obs, o, n) -> renderProducts(n));

        orderButton.setOnAction(e -> {
            cart.clear();
            renderCart();
        });

        renderCart();
    }

    // ===== сайдбар баптау =====
    private void setupSidebar() {
        // ені анимацияланғанда min/max та бірге өзгерсін
        sidebar.minWidthProperty().bind(sidebar.prefWidthProperty());
        sidebar.maxWidthProperty().bind(sidebar.prefWidthProperty());

        // панель жиналғанда ішіндегі мәтін қысылмай, тек қиылсын
        Rectangle clip = new Rectangle();
        clip.widthProperty().bind(sidebar.widthProperty());
        clip.heightProperty().bind(sidebar.heightProperty());
        sidebar.setClip(clip);

        sidebar.getChildren().forEach(n -> {
            if (n instanceof Button b) b.setMinWidth(SIDEBAR_WIDTH - 30);
        });

        sidebar.setPrefWidth(0); // бастапқыда жабық
    }

    @FXML
    private void toggleSidebar() {
        sidebarOpen = !sidebarOpen;

        if (sidebarAnim != null) sidebarAnim.stop();

        sidebarAnim = new Timeline(new KeyFrame(
                Duration.millis(300),
                new KeyValue(sidebar.prefWidthProperty(),
                        sidebarOpen ? SIDEBAR_WIDTH : 0,
                        Interpolator.EASE_BOTH)));
        sidebarAnim.play();

        menuToggle.setText(sidebarOpen ? "✕  Menu" : "☰  Menu");
    }

    // ===== өнімдер =====
    private void renderProducts(String filter) {
        productContainer.getChildren().clear();
        String f = filter == null ? "" : filter.trim().toLowerCase();

        for (Product p : products) {
            if (!f.isEmpty() && !p.name().toLowerCase().contains(f)) continue;
            productContainer.getChildren().add(
                    createProductCard(p.name(), p.stock(), p.price(), loadImage(p.imagePath())));
        }
    }

    private Image loadImage(String path) {
        try (InputStream is = getClass().getResourceAsStream(path)) {
            return is == null ? null : new Image(is);
        } catch (Exception e) {
            return null;
        }
    }

    private VBox createProductCard(String name, int stock, double price, Image image) {
        VBox card = new VBox(14);
        card.getStyleClass().add("product-card");
        card.setPrefWidth(250);

        // жоғарғы жол: сурет + атау/қалдық/баға
        ImageView iv = new ImageView(image);
        iv.setFitWidth(64);
        iv.setFitHeight(64);
        Rectangle imgClip = new Rectangle(64, 64);
        imgClip.setArcWidth(16);
        imgClip.setArcHeight(16);
        iv.setClip(imgClip);

        Label nameL = new Label(name);
        nameL.getStyleClass().add("product-name");
        Label stockL = new Label(stock + " қалды");
        stockL.getStyleClass().add("product-stock");
        Label priceL = new Label(String.format("%.0f ₸", price));
        priceL.getStyleClass().add("product-price");
        HBox top = new HBox(12, iv, new VBox(3, nameL, stockL, priceL));

        // саны
        int[] qty = {1};
        Label qtyL = new Label("1");
        Button minus = new Button("−");
        minus.getStyleClass().add("qty-minus");
        Button plus = new Button("+");
        plus.getStyleClass().add("qty-plus");
        minus.setOnAction(e -> {
            if (qty[0] > 1) qtyL.setText(String.valueOf(--qty[0]));
        });
        plus.setOnAction(e -> {
            if (qty[0] < stock) qtyL.setText(String.valueOf(++qty[0]));
        });
        HBox qtyBox = new HBox(10, minus, qtyL, plus);
        qtyBox.setAlignment(Pos.CENTER_LEFT);
        Label amountCap = new Label("Саны");
        amountCap.getStyleClass().add("field-caption");

        // өлшем S / M / L
        ToggleGroup sizeGroup = new ToggleGroup();
        HBox sizeBox = new HBox(6);
        for (String s : new String[]{"S", "M", "L"}) {
            ToggleButton tb = new ToggleButton(s);
            tb.getStyleClass().add("size-button");
            tb.setToggleGroup(sizeGroup);
            if (s.equals("M")) tb.setSelected(true);
            sizeBox.getChildren().add(tb);
        }
        // бір өлшем әрқашан таңдаулы болсын
        sizeGroup.selectedToggleProperty().addListener((obs, old, now) -> {
            if (now == null) old.setSelected(true);
        });
        Label sizeCap = new Label("Өлшемі");
        sizeCap.getStyleClass().add("field-caption");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox options = new HBox(new VBox(6, amountCap, qtyBox), spacer, new VBox(6, sizeCap, sizeBox));

        // қосу батырмасы
        Button add = new Button(stock > 0 ? "Себетке қосу" : "Сатылып кетті");
        add.getStyleClass().add("add-button");
        add.setMaxWidth(Double.MAX_VALUE);
        add.setDisable(stock <= 0);
        add.setOnAction(e -> {
            String size = ((ToggleButton) sizeGroup.getSelectedToggle()).getText();
            addToCart(name, price, qty[0], size);
        });

        card.getChildren().addAll(top, options, add);
        return card;
    }

    // ===== себет =====
    private void addToCart(String name, double price, int amount, String size) {
        String key = name + "|" + size;
        CartItem item = cart.get(key);
        if (item == null) {
            cart.put(key, new CartItem(name, size, price, amount));
        } else {
            item.amount += amount;
        }
        renderCart();
    }

    private void renderCart() {
        cartContainer.getChildren().clear();

        if (cart.isEmpty()) {
            Label empty = new Label("Корзина әзірге бос");
            empty.getStyleClass().add("secondary-text");
            cartContainer.getChildren().add(empty);
        }

        double total = 0;
        int count = 0;

        for (Map.Entry<String, CartItem> entry : new ArrayList<>(cart.entrySet())) {
            CartItem it = entry.getValue();
            total += it.price * it.amount;
            count += it.amount;

            Label name = new Label(it.name);
            name.getStyleClass().add("product-name");
            Label info = new Label("Саны: " + it.amount + "   Өлшемі: " + it.size);
            info.getStyleClass().add("product-stock");
            Label price = new Label(String.format("%.0f ₸", it.price * it.amount));
            price.getStyleClass().add("product-price");

            Button remove = new Button("✕");
            remove.getStyleClass().add("qty-minus");
            remove.setOnAction(e -> {
                cart.remove(entry.getKey());
                renderCart();
            });

            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);

            HBox row = new HBox(10, new VBox(3, name, info, price), spacer, remove);
            row.setAlignment(Pos.CENTER_LEFT);
            row.getStyleClass().add("cart-item");
            cartContainer.getChildren().add(row);
        }

        countLabel.setText(String.valueOf(count));
        totalLabel.setText(String.format("%.0f ₸", total));
        orderButton.setDisable(cart.isEmpty());
    }
}