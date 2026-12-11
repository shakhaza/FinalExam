package kz.iitu.finalexam.repository.jdbc;

import kz.iitu.finalexam.repository.DataAccessException;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Создаёт схему приложения и таблицы из {@code db/schema.sql}. Скрипт идемпотентный
 * ({@code CREATE ... IF NOT EXISTS}), поэтому его безопасно выполнять при каждом запуске.
 */
public final class SchemaInitializer {

    public static final String SCHEMA_SCRIPT = "/db/schema.sql";

    private final Database database;

    public SchemaInitializer(Database database) {
        this.database = Objects.requireNonNull(database, "database");
    }

    public void initialize() {
        List<String> statements = splitStatements(readScript());
        try (Connection connection = database.dataSource().getConnection()) {
            connection.setAutoCommit(false);
            try (Statement statement = connection.createStatement()) {
                // Имя схемы проверено в DatabaseConfig (только [a-z0-9_]), поэтому его можно подставить в DDL
                statement.execute("CREATE SCHEMA IF NOT EXISTS " + database.schema());
                for (String sql : statements) {
                    statement.execute(sql);
                }
                connection.commit();
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw SqlErrors.translate("Не удалось создать таблицы БД", e);
        }
    }

    /** Делит скрипт на отдельные команды по «;», убирая комментарии «--». */
    static List<String> splitStatements(String script) {
        StringBuilder withoutComments = new StringBuilder();
        for (String line : script.split("\\R")) {
            int comment = line.indexOf("--");
            withoutComments.append(comment >= 0 ? line.substring(0, comment) : line).append('\n');
        }
        List<String> statements = new ArrayList<>();
        for (String part : withoutComments.toString().split(";")) {
            String sql = part.strip();
            if (!sql.isEmpty()) {
                statements.add(sql);
            }
        }
        return statements;
    }

    private static String readScript() {
        try (InputStream in = SchemaInitializer.class.getResourceAsStream(SCHEMA_SCRIPT)) {
            if (in == null) {
                throw new DataAccessException("Не найден ресурс " + SCHEMA_SCRIPT);
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new DataAccessException("Не удалось прочитать " + SCHEMA_SCRIPT, e);
        }
    }
}
