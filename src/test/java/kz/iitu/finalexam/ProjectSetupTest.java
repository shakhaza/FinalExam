package kz.iitu.finalexam;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * Проверка каркаса проекта: шаблон настроек БД лежит в ресурсах и содержит все нужные ключи.
 */
class ProjectSetupTest {

    @Test
    void dbPropertiesTemplateContainsConnectionKeys() throws IOException {
        try (InputStream in = ProjectSetupTest.class.getResourceAsStream("/db.properties.example")) {
            assertNotNull(in, "db.properties.example должен лежать в src/main/resources");

            Properties props = new Properties();
            try (Reader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
                props.load(reader);
            }

            for (String key : new String[]{"db.url", "db.user", "db.password"}) {
                String value = props.getProperty(key);
                assertNotNull(value, "нет ключа " + key);
                assertFalse(value.isBlank(), "пустое значение " + key);
            }
        }
    }
}
