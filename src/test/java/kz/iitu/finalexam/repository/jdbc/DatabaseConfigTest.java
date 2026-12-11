package kz.iitu.finalexam.repository.jdbc;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DatabaseConfigTest {

    private static Properties props(String... keyValues) {
        Properties props = new Properties();
        props.setProperty("db.url", "jdbc:postgresql://localhost:5432/coffee_house");
        props.setProperty("db.user", "postgres");
        props.setProperty("db.password", "secret");
        for (int i = 0; i < keyValues.length; i += 2) {
            props.setProperty(keyValues[i], keyValues[i + 1]);
        }
        return props;
    }

    @Test
    void optionalKeysHaveDefaults() {
        DatabaseConfig config = DatabaseConfig.fromProperties(props());

        assertEquals("coffee_house", config.getSchema());
        assertEquals(4, config.getPoolSize());
    }

    @Test
    void readsOptionalKeys() {
        DatabaseConfig config = DatabaseConfig.fromProperties(props("db.schema", "cafe", "db.poolSize", " 2 "));

        assertEquals("cafe", config.getSchema());
        assertEquals(2, config.getPoolSize());
    }

    @Test
    void missingRequiredKeyIsNamed() {
        Properties props = props();
        props.remove("db.password");

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> DatabaseConfig.fromProperties(props));
        assertTrue(error.getMessage().contains("db.password"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"Coffee", "1cafe", "cafe;drop", "cafe-house", "\"cafe\"", ""})
    void schemaNameMustBeSafeIdentifier(String schema) {
        assertThrows(IllegalArgumentException.class, () -> DatabaseConfig.fromProperties(props("db.schema", schema)));
    }

    @Test
    void urlMustBePostgres() {
        assertThrows(IllegalArgumentException.class,
                () -> DatabaseConfig.fromProperties(props("db.url", "jdbc:mysql://localhost/db")));
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "21", "four"})
    void poolSizeIsValidated(String poolSize) {
        assertThrows(IllegalArgumentException.class,
                () -> DatabaseConfig.fromProperties(props("db.poolSize", poolSize)));
    }

    @Test
    void passwordIsHiddenFromToString() {
        assertFalse(DatabaseConfig.fromProperties(props()).toString().contains("secret"));
    }

    @Test
    void withSchemaKeepsEverythingElse() {
        DatabaseConfig config = DatabaseConfig.fromProperties(props()).withSchema("it_test");

        assertEquals("it_test", config.getSchema());
        assertEquals("postgres", config.getUser());
    }
}
