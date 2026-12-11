package kz.iitu.finalexam.repository.jdbc;

import kz.iitu.finalexam.model.user.InviteCode;
import kz.iitu.finalexam.model.user.Role;
import kz.iitu.finalexam.repository.InviteCodeRepository;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Коды приглашения в таблице {@code invite_codes}.
 */
public class JdbcInviteCodeRepository extends AbstractJdbcRepository implements InviteCodeRepository {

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
        return queryOne(SELECT + " WHERE code = ?", s -> s.setString(1, code), JdbcInviteCodeRepository::mapRow);
    }

    @Override
    public List<InviteCode> findAll() {
        return query(SELECT + " ORDER BY created_at DESC, code", StatementBinder.NONE,
                JdbcInviteCodeRepository::mapRow);
    }

    @Override
    public void save(InviteCode inviteCode) {
        update(UPSERT, s -> bind(s, inviteCode));
    }

    @Override
    public void deleteById(String code) {
        update("DELETE FROM invite_codes WHERE code = ?", s -> s.setString(1, code));
    }

    @Override
    public boolean saveUsageIfUnused(InviteCode usedCode) {
        if (!usedCode.isUsed()) {
            throw new IllegalArgumentException("Код ещё не отмечен использованным");
        }
        int updated = update("UPDATE invite_codes SET used_by = ?, used_at = ? WHERE code = ? AND used_by IS NULL",
                s -> {
                    s.setObject(1, usedCode.getUsedBy());
                    setInstant(s, 2, usedCode.getUsedAt());
                    s.setString(3, usedCode.getCode());
                });
        return updated == 1;
    }

    private static void bind(PreparedStatement s, InviteCode code) throws SQLException {
        s.setString(1, code.getCode());
        s.setString(2, code.getRole().name());
        s.setObject(3, code.getCreatedBy());
        setInstant(s, 4, code.getCreatedAt());
        setInstant(s, 5, code.getExpiresAt());
        s.setObject(6, code.getUsedBy());
        setInstant(s, 7, code.getUsedAt());
    }

    private static InviteCode mapRow(ResultSet row) throws SQLException {
        return new InviteCode(
                row.getString("code"),
                Role.valueOf(row.getString("role")),
                row.getObject("created_by", UUID.class),
                getInstant(row, "created_at"),
                getInstant(row, "expires_at"),
                row.getObject("used_by", UUID.class),
                getInstant(row, "used_at"));
    }
}
