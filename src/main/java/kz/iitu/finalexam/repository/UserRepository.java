package kz.iitu.finalexam.repository;

import kz.iitu.finalexam.DataBase.DataBaseConnection;
import kz.iitu.finalexam.authentication.UserSession;
import kz.iitu.finalexam.model.Account;


import java.io.IOException;
import java.sql.*;
import java.util.UUID;

public class UserRepository {

    public Account account(String email) throws SQLException, IOException {
        String sql = "SELECT * FROM users WHERE LOWER(email) = LOWER(?)";
        try (Connection connection = DataBaseConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, email);

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Account account = new Account(rs.getString("supabase_id"), rs.getString("full_name"), rs.getString("password"));
                return account;
            }
            return null;
        }
    }


    public void insertVerified(UserSession user, String hash) throws SQLException, IOException {
        String sql = "INSERT INTO users " + "(full_name, email, password, supabase_id) " + "VALUES (?, ?, ?, ?)";
        try (Connection connection = DataBaseConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, user.getName());
            ps.setString(2, user.getEmail());
            ps.setString(3, hash);
            ps.setObject(4, UUID.fromString(user.getUserId()));
            ps.executeUpdate();
        }
    }


    public void linkVerified(UserSession user) throws SQLException, IOException {
        String sql = "UPDATE public.users SET supabase_id=? WHERE lower(email)=lower(?) AND supabase_id IS NULL";
        try (Connection db = DataBaseConnection.getConnection();
             PreparedStatement ps = db.prepareStatement(sql)) {
            ps.setObject(1, UUID.fromString(user.getUserId()));
            ps.setString(2, user.getEmail());
            if (ps.executeUpdate() != 1) throw new SQLException("Sign in again");
        }
    }


    //  Move old account to users table
    public void migrateVerified(UserSession user, String hash) throws SQLException, IOException {
        String sql = "INSERT INTO users " + "(full_name, email, password, supabase_id) " + "VALUES (?, ?, ?, ?)";

        try (Connection connection = DataBaseConnection.getConnection()) {
            connection.setAutoCommit(false);

            try(Statement statement = connection.createStatement();
                PreparedStatement ps = connection.prepareStatement(sql)) {

                statement.execute("SET LOCAL lock_timeout = '3s'");
                statement.execute("LOCK TABLE users IN SHARE ROW EXCLUSIVE MODE");

                if (userExists(connection,user))
                    throw new SQLException("User already exists", "P0002");

                String name = findProfileName(connection,user);

                ps.setString(1, name);
                ps.setString(2, user.getEmail());
                ps.setString(3,hash);
                ps.setObject(4, UUID.fromString(user.getUserId()));

                ps.executeUpdate();

                connection.commit();
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }

        }

    }


    // Save profile after login
    public void saveProfile(UserSession session) throws SQLException, IOException {

        String sql = "INSERT INTO profiles (supabase_id, full_name, email) VALUES (?, ?, ?) " +
                "ON CONFLICT (supabase_id) DO NOTHING";

        try (Connection connection = DataBaseConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setObject(1, UUID.fromString(session.getUserId()));
            ps.setString(2, session.getName());
            ps.setString(3, session.getEmail());

            ps.executeUpdate();
        }
    }

    // Меняет имя в обеих таблицах (users и profiles) одной транзакцией: либо обе, либо ни одной
    public void updateName(String userId, String name) throws SQLException, IOException {
        try (Connection connection = DataBaseConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                updateNameInTable(connection, "UPDATE users SET full_name = ? WHERE supabase_id = ?", userId, name);
                updateNameInTable(connection, "UPDATE profiles SET full_name = ? WHERE supabase_id = ?", userId, name);
                connection.commit();
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        }
    }

    private void updateNameInTable(Connection connection, String sql, String userId, String name) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setObject(2, UUID.fromString(userId));
            if (ps.executeUpdate() == 0)
                throw new SQLException("User not found");
        }
    }

    public boolean profilesExists(String userId) throws SQLException, IOException {
        String sql = "SELECT id FROM profiles WHERE supabase_id = ?";

        try (Connection connection = DataBaseConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setObject(1, UUID.fromString(userId));

            ResultSet rs = ps.executeQuery();
            return rs.next();
        }
    }

    // Check if user already exists
    private boolean userExists(Connection connection, UserSession user)
            throws SQLException {

        String sql = "SELECT id FROM users " +
                "WHERE LOWER(email) = LOWER(?) OR supabase_id = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, user.getEmail());
            ps.setObject(2, UUID.fromString(user.getUserId()));

            ResultSet rs = ps.executeQuery();

            return rs.next();
        }
    }

    // Save trusted device
    public void saveDevice(UUID userId, byte[] tokenHash)
            throws SQLException, IOException {

        String sql = "INSERT INTO coffee_trusted_devices " +
                "(supabase_id, token_hash, expires_at) " +
                "VALUES (?, ?, NOW() + INTERVAL '30 days')";

        try (Connection connection = DataBaseConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setObject(1, userId);
            ps.setBytes(2, tokenHash);

            ps.executeUpdate();
        }
    }

    // Check trusted device
    public boolean checkDevice(UUID userId, byte[] tokenHash)
            throws SQLException, IOException {

        String sql = "SELECT 1 FROM coffee_trusted_devices " +
                "WHERE supabase_id = ? AND token_hash = ? " +
                "AND expires_at > NOW()";

        try (Connection connection = DataBaseConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setObject(1, userId);
            ps.setBytes(2, tokenHash);

            ResultSet rs = ps.executeQuery();

            return rs.next();
        }
    }


    // Find old profile
    private String findProfileName(Connection connection, UserSession user)
            throws SQLException {

        String sql = "SELECT full_name FROM profiles " + "WHERE supabase_id = ? AND LOWER(email) = LOWER(?)";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setObject(1, UUID.fromString(user.getUserId()));
            ps.setString(2, user.getEmail());

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {

                String name = rs.getString("full_name");

                if (name == null || name.isEmpty()) {
                    return user.getName();
                }

                return name;
            }

            throw new SQLException("Profile not found", "P0002");
        }
    }
}
