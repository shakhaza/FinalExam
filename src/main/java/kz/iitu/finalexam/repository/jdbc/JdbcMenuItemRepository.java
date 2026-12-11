package kz.iitu.finalexam.repository.jdbc;

import kz.iitu.finalexam.model.beverage.MenuItem;
import kz.iitu.finalexam.model.beverage.MenuItemType;
import kz.iitu.finalexam.model.inventory.Ingredient;
import kz.iitu.finalexam.repository.MenuItemRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Позиции меню в таблице menu_items (PostgreSQL). Ингредиенты хранятся строкой через запятую.
 */
public class JdbcMenuItemRepository extends BaseJdbcRepository implements MenuItemRepository {

    private static final String COLUMNS = "code, type, name, price, calories, prep_time_seconds, available, ingredients";
    private static final String SELECT = "SELECT " + COLUMNS + " FROM menu_items";

    /** У существующей позиции меняются только цена и доступность. */
    private static final String UPSERT = "INSERT INTO menu_items (" + COLUMNS + ") VALUES (?, ?, ?, ?, ?, ?, ?, ?) "
            + "ON CONFLICT (code) DO UPDATE SET price = EXCLUDED.price, available = EXCLUDED.available";

    public JdbcMenuItemRepository(JdbcTransactionRunner jdbc) {
        super(jdbc);
    }

    @Override
    public Optional<MenuItem> findById(String code) {
        List<MenuItem> found = findItems(SELECT + " WHERE code = ?", code);
        if (found.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(found.get(0));
    }

    @Override
    public List<MenuItem> findAll() {
        return findItems(SELECT + " ORDER BY position");
    }

    @Override
    public void save(MenuItem item) {
        update(UPSERT, item.getCode(), item.getType().name(), item.getName(), item.getPrice(), item.getCalories(),
                item.getPrepTimeSeconds(), item.isAvailable(), joinIngredients(item.getIngredients()));
    }

    @Override
    public void deleteById(String code) {
        update("DELETE FROM menu_items WHERE code = ?", code);
    }

    private List<MenuItem> findItems(String sql, Object... parameters) {
        Connection connection = null;
        try {
            connection = jdbc.getConnection();
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                setParameters(statement, parameters);
                try (ResultSet rows = statement.executeQuery()) {
                    List<MenuItem> items = new ArrayList<>();
                    while (rows.next()) {
                        items.add(read(rows));
                    }
                    return items;
                }
            }
        } catch (SQLException e) {
            throw SqlErrors.translate("Не удалось прочитать меню", e);
        } finally {
            jdbc.releaseConnection(connection);
        }
    }

    private static MenuItem read(ResultSet row) throws SQLException {
        return new MenuItem(row.getString("code"), MenuItemType.valueOf(row.getString("type")),
                row.getString("name"), row.getBigDecimal("price"), row.getInt("calories"),
                row.getInt("prep_time_seconds"), row.getBoolean("available"),
                splitIngredients(row.getString("ingredients")));
    }

    static String joinIngredients(List<Ingredient> ingredients) {
        StringBuilder text = new StringBuilder();
        for (Ingredient ingredient : ingredients) {
            if (text.length() > 0) {
                text.append(',');
            }
            text.append(ingredient.name());
        }
        return text.toString();
    }

    static List<Ingredient> splitIngredients(String text) {
        List<Ingredient> ingredients = new ArrayList<>();
        for (String name : text.split(",")) {
            if (!name.isBlank()) {
                ingredients.add(Ingredient.valueOf(name.strip()));
            }
        }
        return ingredients;
    }
}
