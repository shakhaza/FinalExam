package kz.iitu.finalexam.repository.json;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import kz.iitu.finalexam.repository.DataAccessException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Instant;
import java.util.UUID;

/**
 * Один JSON-файл с массивом записей, например data/users.json.
 * Файл читается и записывается целиком — для демо-приложения данных немного.
 */
public class JsonFile {

    private final Path path;
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    public JsonFile(Path path) {
        this.path = path;
    }

    /** Прочитать все записи; если файла ещё нет — пустой массив. */
    public JsonArray read() {
        if (!Files.exists(path)) {
            return new JsonArray();
        }
        try {
            String text = Files.readString(path, StandardCharsets.UTF_8);
            return JsonParser.parseString(text).getAsJsonArray();
        } catch (IOException | JsonParseException | IllegalStateException e) {
            throw new DataAccessException("Не удалось прочитать файл " + path, e);
        }
    }

    /**
     * Записать все записи. Сначала пишем во временный файл, потом заменяем им старый:
     * если программа упадёт посреди записи, старый файл останется целым.
     */
    public void write(JsonArray records) {
        try {
            Files.createDirectories(path.toAbsolutePath().getParent());
            Path temporary = path.resolveSibling(path.getFileName() + ".tmp");
            Files.writeString(temporary, gson.toJson(records), StandardCharsets.UTF_8);
            Files.move(temporary, path, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException e) {
            throw new DataAccessException("Не удалось записать файл " + path, e);
        }
    }

    // Помощники для полей, которые могут быть пустыми (null) — в JSON они записываются как null

    static String getText(JsonObject record, String name) {
        JsonElement value = record.get(name);
        if (value == null || value.isJsonNull()) {
            return null;
        }
        return value.getAsString();
    }

    static UUID getUuid(JsonObject record, String name) {
        String text = getText(record, name);
        return text == null ? null : UUID.fromString(text);
    }

    static Instant getInstant(JsonObject record, String name) {
        String text = getText(record, name);
        return text == null ? null : Instant.parse(text);
    }

    static String textOf(Object value) {
        return value == null ? null : value.toString();
    }
}
