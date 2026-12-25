# Coffee House


Coffee House is a desktop application for ordering food and drinks at a café. Customers can customize items, place an order and get a receipt in Kazakhstani tenge (KZT). When they sign in again, they can see their previous orders and check their status.

## 1. Team and project scope

A team of three students developed Coffee House as their final project for the Object-Oriented Programming course. The application combines a graphical interface, account authentication and order management.

## 2. Technologies and requirements

| Technology | How Coffee House uses it |
|---|---|
| Java 21 and JavaFX 21 | Application window, controls, event handling and video playback. The entire interface uses JavaFX without Swing. |
| FXML and CSS | Layouts for 11 screens and styling for their controls. |
| PostgreSQL and JDBC | Storage for accounts, profiles, trusted devices, orders and order items. |
| Supabase Auth and Brevo | Supabase verifies one-time codes. In the team's setup, a Supabase Edge Function sends emails through Brevo. |
| Gson and bcrypt | Parsing JSON responses and checking passwords against stored hashes. |
| Maven | Building the project and downloading dependencies declared in [pom.xml](pom.xml). |

### Java Collections

- `ArrayList<OrderItem>` holds the items in an order. The `Order.calculateTotal()` method adds up their prices, accounting for quantity.
- `LinkedHashMap<String, CartItem>` keeps basket items in the order the customer added them.
- `HashMap<Integer, Order>` lets `OrderRepository` match each item retrieved from the database to its order by ID.

## 3. Application logic and features

### Registration and sign-in

During registration, the application checks the name and email format and verifies that both passwords match. The password must contain at least eight characters. Once the customer confirms the six-digit code, the application saves the account and profile in PostgreSQL.

The application checks the password at sign-in. Customers who select **Remember this device** can sign in on that device for 30 days without entering another code. They still need their password.

To recover an account, the customer enters their registered email address, verifies the recovery code and types the new password twice. They have five minutes after verification to save the password. A successful reset removes all trusted-device records for that account.

### Menu, basket and orders

1. Choose **Coffee**, **Tea**, **Dessert**, **Snack** or **Ice cream** on the dashboard. Search matches product names within the selected category and ignores letter case.
2. Open a product to see its options. For example, choose **Hot** or **Iced** for a Matcha Latte, select a glass or teapot for eligible teas, or order one to eight slices of cake.
3. Adjust quantities or remove items in the basket. The total reflects the selected options and quantities.
4. At checkout, the application saves the order and its items in one transaction. If a SQL operation fails, the application rolls back the transaction.
5. The receipt shows the order number and total in KZT. A new order starts in the `Preparing` state. Once five seconds have passed, the next history refresh changes the status to `Ready` and saves it in the database.

The product catalog is defined in Java. Order history and profile statistics come from PostgreSQL. Checkout records the order without processing a real payment.

### Profiles and data operations

| Operation | Example in Coffee House |
|---|---|
| Create | Register an account and save an order with its items. |
| Read | Load the profile and order history, then count active and completed orders. |
| Update | Change the display name in Settings, reset a password or update an order's status. |
| Delete | Remove trusted-device records when the customer resets their password. |

Customers can add, replace or remove a JPG or PNG profile photo up to 5 MB. The application stores the photo on the current computer in `~/.coffee-house/avatars` and also displays it on the dashboard.

## 4. Design and interface

| Screens | What the customer sees |
|---|---|
| Login, Register, ForgotPassword, VerifyEmail | Account forms, validation messages, six code boxes and a 60-second countdown before requesting another code. |
| DashBoard, ProductDetails | Sidebar navigation, search, categories, product cards, customization options and the basket. |
| Receipt, History | Receipts, order items, totals and preparation status. |
| Profile, Settings, Info | Profile photo, order counts, display name settings and frequently asked questions. |

The [FXML directory](src/main/resources/kz/iitu/finalexam/fxml) contains the layouts. [auth.css](src/main/resources/kz/iitu/finalexam/css/auth.css) styles the account screens, while [style.css](src/main/resources/kz/iitu/finalexam/css/style.css) styles the main interface.

## 5. Project structure and code quality

The entry point is [Main.java](src/main/java/kz/iitu/finalexam/Main.java). JavaFX loads `Login.fxml` at startup.

| Package | Responsibility | Example classes |
|---|---|---|
| `controller` | Handle user actions and navigation | `LoginController`, `DashboardController`, `ProfileController` |
| `authentication` | Manage sign-in, email verification and sessions | `AuthService`, `SupabaseAuth`, `TrustedDevice` |
| `Service` | Calculate order totals, update names and manage photos | `OrdersService`, `UserService`, `AvatarService` |
| `model` and `model.order` | Represent orders, items, receipts and order states | `Order`, `OrderItem`, `Receipt`, `OrderState` |
| `repository` | Execute SQL queries and convert results to Java objects | `UserRepository`, `OrderRepository` |
| `DataBase` | Read configuration and connect to PostgreSQL | `DataBaseConnection` |

### Four principles of object-oriented programming

| Principle | Example from the source code |
|---|---|
| Encapsulation | [Order](src/main/java/kz/iitu/finalexam/model/Order.java) keeps its `state` field private. The `moveToNextStatus()` method controls how the order changes state. |
| Inheritance | `Main` extends the JavaFX `Application` class and overrides `start(Stage)`. |
| Abstraction | The [OrderState](src/main/java/kz/iitu/finalexam/model/order/OrderState.java) interface defines the shared operations `getName()`, `isActive()` and `next()`. |
| Polymorphism | The same call to `state.isActive()` returns `true` for `PreparingState` and `false` for `ReadyState`. The profile uses this result to count orders. |

### Database access and error handling

[UserRepository](src/main/java/kz/iitu/finalexam/repository/UserRepository.java) and [OrderRepository](src/main/java/kz/iitu/finalexam/repository/OrderRepository.java) bind values through `PreparedStatement`. For example, when looking up an account, `account()` uses `ps.setString(1, email)` to bind the email address to the placeholder in `LOWER(email) = LOWER(?)`.

Controllers validate input and display messages for incorrect codes, mismatched passwords and connection errors. When saving an order, `commit()` confirms the transaction and `rollback()` reverses changes if a SQL operation fails.

## 6. Setup on another computer

You need **JDK 21**, access to PostgreSQL, an internet connection and an inbox for verification codes. The project includes the Maven Wrapper. Run the build commands from the folder containing `pom.xml`.

### Step 1. Get the project

```bash
git clone --branch backup-master https://github.com/shakhaza/FinalExam.git
cd FinalExam
java -version
javac -version
```

Both Java commands should report version 21. If you already have the project open in IntelliJ IDEA, select JDK 21 in the project settings and reload Maven dependencies.

### Step 2. Connect to PostgreSQL

**Team database.** Get the connection details from the project owner. Skip the schema script for this database.

**New database.** In pgAdmin, create an empty database named `coffee_house`. Open its Query Tool and run [database/schema.sql](database/schema.sql) once. The script creates five tables — `users`, `profiles`, `coffee_trusted_devices`, `orders` and `order_items`.

Copy [database.properties.example](database.properties.example) to `database.properties` beside `pom.xml`. Enter your connection details.

```properties
database.url=jdbc:postgresql://localhost:5432/coffee_house
database.user=YOUR_DATABASE_USER
database.password=YOUR_DATABASE_PASSWORD
```

For a remote database, replace the local JDBC URL with the server address. Git ignores `database.properties`. Share credentials privately.

### Step 3. Check email delivery

[SupabaseAuth.java](src/main/java/kz/iitu/finalexam/authentication/SupabaseAuth.java) contains the Supabase project URL and publishable key. If you use the team's project, confirm that email delivery is active. For a separate project, set your own `Supabase_URL` and `Supabase_Key`, enable six-digit codes and configure email delivery for registration, sign-in and password recovery.

The SQL script creates only the application tables. Deploy the Edge Function and configure Brevo separately. Keep the email service credentials on the server.

### Step 4. Build and launch

| Platform | Build | Launch |
|---|---|---|
| macOS / Linux | `sh mvnw package` | `sh mvnw javafx:run` |
| Windows PowerShell | `.\mvnw.cmd package` | `.\mvnw.cmd javafx:run` |

In IntelliJ IDEA, you can run the Maven goal `javafx:run`. If the application cannot find `database.properties`, check the working directory.

### Step 5. Verify the result

Register a test account, verify the email address, add an item to the basket and place an order. After five seconds, open History. The order number and total should match the receipt. Sign out and back in to confirm that the order history and display name persist.
