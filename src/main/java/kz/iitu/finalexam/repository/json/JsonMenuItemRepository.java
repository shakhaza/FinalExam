package kz.iitu.finalexam.repository.json;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import kz.iitu.finalexam.model.beverage.MenuItem;
import kz.iitu.finalexam.model.beverage.MenuItemType;
import kz.iitu.finalexam.model.inventory.Ingredient;
import kz.iitu.finalexam.repository.MenuItemRepository;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Позиции меню в файле menu_items.json. Как и остальные JSON-хранилища, каждый метод
 * читает файл заново, а synchronized не даёт двум потокам писать одновременно.
 */
public class JsonMenuItemRepository implements MenuItemRepository {

    private final JsonFile file;

    public JsonMenuItemRepository(Path dataDirectory) {
        this.file = new JsonFile(dataDirectory.resolve("menu_items.json"));
    }

    @Override
    public synchronized Optional<MenuItem> findById(String code) {
        for (MenuItem item : readAll()) {
            if (item.getCode().equals(code)) {
                return Optional.of(item);
            }
        }
        return Optional.empty();
    }

    @Override
    public synchronized List<MenuItem> findAll() {
        return readAll();
    }

    /** Новая позиция добавляется в конец, существующая заменяется на своём месте. */
    @Override
    public synchronized void save(MenuItem item) {
        List<MenuItem> items = readAll();
        boolean replaced = false;
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).getCode().equals(item.getCode())) {
                items.set(i, item);
                replaced = true;
            }
        }
        if (!replaced) {
            items.add(item);
        }
        writeAll(items);
    }

    @Override
    public synchronized void deleteById(String code) {
        List<MenuItem> items = readAll();
        items.removeIf(item -> item.getCode().equals(code));
        writeAll(items);
    }

    private List<MenuItem> readAll() {
        List<MenuItem> items = new ArrayList<>();
        for (JsonElement record : file.read()) {
            items.add(fromJson(record.getAsJsonObject()));
        }
        return items;
    }

    private void writeAll(List<MenuItem> items) {
        JsonArray records = new JsonArray();
        for (MenuItem item : items) {
            records.add(toJson(item));
        }
        file.write(records);
    }

    private static JsonObject toJson(MenuItem item) {
        JsonObject json = new JsonObject();
        json.addProperty("code", item.getCode());
        json.addProperty("type", item.getType().name());
        json.addProperty("name", item.getName());
        json.addProperty("price", item.getPrice().toPlainString());
        json.addProperty("calories", item.getCalories());
        json.addProperty("prepTimeSeconds", item.getPrepTimeSeconds());
        json.addProperty("available", item.isAvailable());
        JsonArray ingredients = new JsonArray();
        for (Ingredient ingredient : item.getIngredients()) {
            ingredients.add(ingredient.name());
        }
        json.add("ingredients", ingredients);
        return json;
    }

    private static MenuItem fromJson(JsonObject json) {
        List<Ingredient> ingredients = new ArrayList<>();
        for (JsonElement ingredient : json.getAsJsonArray("ingredients")) {
            ingredients.add(Ingredient.valueOf(ingredient.getAsString()));
        }
        return new MenuItem(json.get("code").getAsString(), MenuItemType.valueOf(json.get("type").getAsString()),
                json.get("name").getAsString(), new BigDecimal(json.get("price").getAsString()),
                json.get("calories").getAsInt(), json.get("prepTimeSeconds").getAsInt(),
                json.get("available").getAsBoolean(), ingredients);
    }
}
