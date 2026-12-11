package kz.iitu.finalexam.repository.jdbc;

import kz.iitu.finalexam.model.inventory.Ingredient;
import kz.iitu.finalexam.model.inventory.StockItem;
import kz.iitu.finalexam.repository.StockRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Остатки склада в таблице inventory (PostgreSQL).
 */
public class JdbcStockRepository extends BaseJdbcRepository implements StockRepository {

    private static final String SELECT = "SELECT ingredient, amount, threshold FROM inventory";

    private static final String UPSERT = "INSERT INTO inventory (ingredient, amount, threshold) VALUES (?, ?, ?) "
            + "ON CONFLICT (ingredient) DO UPDATE SET amount = EXCLUDED.amount, threshold = EXCLUDED.threshold";

    public JdbcStockRepository(JdbcTransactionRunner jdbc) {
        super(jdbc);
    }

    @Override
    public Optional<StockItem> findById(Ingredient ingredient) {
        List<StockItem> found = findItems(SELECT + " WHERE ingredient = ?", ingredient.name());
        if (found.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(found.get(0));
    }

    @Override
    public List<StockItem> findAll() {
        return findItems(SELECT + " ORDER BY ingredient");
    }

    @Override
    public void save(StockItem item) {
        update(UPSERT, item.getIngredient().name(), item.getAmount(), item.getThreshold());
    }

    @Override
    public void deleteById(Ingredient ingredient) {
        update("DELETE FROM inventory WHERE ingredient = ?", ingredient.name());
    }

    private List<StockItem> findItems(String sql, Object... parameters) {
        Connection connection = null;
        try {
            connection = jdbc.getConnection();
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                setParameters(statement, parameters);
                try (ResultSet rows = statement.executeQuery()) {
                    List<StockItem> items = new ArrayList<>();
                    while (rows.next()) {
                        items.add(new StockItem(Ingredient.valueOf(rows.getString("ingredient")),
                                rows.getInt("amount"), rows.getInt("threshold")));
                    }
                    return items;
                }
            }
        } catch (SQLException e) {
            throw SqlErrors.translate("Не удалось прочитать склад", e);
        } finally {
            jdbc.releaseConnection(connection);
        }
    }
}
