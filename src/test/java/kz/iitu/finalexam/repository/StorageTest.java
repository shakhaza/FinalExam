package kz.iitu.finalexam.repository;

import kz.iitu.finalexam.model.user.HashedPassword;
import kz.iitu.finalexam.model.user.User;
import kz.iitu.finalexam.repository.json.JsonInviteCodeRepository;
import kz.iitu.finalexam.repository.json.JsonUserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StorageTest {

    @TempDir
    Path dataDirectory;

    private static Properties settings(String storage) {
        Properties settings = new Properties();
        settings.setProperty("storage", storage);
        return settings;
    }

    @Test
    void jsonModeUsesFilesInDataDirectory() {
        Properties settings = settings("json");
        settings.setProperty("data.dir", dataDirectory.toString());

        try (Storage storage = Storage.fromProperties(settings)) {
            assertInstanceOf(JsonUserRepository.class, storage.getUsers());
            assertInstanceOf(JsonInviteCodeRepository.class, storage.getInviteCodes());
            storage.getTransactions().runInTransaction(() -> storage.getUsers().save(User.newCustomer(
                    "Иван", "ivan", new HashedPassword("aGFzaA==", "c2FsdA=="), Instant.now())));
        }

        assertTrue(Files.exists(dataDirectory.resolve("users.json")));
    }

    @Test
    void unknownModeIsAnError() {
        assertThrows(IllegalArgumentException.class, () -> Storage.fromProperties(settings("mongo")));
    }

    @Test
    void defaultAppPropertiesSelectJson() throws Exception {
        try (InputStream in = StorageTest.class.getResourceAsStream(Storage.APP_PROPERTIES)) {
            assertNotNull(in, "app.properties должен лежать в src/main/resources");
            Properties settings = new Properties();
            settings.load(in);
            assertEquals("json", settings.getProperty("storage"));
            assertEquals("data", settings.getProperty("data.dir"));
        }
    }
}
