package kz.iitu.finalexam.repository.jdbc;

import kz.iitu.finalexam.repository.DataAccessException;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

/**
 * Настройки подключения к PostgreSQL из {@code db.properties}.
 *
 * <p>Обязательные ключи: {@code db.url}, {@code db.user}, {@code db.password}.
 * Необязательные: {@code db.schema} (по умолчанию {@value #DEFAULT_SCHEMA}),
 * {@code db.poolSize} (по умолчанию {@value #DEFAULT_POOL_SIZE}).
 */
public class DatabaseConfig {

    public static final String RESOURCE = "/db.properties";
    public static final String DEFAULT_SCHEMA = "coffee_house";
    public static final int DEFAULT_POOL_SIZE = 4;
    public static final int MAX_POOL_SIZE = 20;

    private final String url;
    private final String user;
    private final String password;
    private final String schema;
    private final int poolSize;

    public DatabaseConfig(String url, String user, String password, String schema, int poolSize) {
        if (url == null || !url.startsWith("jdbc:postgresql:")) {
            throw new IllegalArgumentException("db.url должен начинаться с jdbc:postgresql:");
        }
        if (user == null || user.isBlank()) {
            throw new IllegalArgumentException("db.user не может быть пустым");
        }
        if (password == null) {
            throw new IllegalArgumentException("Не задан db.password");
        }
        // Имя схемы подставляется в DDL (CREATE SCHEMA), поэтому разрешаем только безопасные символы
        if (schema == null || !schema.matches("[a-z_][a-z0-9_]{0,62}")) {
            throw new IllegalArgumentException("db.schema: допустимы строчные латинские буквы, цифры и _ "
                    + "(не с цифры), до 63 символов");
        }
        if (poolSize < 1 || poolSize > MAX_POOL_SIZE) {
            throw new IllegalArgumentException("db.poolSize должен быть от 1 до " + MAX_POOL_SIZE);
        }
        this.url = url;
        this.user = user;
        this.password = password;
        this.schema = schema;
        this.poolSize = poolSize;
    }

    public static DatabaseConfig fromProperties(Properties props) {
        String poolSizeText = props.getProperty("db.poolSize", String.valueOf(DEFAULT_POOL_SIZE)).strip();
        int poolSize;
        try {
            poolSize = Integer.parseInt(poolSizeText);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("db.poolSize должен быть целым числом: " + poolSizeText, e);
        }
        return new DatabaseConfig(
                required(props, "db.url"),
                required(props, "db.user"),
                required(props, "db.password"),
                props.getProperty("db.schema", DEFAULT_SCHEMA).strip(),
                poolSize);
    }

    /** Читает {@code db.properties} из ресурсов приложения. */
    public static DatabaseConfig loadFromClasspath() {
        try (InputStream in = DatabaseConfig.class.getResourceAsStream(RESOURCE)) {
            if (in == null) {
                throw new DataAccessException("Не найден файл настроек БД src/main/resources/db.properties — "
                        + "скопируйте db.properties.example и впишите свои значения");
            }
            Properties props = new Properties();
            try (Reader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
                props.load(reader);
            }
            return fromProperties(props);
        } catch (IOException e) {
            throw new DataAccessException("Не удалось прочитать db.properties", e);
        }
    }

    /** Те же настройки, но с другой схемой (используется тестами для временной схемы). */
    public DatabaseConfig withSchema(String otherSchema) {
        return new DatabaseConfig(url, user, password, otherSchema, poolSize);
    }

    public String getUrl() {
        return url;
    }

    public String getUser() {
        return user;
    }

    public String getPassword() {
        return password;
    }

    public String getSchema() {
        return schema;
    }

    public int getPoolSize() {
        return poolSize;
    }

    /** Пароль в журналы не попадает. */
    @Override
    public String toString() {
        return "DatabaseConfig[url=" + url + ", user=" + user + ", schema=" + schema + ", poolSize=" + poolSize + "]";
    }

    private static String required(Properties props, String key) {
        String value = props.getProperty(key);
        if (value == null) {
            throw new IllegalArgumentException("В db.properties нет ключа " + key);
        }
        return value.strip();
    }
}
