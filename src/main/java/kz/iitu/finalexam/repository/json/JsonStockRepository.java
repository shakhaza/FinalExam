package kz.iitu.finalexam.repository.json;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import kz.iitu.finalexam.model.inventory.Ingredient;
import kz.iitu.finalexam.model.inventory.StockItem;
import kz.iitu.finalexam.repository.StockRepository;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Остатки склада в файле inventory.json.
 */
public class JsonStockRepository implements StockRepository {

    private final JsonFile file;

    public JsonStockRepository(Path dataDirectory) {
        this.file = new JsonFile(dataDirectory.resolve("inventory.json"));
    }

    @Override
    public synchronized Optional<StockItem> findById(Ingredient ingredient) {
        for (StockItem item : readAll()) {
            if (item.getIngredient() == ingredient) {
                return Optional.of(item);
            }
        }
        return Optional.empty();
    }

    @Override
    public synchronized List<StockItem> findAll() {
        return readAll();
    }

    @Override
    public synchronized void save(StockItem item) {
        List<StockItem> items = readAll();
        boolean replaced = false;
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).getIngredient() == item.getIngredient()) {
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
    public synchronized void deleteById(Ingredient ingredient) {
        List<StockItem> items = readAll();
        items.removeIf(item -> item.getIngredient() == ingredient);
        writeAll(items);
    }

    private List<StockItem> readAll() {
        List<StockItem> items = new ArrayList<>();
        for (JsonElement record : file.read()) {
            JsonObject json = record.getAsJsonObject();
            items.add(new StockItem(Ingredient.valueOf(json.get("ingredient").getAsString()),
                    json.get("amount").getAsInt(), json.get("threshold").getAsInt()));
        }
        return items;
    }

    private void writeAll(List<StockItem> items) {
        JsonArray records = new JsonArray();
        for (StockItem item : items) {
            JsonObject json = new JsonObject();
            json.addProperty("ingredient", item.getIngredient().name());
            json.addProperty("amount", item.getAmount());
            json.addProperty("threshold", item.getThreshold());
            records.add(json);
        }
        file.write(records);
    }
}
