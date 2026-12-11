package kz.iitu.finalexam.repository;

import kz.iitu.finalexam.repository.jdbc.Database;
import kz.iitu.finalexam.repository.jdbc.DatabaseConfig;
import kz.iitu.finalexam.repository.jdbc.JdbcInviteCodeRepository;
import kz.iitu.finalexam.repository.jdbc.JdbcMenuItemRepository;
import kz.iitu.finalexam.repository.jdbc.JdbcStockRepository;
import kz.iitu.finalexam.repository.jdbc.JdbcTransactionRunner;
import kz.iitu.finalexam.repository.jdbc.JdbcUserRepository;
import kz.iitu.finalexam.repository.jdbc.SchemaInitializer;
import kz.iitu.finalexam.repository.json.JsonInviteCodeRepository;
import kz.iitu.finalexam.repository.json.JsonMenuItemRepository;
import kz.iitu.finalexam.repository.json.JsonStockRepository;
import kz.iitu.finalexam.repository.json.JsonTransactionRunner;
import kz.iitu.finalexam.repository.json.JsonUserRepository;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.Properties;

/**
 * Набор репозиториев выбранного хранилища. Режим задаётся в app.properties:
 * storage=json (по умолчанию, файлы в data/) или storage=jdbc (PostgreSQL).
 * Остальной код получает репозитории отсюда и не знает, какое хранилище выбрано.
 */
public class Storage implements AutoCloseable {

    public static final String APP_PROPERTIES = "/app.properties";

    private final UserRepository users;
    private final InviteCodeRepository inviteCodes;
    private final MenuItemRepository menuItems;
    private final StockRepository stock;
    private final TransactionRunner transactions;
    /** Подключение к БД; null в режиме JSON. */
    private final Database database;

    private Storage(UserRepository users, InviteCodeRepository inviteCodes, MenuItemRepository menuItems,
                    StockRepository stock, TransactionRunner transactions, Database database) {
        this.users = users;
        this.inviteCodes = inviteCodes;
        this.menuItems = menuItems;
        this.stock = stock;
        this.transactions = transactions;
        this.database = database;
    }

    /** JSON-файлы в указанной папке. База данных не нужна. */
    public static Storage json(Path dataDirectory) {
        return new Storage(new JsonUserRepository(dataDirectory), new JsonInviteCodeRepository(dataDirectory),
                new JsonMenuItemRepository(dataDirectory), new JsonStockRepository(dataDirectory),
                new JsonTransactionRunner(), null);
    }

    /** PostgreSQL: подключиться и создать таблицы, если их ещё нет. */
    public static Storage jdbc(DatabaseConfig config) {
        Database database = new Database(config);
        new SchemaInitializer(database).initialize();
        JdbcTransactionRunner transactions = new JdbcTransactionRunner(database.dataSource());
        return new Storage(new JdbcUserRepository(transactions), new JdbcInviteCodeRepository(transactions),
                new JdbcMenuItemRepository(transactions), new JdbcStockRepository(transactions),
                transactions, database);
    }

    /** Хранилище по настройкам. db.properties читается только в режиме jdbc. */
    public static Storage fromProperties(Properties settings) {
        String mode = settings.getProperty("storage", "json").strip();
        if (mode.equals("json")) {
            return json(Path.of(settings.getProperty("data.dir", "data").strip()));
        }
        if (mode.equals("jdbc")) {
            return jdbc(DatabaseConfig.loadFromClasspath());
        }
        throw new IllegalArgumentException("В app.properties storage должен быть json или jdbc, а не «" + mode + "»");
    }

    /** Хранилище по файлу app.properties из ресурсов; если файла нет — JSON в папке data. */
    public static Storage fromAppProperties() {
        Properties settings = new Properties();
        try (InputStream in = Storage.class.getResourceAsStream(APP_PROPERTIES)) {
            if (in != null) {
                settings.load(new InputStreamReader(in, StandardCharsets.UTF_8));
            }
        } catch (IOException e) {
            throw new DataAccessException("Не удалось прочитать app.properties", e);
        }
        return fromProperties(settings);
    }

    public UserRepository getUsers() {
        return users;
    }

    public InviteCodeRepository getInviteCodes() {
        return inviteCodes;
    }

    public MenuItemRepository getMenuItems() {
        return menuItems;
    }

    public StockRepository getStock() {
        return stock;
    }

    public TransactionRunner getTransactions() {
        return transactions;
    }

    /** Закрыть подключение к БД (в режиме JSON закрывать нечего). */
    @Override
    public void close() {
        if (database != null) {
            database.close();
        }
    }
}
