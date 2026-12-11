package kz.iitu.finalexam.repository.jdbc;

import org.junit.jupiter.api.Test;

import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DatabaseErrorMessageTest {

    @Test
    void wrongPasswordGetsHint() {
        SQLException cause = new SQLException("FATAL: password authentication failed for user \"postgres\"", "28P01");
        RuntimeException poolError = new RuntimeException("Failed to initialize pool", cause);

        String message = Database.connectionErrorMessage(poolError);

        assertTrue(message.startsWith("Не удалось подключиться к базе данных: FATAL: password authentication failed"));
        assertTrue(message.contains("db.password"));
        assertTrue(message.contains("Project Settings → Database"));
    }

    @Test
    void otherErrorsKeepOriginalMessage() {
        RuntimeException poolError = new RuntimeException("pool",
                new SQLException("Connection refused", "08001"));

        assertEquals("Не удалось подключиться к базе данных: Connection refused",
                Database.connectionErrorMessage(poolError));
    }
}
