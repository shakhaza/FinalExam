package kz.iitu.finalexam.controller;

import javafx.fxml.FXML;
import javafx.geometry.Rectangle2D;
import javafx.scene.media.*;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.paint.ImagePattern;
import javafx.scene.shape.Circle;
import kz.iitu.finalexam.Service.AvatarService;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.shape.Rectangle;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;

import java.io.IOException;
import java.io.InputStream;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javafx.scene.Parent;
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
    private Label cartErrorLabel;

    @FXML
    private TextField searchField;

    @FXML
    private ToggleGroup categoryGroup;

    @FXML
    private VBox sidebar;

    @FXML
    private VBox cartPanel;

    @FXML
    private Label basketLeft;

    @FXML
    private Label basketRight;

    @FXML
    private ImageView basketIcon;

    @FXML
    private Button userNameButton;

    @FXML
    private MenuButton notifications;

    @FXML
    private MenuItem emptyNotifications;

    private UserSession userSession;
    private boolean basketOpen;
    private Timeline basketAnimation = new Timeline();
    private Node homeView;
    private ArrayList<Node> productHistory = new ArrayList<>();
    private ArrayList<Node> cartViewNodes;
    private List<Product> products = new ArrayList<>();
    private Map<String, CartItem> cart = new LinkedHashMap<>();
    private OrdersService ordersService = new OrdersService(new OrderRepository());

    static class Product {
        String name;
        int stock;
        double price;
        int teapotPrice;
        String category;
        String description;
        String imagePath;
        String ingredients;
        boolean favorite;
        boolean cake;

        Product(String name, String category, int stock, double price, String description, String imagePath, String ingredients) {
            this.name = name;
            this.category = category;
            this.stock = stock;
            this.price = price;
            this.description = description;
            this.imagePath = imagePath;
            this.ingredients = ingredients;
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

    public void setUserSession(UserSession userSession) {
        this.userSession = userSession;
        Session.login(userSession);

        String name = userSession.getName();
        if (name == null || name.isBlank())
            name = userSession.getEmail();

        userNameButton.setText(name);
        updateAvatar(new AvatarService().load(userSession.getUserId()));
    }

    public void updateAvatar(Image photo) {
        if (photo == null) {
            String name = userNameButton.getText();
            String initial = name.isBlank() ? "?" : name.trim().substring(0, 1).toUpperCase();
            Label badge = new Label(initial);
            badge.getStyleClass().add("photo-initial");
            userNameButton.setGraphic(badge);
        } else {
            userNameButton.setGraphic(new Circle(15, new ImagePattern(photo)));
        }
    }

    // Новое имя из Settings: UserSession менять нельзя, поэтому создаём новую с этим именем
    public void updateUserName(String name) {
        setUserSession(new UserSession(userSession.getUserId(), name,
                userSession.getEmail(), userSession.getAccessToken()));
    }

    @FXML
    public void initialize() {
        setupSidebar();
        setupCartPanel();
        setupSearch();
        homeView = ((BorderPane) sidebar.getParent()).getCenter();
        addProducts();
        addDesserts();
        addSnacks();
        addIceCream();
        setupBanner();
        renderProducts("");
        renderCart();
    }

    private void setupCartPanel() {
        cartPanel.setMinWidth(0);
        cartPanel.maxWidthProperty().bind(cartPanel.prefWidthProperty());
        cartPanel.visibleProperty().bind(cartPanel.prefWidthProperty().greaterThan(0));
        cartPanel.managedProperty().bind(cartPanel.visibleProperty());
        Rectangle basketClip = new Rectangle();
        basketClip.widthProperty().bind(cartPanel.widthProperty());
        basketClip.heightProperty().bind(cartPanel.heightProperty());
        cartPanel.setClip(basketClip);
    }

    @FXML
    private void selectCategory(ActionEvent event) {
        ToggleButton button = (ToggleButton) event.getSource();
        button.setSelected(true);
        renderProducts(searchField.getText());
    }

    private void setupSearch() {
        searchField.textProperty().addListener(new ChangeListener<String>() {
            @Override
            public void changed(ObservableValue<? extends String> field, String oldText, String newText) {
                renderProducts(newText);
            }
        });
    }

    private void addDessert(String name, String photo, int price, boolean cake, String description, String ingredients) {
        Product dessert = new Product(name, "Dessert", 20, price, description, "/kz/iitu/finalexam/images/dessert/" + photo, ingredients);
        dessert.cake = cake;
        products.add(dessert);
    }

    private void addDesserts() {
        addDessert("Red Velvet Cake", "red-velvet-cake.jpg", 1500, true,
                "Soft cocoa layers with cream cheese frosting.",
                "Flour, cocoa, eggs, butter, cream cheese");
        addDessert("Honey Cake", "honey-cake.jpg", 1200, true,
                "Thin honey layers softened with sour cream.",
                "Honey, flour, eggs, butter, sour cream");
        addDessert("Napoleon Cake", "napoleon-cake.jpg", 1300, true,
                "Flaky pastry layered with vanilla custard.",
                "Flour, butter, milk, eggs, vanilla");
        addDessert("Chocolate Cake", "chocolate-cake.jpg", 1400, true,
                "Dark chocolate sponge with silky ganache.",
                "Cocoa, chocolate, flour, eggs, cream");
        addDessert("Strawberry Cake", "strawberry-cake.jpg", 1550, true,
                "Light sponge with strawberry and whipped cream.",
                "Strawberries, cream, eggs, flour");
        addDessert("Pistachio Cake", "pistachio-cake.jpg", 1700, true,
                "Pistachio sponge with a delicate nut cream.",
                "Pistachios, flour, cream, eggs");
        addDessert("Carrot Cake", "carrot-cake.jpg", 1300, true,
                "Spiced carrot sponge with walnut pieces.",
                "Carrots, walnuts, cinnamon, flour, cream cheese");
        addDessert("Black Forest Cake", "black-forest-cake.jpg", 1600, true,
                "Chocolate layers with cherries and cream.",
                "Cocoa, cherries, cream, eggs, flour");
        addDessert("Cheesecake", "cheesecake.jpg", 1450, true,
                "Baked vanilla cheesecake on a biscuit base.",
                "Cream cheese, eggs, biscuits, butter, vanilla");
        addDessert("Tiramisu Cake", "tiramisu-cake.jpg", 1550, true,
                "Coffee soaked layers with mascarpone and cocoa.",
                "Coffee, mascarpone, eggs, ladyfingers, cocoa");
        addDessert("Chocolate Muffin", "chocolate-muffin.jpg", 700, false,
                "A soft cocoa muffin with chocolate chunks.",
                "Flour, cocoa, chocolate, milk, eggs");
        addDessert("Croissant", "croissant.jpg", 750, false,
                "A golden pastry with flaky butter layers.",
                "Flour, butter, milk, yeast");
        addDessert("Chocolate Brownie", "chocolate-brownie.jpg", 850, false,
                "Dense chocolate brownie with a crisp top.",
                "Chocolate, butter, sugar, eggs, flour");
        addDessert("Macaron", "macaron.jpg", 600, false,
                "Almond shells with vanilla filling.",
                "Almond flour, egg whites, sugar, vanilla cream");
        addDessert("Chocolate Eclair", "chocolate-eclair.jpg", 800, false,
                "Choux pastry with custard and chocolate glaze.",
                "Flour, eggs, milk, butter, chocolate");
        addDessert("Cinnamon Roll", "cinnamon-roll.jpg", 900, false,
                "A soft cinnamon swirl with cream cheese icing.",
                "Flour, cinnamon, butter, milk, cream cheese");
        addDessert("Chocolate Chip Cookie", "chocolate-chip-cookie.jpg", 550, false,
                "A buttery cookie with chocolate chips.",
                "Flour, butter, eggs, chocolate chips");
        addDessert("Glazed Donut", "glazed-donut.jpg", 650, false,
                "A yeast doughnut with a thin vanilla glaze.",
                "Flour, milk, yeast, sugar, vanilla");
        addDessert("Belgian Waffle", "belgian-waffle.jpg", 1000, false,
                "A golden waffle with a tender center.",
                "Flour, butter, eggs, milk");
        addDessert("Apple Pie", "apple-pie.jpg", 950, false,
                "Buttery pastry filled with cinnamon apples.",
                "Apples, flour, butter, cinnamon, sugar");
    }


    private void addSnacks() {
        products.add(new Product("Chicken Club Sandwich", "Snack", 20, 1750,
                "Toasted layers of chicken, crisp lettuce and tomato.",
                "/kz/iitu/finalexam/images/snack/chicken-club-sandwich.jpg",
                "Bread, chicken, lettuce, tomato, mayonnaise"));
        products.add(new Product("Grilled Cheese Sandwich", "Snack", 20, 1150,
                "Golden toast with a melted cheese center.",
                "/kz/iitu/finalexam/images/snack/grilled-cheese-sandwich.jpg",
                "Bread, cheddar, butter"));
        products.add(new Product("Tuna Sandwich", "Snack", 20, 1550,
                "A creamy tuna filling with crisp cucumber.",
                "/kz/iitu/finalexam/images/snack/tuna-sandwich.jpg",
                "Bread, tuna, cucumber, mayonnaise"));
        products.add(new Product("Turkey Sandwich", "Snack", 20, 1650,
                "Sliced turkey with fresh greens and mustard.",
                "/kz/iitu/finalexam/images/snack/turkey-sandwich.jpg",
                "Bread, turkey, lettuce, mustard"));
        products.add(new Product("Caprese Panini", "Snack", 20, 1650,
                "Pressed Italian bread with mozzarella and basil.",
                "/kz/iitu/finalexam/images/snack/caprese-panini.jpg",
                "Ciabatta, mozzarella, tomato, basil"));
        products.add(new Product("Chicken Caesar Wrap", "Snack", 20, 1850,
                "Grilled chicken and romaine in a soft tortilla.",
                "/kz/iitu/finalexam/images/snack/chicken-caesar-wrap.jpg",
                "Tortilla, chicken, romaine, parmesan, Caesar dressing"));
        products.add(new Product("Falafel Wrap", "Snack", 20, 1450,
                "Crispy falafel with fresh vegetables and tahini.",
                "/kz/iitu/finalexam/images/snack/falafel-wrap.jpg",
                "Flatbread, chickpeas, cucumber, tomato, tahini"));
        products.add(new Product("Chicken Quesadilla", "Snack", 20, 1750,
                "A toasted tortilla filled with chicken and melted cheese.",
                "/kz/iitu/finalexam/images/snack/chicken-quesadilla.jpg",
                "Tortilla, chicken, cheese, bell pepper"));
        products.add(new Product("Beef Burger", "Snack", 20, 2050,
                "A grilled beef patty with lettuce and tomato.",
                "/kz/iitu/finalexam/images/snack/beef-burger.jpg",
                "Bun, beef, lettuce, tomato, sauce"));
        products.add(new Product("Cheeseburger", "Snack", 20, 2250,
                "Grilled beef with cheddar and tangy pickles.",
                "/kz/iitu/finalexam/images/snack/cheeseburger.jpg",
                "Bun, beef, cheddar, pickles, mustard"));
        products.add(new Product("Chicken Burger", "Snack", 20, 1950,
                "Crispy chicken with fresh lettuce and a creamy dressing.",
                "/kz/iitu/finalexam/images/snack/chicken-burger.jpg",
                "Bun, breaded chicken, lettuce, mayonnaise"));
        products.add(new Product("French Fries", "Snack", 20, 750,
                "Thin, golden fries with a light sprinkle of salt.",
                "/kz/iitu/finalexam/images/snack/french-fries.jpg",
                "Potatoes, oil, salt"));
        products.add(new Product("Potato Wedges", "Snack", 20, 850,
                "Thick potato wedges seasoned with paprika.",
                "/kz/iitu/finalexam/images/snack/potato-wedges.jpg",
                "Potatoes, oil, paprika, garlic"));
        products.add(new Product("Onion Rings", "Snack", 20, 950,
                "Sweet onion rings in a crunchy coating.",
                "/kz/iitu/finalexam/images/snack/onion-rings.jpg",
                "Onions, flour, breadcrumbs, oil"));
        products.add(new Product("Chicken Nuggets", "Snack", 20, 1150,
                "Tender chicken bites in a crisp crumb coating.",
                "/kz/iitu/finalexam/images/snack/chicken-nuggets.jpg",
                "Chicken, flour, egg, breadcrumbs"));
        products.add(new Product("Mozzarella Sticks", "Snack", 20, 1350,
                "Breaded mozzarella with a warm melted center.",
                "/kz/iitu/finalexam/images/snack/mozzarella-sticks.jpg",
                "Mozzarella, breadcrumbs, egg, flour"));
        products.add(new Product("Garlic Bread", "Snack", 20, 650,
                "Toasted baguette brushed with garlic butter.",
                "/kz/iitu/finalexam/images/snack/garlic-bread.jpg",
                "Baguette, butter, garlic, parsley"));
        products.add(new Product("Cheese Pizza Slice", "Snack", 20, 950,
                "A pizza slice with tomato sauce and melted mozzarella.",
                "/kz/iitu/finalexam/images/snack/cheese-pizza-slice.jpg",
                "Pizza dough, tomato sauce, mozzarella, basil"));
        products.add(new Product("Pepperoni Pizza Slice", "Snack", 20, 1150,
                "A pizza slice topped with pepperoni and cheese.",
                "/kz/iitu/finalexam/images/snack/pepperoni-pizza-slice.jpg",
                "Pizza dough, tomato sauce, mozzarella, pepperoni"));
        products.add(new Product("Avocado Toast", "Snack", 20, 1550,
                "Creamy avocado on sourdough with fresh lemon.",
                "/kz/iitu/finalexam/images/snack/avocado-toast.jpg",
                "Sourdough, avocado, lemon, olive oil"));
    }

    private void addIceCream() {
        products.add(new Product("Vanilla Ice Cream", "Ice cream", 20, 750,
                "Creamy vanilla with a soft, smooth finish.",
                "/kz/iitu/finalexam/images/icecream/vanilla.jpg",
                "Milk, cream, sugar, vanilla"));
        products.add(new Product("Chocolate Ice Cream", "Ice cream", 20, 850,
                "Rich cocoa ice cream with dark chocolate.",
                "/kz/iitu/finalexam/images/icecream/chocolate.jpg",
                "Milk, cream, sugar, cocoa, dark chocolate"));
        products.add(new Product("Strawberry Ice Cream", "Ice cream", 20, 850,
                "A fruity scoop with ripe strawberry pieces.",
                "/kz/iitu/finalexam/images/icecream/strawberry.jpg",
                "Milk, cream, sugar, strawberries"));
        products.add(new Product("Pistachio Ice Cream", "Ice cream", 20, 1100,
                "Nutty pistachio ice cream with crushed pistachios.",
                "/kz/iitu/finalexam/images/icecream/pistachio.jpg",
                "Milk, cream, sugar, pistachios"));
        products.add(new Product("Salted Caramel Ice Cream", "Ice cream", 20, 950,
                "Golden caramel swirls with a pinch of sea salt.",
                "/kz/iitu/finalexam/images/icecream/salted-caramel.jpg",
                "Milk, cream, sugar, caramel, sea salt"));
        products.add(new Product("Mint Chocolate Chip Ice Cream", "Ice cream", 20, 950,
                "Cool mint ice cream with crisp chocolate chips.",
                "/kz/iitu/finalexam/images/icecream/mint-chocolate-chip.jpg",
                "Milk, cream, sugar, mint, chocolate chips"));
        products.add(new Product("Cookies and Cream Ice Cream", "Ice cream", 20, 950,
                "Vanilla ice cream with crunchy chocolate cookie pieces.",
                "/kz/iitu/finalexam/images/icecream/cookies-and-cream.jpg",
                "Milk, cream, sugar, vanilla, chocolate cookies (wheat)"));
        products.add(new Product("Mango Ice Cream", "Ice cream", 20, 900,
                "A tropical scoop blended with mango puree.",
                "/kz/iitu/finalexam/images/icecream/mango.jpg",
                "Milk, cream, sugar, mango puree"));
        products.add(new Product("Coffee Ice Cream", "Ice cream", 20, 900,
                "Creamy coffee ice cream made with espresso.",
                "/kz/iitu/finalexam/images/icecream/coffee.jpg",
                "Milk, cream, sugar, espresso"));
        products.add(new Product("Blueberry Ice Cream", "Ice cream", 20, 950,
                "A creamy scoop swirled with blueberry puree.",
                "/kz/iitu/finalexam/images/icecream/blueberry.jpg",
                "Milk, cream, sugar, blueberries"));
    }

    private void addProducts() {
        products.add(new Product("Espresso", "Coffee", 20, 1000,
                "A short, concentrated shot with a layer of crema.", "/kz/iitu/finalexam/images/coffee/espresso.jpg",
                "Ground coffee, water"));
        products.add(new Product("Doppio", "Coffee", 20, 1100,
                "A double shot of espresso, served without milk.", "/kz/iitu/finalexam/images/coffee/doppio.jpg",
                "Ground coffee, water"));
        products.add(new Product("Americano", "Coffee", 20, 1200,
                "Espresso topped with hot water.", "/kz/iitu/finalexam/images/coffee/americano.jpg",
                "Espresso, hot water"));
        products.add(new Product("Cappuccino", "Coffee", 20, 1450,
                "Espresso with steamed milk and a thick cap of foam.", "/kz/iitu/finalexam/images/coffee/cappuccino.jpg",
                "Espresso, steamed milk, milk foam"));
        products.add(new Product("Caffè Latte", "Coffee", 20, 1475,
                "Espresso softened with steamed milk and light foam.", "/kz/iitu/finalexam/images/coffee/latte.jpg",
                "Espresso, steamed milk, milk foam"));
        products.add(new Product("Flat White", "Coffee", 20, 1550,
                "Double espresso with a thin layer of silky microfoam.", "/kz/iitu/finalexam/images/coffee/flat-white.jpg",
                "Double espresso, steamed milk"));
        products.add(new Product("Vanilla Raf", "Coffee", 20, 1850,
                "Espresso, cream and vanilla sugar steamed together.", "/kz/iitu/finalexam/images/coffee/raf-coffee.jpg",
                "Espresso, cream, vanilla sugar"));
        products.add(new Product("Mocha / Mochaccino", "Coffee", 20, 1650,
                "Espresso and steamed milk with chocolate.", "/kz/iitu/finalexam/images/coffee/mocha.jpg",
                "Espresso, milk, chocolate"));
        products.add(new Product("Macchiato / Cortado", "Coffee", 20, 1250,
                "Espresso with a small amount of foam or warm milk.", "/kz/iitu/finalexam/images/coffee/cortado.jpg",
                "Espresso, milk"));
        products.add(new Product("Iced Americano", "Coffee", 20, 1250,
                "Espresso poured over cold water and ice.", "/kz/iitu/finalexam/images/coffee/iced-americano.jpg",
                "Espresso, cold water, ice"));
        products.add(new Product("Iced Latte", "Coffee", 20, 1500,
                "Cold milk and espresso served over ice.", "/kz/iitu/finalexam/images/coffee/iced-latte.jpg",
                "Espresso, milk, ice"));
        products.add(new Product("Espresso Tonic", "Coffee", 20, 1950,
                "Espresso layered over chilled tonic water and ice.", "/kz/iitu/finalexam/images/coffee/espresso-tonic.jpg",
                "Espresso, tonic water, ice"));
        products.add(new Product("Bumble / Orange Coffee", "Coffee", 20, 2000,
                "Espresso over orange juice, caramel syrup and ice.", "/kz/iitu/finalexam/images/coffee/bumble-coffee.jpg",
                "Espresso, orange juice, caramel syrup, ice"));
        products.add(new Product("Frappuccino / Glacé", "Coffee", 20, 2100,
                "A chilled coffee blended with ice or served with ice cream.", "/kz/iitu/finalexam/images/coffee/frappe.jpg",
                "Coffee with ice or ice cream"));
        products.add(new Product("Filter Coffee / Batch Brew", "Coffee", 20, 1150,
                "Black coffee brewed by slowly filtering hot water through ground beans.", "/kz/iitu/finalexam/images/coffee/batch-brew.jpg",
                "Ground coffee, filtered water"));
        products.add(new Product("V60 / Chemex Pour-Over", "Coffee", 20, 1400,
                "Hand-poured filter coffee brewed in a V60 or Chemex.", "/kz/iitu/finalexam/images/coffee/pour-over.jpg",
                "Ground coffee, filtered water"));
        products.add(new Product("Cold Brew", "Coffee", 20, 1750,
                "Coffee steeped in cold water for 12 to 24 hours.", "/kz/iitu/finalexam/images/coffee/cold-brew.jpg",
                "Ground coffee, cold water"));
        addTea("Black Tea", "black-tea.jpg", 700, 1400,
                "Classic black tea: malty Assam or Earl Grey scented with bergamot.",
                "Assam or Earl Grey tea, water");
        addTea("Green Tea", "green-tea.jpg", 700, 1400,
                "A light infusion of grassy Sencha or fragrant jasmine green tea.",
                "Sencha or jasmine green tea, water");
        addTea("Oolong", "oolong.jpg", 800, 1600,
                "Partially oxidized tea: creamy Milk Oolong or floral Tieguanyin.",
                "Milk Oolong or Tieguanyin, water");
        addTea("Herbal Tea", "herbal-tea.jpg", 800, 1500,
                "A herbal infusion of chamomile, mint or mountain herbs such as thyme.",
                "Chamomile, mint or mountain herbs, water");
        addTea("Hibiscus / Karkadeh", "hibiscus-karkadeh.jpg", 775, 1450,
                "A deep red infusion of hibiscus flowers with a tart finish.",
                "Hibiscus flowers, water");
        addTea("Pu-erh", "pu-erh.jpg", 900, 1900,
                "Yunnan tea in earthy ripe Shu or raw Sheng styles.",
                "Shu or Sheng Pu-erh, water");
        addTea("Black Tea with Milk", "black-tea-with-milk.jpg", 800, 1600,
                "Strong black tea softened with milk, served Kazakh style.",
                "Black tea, milk, water");
        addTea("Masala Tea", "masala-tea.jpg", 1550, 2500,
                "Milk tea simmered with cinnamon, cardamom, ginger and cloves.",
                "Tea, milk, cinnamon, cardamom, ginger, cloves");
        addTea("Matcha Latte", "matcha-latte.jpg", 1800, 0,
                "Whisked green matcha with milk, served hot or iced.",
                "Matcha, milk");
        addTea("Chai Latte", "chai-latte.jpg", 1650, 0,
                "Spiced tea concentrate blended with steamed milk.",
                "Spiced tea concentrate, steamed milk");
        addTea("Milk Tea with Millet (Tary)", "milk-tea-with-millet-tary.jpg", 1000, 1900,
                "Kazakh milk tea with toasted millet for a nutty finish.",
                "Tea, milk, toasted millet");
        addTea("Sea Buckthorn Tea", "sea-buckthorn-tea.jpg", 1300, 2250,
                "Tart sea buckthorn berries with orange, honey and ginger.",
                "Sea buckthorn, orange, honey, ginger");
        addTea("Berry Tea", "berry-tea.jpg", 1300, 2250,
                "Raspberry, currant and strawberry with a touch of mint.",
                "Raspberry, currant, strawberry, mint");
        addTea("Passionfruit-Orange Tea", "passionfruit-orange-tea.jpg", 1400, 2350,
                "Tangy passionfruit and orange in a fragrant fruit infusion.",
                "Passionfruit, orange");
        addTea("Tashkent Tea", "tashkent-tea.jpg", 1100, 2050,
                "Green and black tea with lemon, mint and honey or jam.",
                "Green and black tea, lemon, mint, honey or jam");
        addTea("Ginger-Lemon Tea", "ginger-lemon-tea.jpg", 1200, 2100,
                "Fresh ginger and lemon sweetened with honey.",
                "Ginger, lemon, honey");
        addTea("Currant-Mint Tea", "currant-mint-tea.jpg", 1200, 2100,
                "Bright currant tea finished with fresh mint.",
                "Currant, mint");
        addTea("Apple-Cinnamon Tea", "apple-cinnamon-tea.jpg", 1200, 2150,
                "Sweet apple and warming cinnamon steeped together.",
                "Apple, cinnamon");
        addTea("Peach Iced Tea", "peach-iced-tea.jpg", 1300, 0,
                "Chilled peach tea poured over ice.",
                "Tea, peach, ice");
        addTea("Lemon-Mint Iced Tea", "lemon-mint-iced-tea.jpg", 1300, 0,
                "Cold tea with lemon and fresh mint over ice.",
                "Tea, lemon, mint, ice");
        addTea("Berry Iced Tea", "berry-iced-tea.jpg", 1400, 0,
                "A chilled raspberry or cherry tea served over ice.",
                "Tea, raspberry or cherry, ice");
        addTea("Mango-Passionfruit Iced Tea", "mango-passionfruit-iced-tea.jpg", 1450, 0,
                "Iced tea with sweet mango and tangy passionfruit.",
                "Tea, mango, passionfruit, ice");
    }



    @FXML
    private void showBasketIcon() {
        move(basketLeft, -15, 0);
        move(basketRight, 15, 0);
        fade(basketIcon, 1);
    }

    @FXML
    private void hideBasketIcon() {
        move(basketLeft, 0, 0);
        move(basketRight, 0, 0);
        fade(basketIcon, 0);
    }

    private void move(Node node, int x, int y) {
        TranslateTransition animation = new TranslateTransition(Duration.millis(300), node);
        animation.setToX(x);
        animation.setToY(y);
        animation.play();
    }

    private void fade(Node node, int opacity) {
        node.setVisible(true);
        FadeTransition animation = new FadeTransition(Duration.millis(300), node);
        animation.setToValue(opacity);
        if (opacity == 0) {
            animation.setOnFinished(new EventHandler<ActionEvent>() {
                @Override
                public void handle(ActionEvent event) {
                    if (node.getOpacity() == 0) {
                        node.setVisible(false);
                    }
                }
            });
        }
        animation.play();
    }

    private boolean menuOpen = false;
    private final Timeline menuAnimation = new Timeline();

    private void setupSidebar() {
        sidebar.setPrefWidth(75);
        sidebar.minWidthProperty().bind(sidebar.prefWidthProperty());
        sidebar.maxWidthProperty().bind(sidebar.prefWidthProperty());
        Rectangle clip = new Rectangle();
        clip.widthProperty().bind(sidebar.widthProperty());
        clip.heightProperty().bind(sidebar.heightProperty());
        sidebar.setClip(clip);
    }

    @FXML
    private void toggleSidebar() {
        double start = sidebar.getPrefWidth();
        menuAnimation.stop();
        menuOpen = !menuOpen;
        int width = menuOpen ? 230 : 75;

        for (Node child : sidebar.getChildren()) {
            if (child instanceof Button) {
                Button button = (Button) child;
                if (menuOpen) {
                    button.setText(button.getAccessibleText());
                } else {
                    button.setText("");
                }
            }
        }

        menuAnimation.getKeyFrames().setAll(
            new KeyFrame(Duration.ZERO, new KeyValue(sidebar.prefWidthProperty(), start)),
            new KeyFrame(Duration.millis(220), new KeyValue(sidebar.prefWidthProperty(), width))
        );
        menuAnimation.playFromStart();
    }

    @FXML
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

    // Профиль открывается по нажатию на имя в шапке
    @FXML
    private void showProfile(ActionEvent event) {
        openView("Profile.fxml", event);
    }

    @FXML
    private void showSettings(ActionEvent event) {
        openView("Settings.fxml", event);
    }

    @FXML
    private void showHistory(ActionEvent event) {
        openView("History.fxml", event);
    }

    @FXML
    private void showInfo(ActionEvent event) {
        openView("Info.fxml", event);
    }

    @FXML
    private void onLogout() {
        try {
            Parent login = FXMLLoader.load(getClass().getResource("/kz/iitu/finalexam/fxml/Login.fxml"));
            if (player != null) {
                player.dispose();
                player = null;
            }
            Session.logout();
            userSession = null;
            cart.clear();
            sidebar.getScene().setRoot(login);
        } catch (IOException e) {
            showError("Could not open the login page.");
        }
    }

    private void openView(String fileName, ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/kz/iitu/finalexam/fxml/" + fileName));
            Node view = loader.load();
            Object controller = loader.getController();
            if (controller instanceof ProfileController) {
                ((ProfileController) controller).showProfile(userSession, this);
            } else if (controller instanceof HistoryController) {
                ((HistoryController) controller).showHistory(userSession);
            } else if (controller instanceof SettingsController) {
                ((SettingsController) controller).showSettings(userSession, this);
            }
            showInCenter(view, event);
        } catch (IOException exception) {
            showError("Could not open this page.");
        }
    }

    private void showInCenter(Node view, ActionEvent event) {
        BorderPane mainPane = (BorderPane) sidebar.getParent();
        productHistory.clear();
        mainPane.setCenter(view);
        for (Node child : sidebar.getChildren()) {
            child.getStyleClass().remove("menu-button-active");
        }
        // Имя в шапке — не пункт меню, поэтому его не подсвечиваем
        Button button = (Button) event.getSource();
        if (button != userNameButton) {
            button.getStyleClass().add("menu-button-active");
        }
    }


    @FXML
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

    // Ошибка показывается красной строкой в корзине над кнопкой ORDERING, а не отдельным окном
    private void showError(String message) {
        cartErrorLabel.setText(message);
        cartErrorLabel.setVisible(true);
        cartErrorLabel.setManaged(true);
    }

    // Прячем ошибку, когда корзина изменилась или заказ прошёл
    private void hideError() {
        cartErrorLabel.setVisible(false);
        cartErrorLabel.setManaged(false);
    }

    private void renderProducts(String filter) {
        productContainer.getChildren().clear();
        String search = "";
        if (filter != null)
            search = filter.trim().toLowerCase();

        ToggleButton selected = (ToggleButton) categoryGroup.getSelectedToggle();
        String category = "All";
        if (selected != null) {
            category = selected.getText();
        }
        boolean showBanner = category.equalsIgnoreCase("All") && search.isEmpty() && !featured.isEmpty();
        coffeeBanner.setVisible(showBanner);
        coffeeBanner.setManaged(showBanner);
        updateVideo();
        for (Product product : products) {
            if (!category.equalsIgnoreCase("All") && !category.equalsIgnoreCase(product.category)) {
                continue;
            }
            if (product.name.toLowerCase().contains(search)) {
                productContainer.getChildren().add(createProductCard(product));
            }
        }
    }

    Image loadImage(String path) {
        try (InputStream input = getClass().getResourceAsStream(path)) {
            if (input == null) {
                return null;
            }
            return new Image(input);
        } catch (IOException e) {
            return null;
        }
    }

    private void addTea(String name, String photo, int glassPrice, int teapotPrice, String description, String ingredients) {
        Product tea = new Product(name, "Tea", 20, glassPrice, description,
                "/kz/iitu/finalexam/images/tea/" + photo, ingredients);
        tea.teapotPrice = teapotPrice;
        products.add(tea);
    }

    private Button createProductCard(Product product) {
        Button card = new Button();
        setupHover(card);
        card.setGraphic(productHeader(product));
        card.setAccessibleText(product.name + " - view details");
        card.getStyleClass().add("product-card");
        card.setMinSize(250, 245);
        card.setPrefSize(250, 245);
        card.setMaxSize(250, 245);
        card.setOnMouseClicked(new EventHandler<MouseEvent>() {
            @Override
            public void handle(MouseEvent event) {
                if (event.getButton() == MouseButton.PRIMARY && event.getClickCount() == 1) {
                    showProductDetails(product);
                }
            }
        });
        return card;
    }

    private VBox productHeader(Product product) {
        Image image = loadImage(product.imagePath);
        ImageView imageView = new ImageView(image);
        int width = 208;
        int height = 124;
        if (image != null && image.getWidth() > 0 && image.getHeight() > 0) {
            double scale = Math.min(image.getWidth() / width, image.getHeight() / height);
            double w = width * scale;
            double h = height * scale;
            imageView.setViewport(new javafx.geometry.Rectangle2D(
                    (image.getWidth() - w) / 2, (image.getHeight() - h) / 2, w, h));
        }
        imageView.setFitWidth(width);
        imageView.setFitHeight(height);
        Rectangle clip = new Rectangle(width, height);
        clip.setArcWidth(16);
        clip.setArcHeight(16);
        imageView.setClip(clip);

        Label nameLabel = new Label(product.name);
        nameLabel.setWrapText(true);

        nameLabel.getStyleClass().add("product-name");

        Label priceLabel = new Label(String.format("%.0f ₸", product.price));

        priceLabel.getStyleClass().add("product-price");

        VBox productInfo = new VBox(3, nameLabel, priceLabel);
        productInfo.setAlignment(Pos.TOP_CENTER);
        nameLabel.setMaxWidth(width);
        nameLabel.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);
        VBox header = new VBox(7, imageView, productInfo);
        header.setAlignment(Pos.TOP_CENTER);
        return header;
    }

    @FXML private StackPane coffeeBanner;
    @FXML private ImageView bannerPhoto;
    @FXML private Label bannerName;
    @FXML private Label bannerText;
    @FXML private Button bannerButton;

    private final ArrayList<Product> featured = new ArrayList<>();
    private final Timeline slides = new Timeline();
    private int slideIndex;

    @FXML private BorderPane dashboardRoot;
    @FXML private MediaView coffeeVideo;
    @FXML private VBox bannerCopy;
    private MediaPlayer player;

    private void setupVideo() {
        coffeeBanner.prefHeightProperty().bind(dashboardRoot.heightProperty().multiply(0.68));
        coffeeBanner.setMinHeight(Region.USE_PREF_SIZE);
        coffeeBanner.setMaxHeight(Region.USE_PREF_SIZE);

        ChangeListener<Number> resize = new ChangeListener<Number>() {
            @Override
            public void changed(ObservableValue<? extends Number> value, Number oldSize, Number newSize) {
                resizeBanner();
            }
        };
        coffeeBanner.widthProperty().addListener(resize);
        coffeeBanner.heightProperty().addListener(resize);

        java.net.URL file = getClass().getResource("/kz/iitu/finalexam/videos/coffee.mp4");
        if (file == null) {
            return;
        }
        try {
            player = new MediaPlayer(new Media(file.toExternalForm()));
            player.setMute(true);
            player.setCycleCount(MediaPlayer.INDEFINITE);
            coffeeVideo.setMediaPlayer(player);
            player.setOnReady(new Runnable() {
                @Override
                public void run() {
                    resizeBanner();
                    updateVideo();
                }
            });
            player.setOnError(new Runnable() {
                @Override
                public void run() {
                    coffeeVideo.setVisible(false);
                }
            });
        } catch (MediaException error) {
            coffeeVideo.setVisible(false);
        }
    }

    // Keep the center of the picture and crop only the excess.
    private Rectangle2D centerCrop(double width, double height) {
        double scale = Math.min(width / coffeeBanner.getWidth(), height / coffeeBanner.getHeight());
        double cropWidth = coffeeBanner.getWidth() * scale;
        double cropHeight = coffeeBanner.getHeight() * scale;
        return new Rectangle2D((width - cropWidth) / 2, (height - cropHeight) / 2,
                cropWidth, cropHeight);
    }

    private void resizeBanner() {
        double width = coffeeBanner.getWidth();
        double height = coffeeBanner.getHeight();
        if (width <= 0 || height <= 0) {
            return;
        }
        Image image = bannerPhoto.getImage();
        if (image != null && !image.isError()) {
            bannerPhoto.setViewport(centerCrop(image.getWidth(), image.getHeight()));
            bannerPhoto.setFitWidth(width);
            bannerPhoto.setFitHeight(height);
        }
        if (player != null) {
            Media video = player.getMedia();
            if (video.getWidth() > 0 && video.getHeight() > 0) {
                coffeeVideo.setViewport(centerCrop(video.getWidth(), video.getHeight()));
                coffeeVideo.setFitWidth(width);
                coffeeVideo.setFitHeight(height);
            }
        }
    }

    private void updateVideo() {
        if (player == null) {
            return;
        }
        if (coffeeBanner.isVisible() && coffeeBanner.getScene() != null) {
            player.play();
        } else {
            player.pause();
        }
    }

    private void setupBanner() {
        for (Product product : products) {
            if (product.category.equals("Coffee") && product.stock > 0) {
                featured.add(product);
            }
        }
        if (featured.isEmpty()) {
            coffeeBanner.setVisible(false);
            coffeeBanner.setManaged(false);
            return;
        }
        setupVideo();
        showSlide();
        slides.getKeyFrames().add(new KeyFrame(Duration.seconds(5), new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                if (coffeeBanner.isVisible() && !coffeeBanner.isHover() && !bannerButton.isFocused()) {
                    slideIndex++;
                    if (slideIndex == featured.size()) {
                        slideIndex = 0;
                    }
                    showSlide();
                }
            }
        }));
        slides.setCycleCount(Timeline.INDEFINITE);
        coffeeBanner.sceneProperty().addListener(new ChangeListener<javafx.scene.Scene>() {
            @Override
            public void changed(ObservableValue<? extends javafx.scene.Scene> value,
                                javafx.scene.Scene oldScene, javafx.scene.Scene newScene) {
                if (newScene == null) {
                    slides.stop();
                    updateVideo();
                } else {
                    slides.playFromStart();
                    updateVideo();
                }
            }
        });
    }

    private void showSlide() {
        Product coffee = featured.get(slideIndex);
        bannerName.setText(coffee.name);
        bannerText.setText(coffee.description);
        bannerButton.setText(String.format("View coffee   %.0f ₸", coffee.price));
        bannerPhoto.setImage(loadImage(coffee.imagePath));
        resizeBanner();
        FadeTransition fadeIn = new FadeTransition(Duration.millis(400), bannerCopy);
        fadeIn.setFromValue(0.65);
        fadeIn.setToValue(1);
        fadeIn.play();
    }

    @FXML
    private void openFeatured() {
        showProductDetails(featured.get(slideIndex));
    }

    private void setupHover(Button card) {
        javafx.animation.ScaleTransition scale =
                new javafx.animation.ScaleTransition(Duration.millis(150), card);
        card.hoverProperty().addListener(new ChangeListener<Boolean>() {
            @Override
            public void changed(ObservableValue<? extends Boolean> value, Boolean old, Boolean over) {
                double size = over ? 1.025 : 1;
                scale.stop();
                scale.setToX(size);
                scale.setToY(size);
                scale.play();
            }
        });
    }



    void showProductDetails(Product product) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(
                    "/kz/iitu/finalexam/fxml/ProductDetails.fxml"));
            Parent page = loader.load();
            ProductDetailsController details = loader.getController();
            details.display(this, product, loadImage(product.imagePath));

            if (page instanceof ScrollPane) {
                ScrollPane productPage = (ScrollPane) page;

                if (productPage.getContent() instanceof VBox) {
                    VBox content = (VBox) productPage.getContent();
                    content.getChildren().add(createRecommendationSection(product));
                }
            }
            BorderPane dashboard = (BorderPane) sidebar.getParent();
            Node currentPage = dashboard.getCenter();

            if (currentPage == homeView) {
                productHistory.clear();
            } else if (currentPage != null) {
                productHistory.add(currentPage);
            }

            dashboard.setCenter(page);
        } catch (IOException exception) {
            showError("Could not open product details: " + exception.getMessage());
        }
    }

    void returnToMenu() {

        BorderPane dashboard = (BorderPane) sidebar.getParent();

        if (!productHistory.isEmpty()) {

            int lastIndex = productHistory.size() - 1;

            Node previousPage = productHistory.get(lastIndex);

            productHistory.remove(lastIndex);

            dashboard.setCenter(previousPage);

        } else {

            dashboard.setCenter(homeView);

        }
    }

    void addSelection(String name, String size, double price, int amount) {
        String key = name + "|" + size;
        CartItem item = cart.get(key);
        if (item == null) {
            cart.put(key, new CartItem(name, size, price, amount));
        } else {
            item.amount += amount;
        }
        renderCart();
        productHistory.clear();
        returnToMenu();
    }

    private void renderCart() {
        hideError();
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
            nameLabel.setWrapText(true);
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
            });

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

    // Recommended products
    private ArrayList<Product> getRecommendedProducts(Product current) {

        ArrayList<Product> result = new ArrayList<>();
        java.util.Random random = new java.util.Random();

        String[] categories = {
                "Coffee",
                "Tea",
                "Dessert",
                "Snack",
                "Ice cream"
        };

        for (int round = 0; round < 3; round++) {

            for (String category : categories) {

                ArrayList<Product> available = new ArrayList<>();

                for (Product product : products) {

                    if (product.category.equalsIgnoreCase(category)
                            && product != current
                            && product.stock > 0
                            && !result.contains(product)) {

                        available.add(product);
                    }
                }

                if (!available.isEmpty()) {
                    int index = random.nextInt(available.size());
                    result.add(available.get(index));
                }
            }
        }

        return result;
    }

    // Small product card
    private Button createRecommendationCard(Product product) {

        ImageView image = new ImageView();

        image.setImage(loadImage(product.imagePath));
        image.setFitWidth(132);
        image.setFitHeight(100);
        image.setPreserveRatio(true);
        image.setSmooth(true);

        StackPane imageBox = new StackPane(image);
        imageBox.setMinSize(132, 100);
        imageBox.setMaxSize(132, 100);

        Label name = new Label(product.name);
        name.setWrapText(true);
        name.setPrefWidth(132);
        name.setMinHeight(38);
        name.setMaxHeight(38);
        name.setAlignment(Pos.CENTER);
        name.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);

        name.setStyle(
                "-fx-font-size: 13px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #233528;"
        );

        Label price = new Label(
                String.format("%.0f \u20B8", product.price)
        );

        price.setStyle(
                "-fx-font-size: 16px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #315F39;"
        );

        VBox content = new VBox(6);
        content.setAlignment(Pos.CENTER);
        content.getChildren().addAll(imageBox, name, price);

        Button card = new Button();
        card.setGraphic(content);

        card.setMinSize(158, 200);
        card.setPrefSize(158, 200);
        card.setMaxSize(158, 200);

        String normalStyle =
                "-fx-background-color: #FFF8ED;" +
                "-fx-background-radius: 18;" +
                "-fx-padding: 10;" +
                "-fx-cursor: hand;" +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.10), 8, 0, 0, 3);";

        String hoverStyle =
                "-fx-background-color: #E1EDD8;" +
                "-fx-background-radius: 18;" +
                "-fx-padding: 10;" +
                "-fx-cursor: hand;" +
                "-fx-effect: dropshadow(gaussian, rgba(49,95,57,0.25), 12, 0, 0, 4);";

        card.setStyle(normalStyle);

        card.setOnMouseEntered(new EventHandler<javafx.scene.input.MouseEvent>() {
            @Override
            public void handle(javafx.scene.input.MouseEvent event) {
                card.setStyle(hoverStyle);
            }
        });

        card.setOnMouseExited(new EventHandler<javafx.scene.input.MouseEvent>() {
            @Override
            public void handle(javafx.scene.input.MouseEvent event) {
                card.setStyle(normalStyle);
            }
        });

        card.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                showProductDetails(product);
            }
        });

        return card;
    }

    // Horizontal scrolling animation
    private void moveRecommendations(ScrollPane scroll, int direction, Timeline animation) {

        double contentWidth = scroll.getContent().getBoundsInLocal().getWidth();
        double visibleWidth = scroll.getViewportBounds().getWidth();

        double distance = contentWidth - visibleWidth;

        if (distance <= 0)
            return;

        double target = scroll.getHvalue() + direction * 340.0 / distance;
        if (target > 1)
            target = 1;

        if (target < 0)
            target = 0;

        animation.stop();
        animation.getKeyFrames().clear();

        KeyValue value = new KeyValue(scroll.hvalueProperty(), target, javafx.animation.Interpolator.EASE_BOTH);
        KeyFrame frame = new KeyFrame(Duration.millis(350), value);

        animation.getKeyFrames().add(frame);
        animation.play();
    }

    // Recommendation section
    private VBox createRecommendationSection(Product current) {

        VBox section = new VBox(14);
        section.setAlignment(Pos.CENTER);
        section.setStyle("-fx-padding: 20 25 30 25;");

        Label title = new Label("You may also like");
        title.setStyle("-fx-font-size: 25px;" + "-fx-font-weight: bold;" + "-fx-text-fill: #233528;");

        HBox cards = new HBox(12);
        cards.setAlignment(Pos.CENTER_LEFT);
        cards.setStyle("-fx-padding: 10;");

        ArrayList<Product> recommended = getRecommendedProducts(current);
        for (Product product : recommended) {
            cards.getChildren().add(createRecommendationCard(product));
        }

        ScrollPane scroll = new ScrollPane(cards);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

        scroll.setPannable(true);
        scroll.setFitToHeight(true);
        scroll.setMinWidth(0);
        scroll.setMaxWidth(1028);
        scroll.setPrefHeight(225);
        scroll.setMinHeight(225);

        scroll.setStyle(
                "-fx-background-color: transparent;" +
                "-fx-background: transparent;" +
                "-fx-border-color: transparent;" +
                "-fx-padding: 0;"
        );

        HBox.setHgrow(scroll, Priority.ALWAYS);

        Button left = new Button("\u276E");
        Button right = new Button("\u276F");

        String arrowStyle =
                "-fx-background-color: #478F4F;" +
                "-fx-background-radius: 50;" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 20px;" +
                "-fx-font-weight: bold;" +
                "-fx-cursor: hand;";

        left.setStyle(arrowStyle);
        right.setStyle(arrowStyle);

        left.setMinSize(44, 44);
        left.setMaxSize(44, 44);

        right.setMinSize(44, 44);
        right.setMaxSize(44, 44);

        Timeline animation = new Timeline();

        left.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                moveRecommendations(scroll, -1, animation);
            }
        });

        right.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                moveRecommendations(scroll, 1, animation);
            }
        });

        HBox row = new HBox(12);
        row.setAlignment(Pos.CENTER);
        row.setMinWidth(0);

        row.getChildren().addAll(left, scroll, right);

        section.getChildren().addAll(title, row);

        return section;
    }

}