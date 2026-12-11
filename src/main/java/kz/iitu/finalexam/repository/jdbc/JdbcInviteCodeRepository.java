package kz.iitu.finalexam.repository.jdbc;

import kz.iitu.finalexam.model.user.InviteCode;
import kz.iitu.finalexam.model.user.Role;
import kz.iitu.finalexam.repository.InviteCodeRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static kz.iitu.finalexam.repository.jdbc.JdbcValues.getInstant;
import static kz.iitu.finalexam.repository.jdbc.JdbcValues.setNullableInstant;
import static kz.iitu.finalexam.repository.jdbc.JdbcValues.toTimestamp;

/**
 * Коды приглашения в таблице invite_codes (PostgreSQL).
 */
public class JdbcInviteCodeRepository extends BaseJdbcRepository implements InviteCodeRepository {

    private static final String COLUMNS = "code, role, created_by, created_at, expires_at, used_by, used_at";
    private static final String SELECT = "SELECT " + COLUMNS + " FROM invite_codes";

    /** У выпущенного кода меняется только отметка об использовании. */
    private static final String UPSERT = "INSERT INTO invite_codes (" + COLUMNS + ") "
            + "VALUES (?, ?, ?, ?, ?, ?, ?) "
            + "ON CONFLICT (code) DO UPDATE SET used_by = EXCLUDED.used_by, used_at = EXCLUDED.used_at";

    public JdbcInviteCodeRepository(JdbcTransactionRunner jdbc) {
        super(jdbc);
    }

    @Override
    public Optional<InviteCode> findById(String code) {
        List<InviteCode> found = findCodes(SELECT + " WHERE code = ?", code);
        if (found.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(found.get(0));
    }

    /** Новые коды — первыми. */
    @Override
    public List<InviteCode> findAll() {
        return findCodes(SELECT + " ORDER BY created_at DESC, code");
    }

    @Override
    public void save(InviteCode inviteCode) {
        Connection connection = null;
        try {
            connection = jdbc.getConnection();
            try (PreparedStatement statement = connection.prepareStatement(UPSERT)) {
                bind(statement, inviteCode);
                statement.executeUpdate();
            }
        } catch (SQLException e) {
            throw SqlErrors.translate("Не удалось сохранить код приглашения", e);
        } finally {
            jdbc.releaseConnection(connection);
        }
    }

    @Override
    public void deleteById(String code) {
        update("DELETE FROM invite_codes WHERE code = ?", code);
    }

    /**
     * Условие «used_by IS NULL» проверяет сама БД в одном UPDATE, поэтому из двух одновременных
     * регистраций по одному коду пройдёт только одна (вторая обновит 0 строк).
     */
    @Override
    public boolean saveUsageIfUnused(InviteCode usedCode) {
        if (!usedCode.isUsed()) {
            throw new IllegalArgumentException("Код ещё не отмечен использованным");
        }
        int updated = update("UPDATE invite_codes SET used_by = ?, used_at = ? WHERE code = ? AND used_by IS NULL",
                usedCode.getUsedBy(), toTimestamp(usedCode.getUsedAt()), usedCode.getCode());
        return updated == 1;
    }

    private List<InviteCode> findCodes(String sql, Object... parameters) {
        Connection connection = null;
        try {
            connection = jdbc.getConnection();
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                setParameters(statement, parameters);
                try (ResultSet rows = statement.executeQuery()) {
                    List<InviteCode> codes = new ArrayList<>();
                    while (rows.next()) {
                        codes.add(read(rows));
                    }
                    return codes;
                }
            }
        } catch (SQLException e) {
            throw SqlErrors.translate("Не удалось прочитать коды приглашения", e);
        } finally {
            jdbc.releaseConnection(connection);
        }
    }

    private static void bind(PreparedStatement statement, InviteCode code) throws SQLException {
        statement.setString(1, code.getCode());
        statement.setString(2, code.getRole().name());
        statement.setObject(3, code.getCreatedBy());
        statement.setObject(4, toTimestamp(code.getCreatedAt()));
        statement.setObject(5, toTimestamp(code.getExpiresAt()));
        statement.setObject(6, code.getUsedBy());
        setNullableInstant(statement, 7, code.getUsedAt());
    }

    private static InviteCode read(ResultSet row) throws SQLException {
        return new InviteCode(row.getString("code"), Role.valueOf(row.getString("role")),
                row.getObject("created_by", UUID.class), getInstant(row, "created_at"),
                getInstant(row, "expires_at"), row.getObject("used_by", UUID.class), getInstant(row, "used_at"));
    }
}
