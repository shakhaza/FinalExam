package kz.iitu.finalexam.repository;

import kz.iitu.finalexam.DataBase.DataBaseConnection;
import kz.iitu.finalexam.authentication.UserSession;
import kz.iitu.finalexam.model.Account;

import java.io.IOException;
import java.sql.*;
import java.util.UUID;

public class UserRepository {

    public Account account(String email) throws SQLException, IOException {
        try (Connection connection = DataBaseConnection.getConnection()) {
            return account(connection, email);
        }
    }

    public Account account(Connection connection, String email) throws SQLException {
        String sql = "SELECT supabase_id, full_name, password " + "FROM users WHERE LOWER(email) = LOWER(?)";
        try(PreparedStatement ps = connection.prepareStatement(sql)) {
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
        String sql = "INSERT INTO users (full_name, email, password, supabase_id) " + "VALUES (?, ?, ?, ?)";
        try (Connection connection = DataBaseConnection.getConnection()) {
            connection.setAutoCommit(false);

            try (PreparedStatement ps = connection.prepareStatement(sql)) {
                ps.setString(1, user.getName());
                ps.setString(2, user.getEmail());
                ps.setString(3, hash);
                ps.setObject(4, UUID.fromString(user.getUserId()));

                ps.executeUpdate();
                saveProfile(connection, user);
                connection.commit();

            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        }
    }


    public void linkVerified(UserSession user) throws SQLException, IOException {
        String sql = "UPDATE public.users SET supabase_id=? WHERE lower(email)=lower(?) AND supabase_id IS NULL";
        try (Connection db = DataBaseConnection.getConnection();
             PreparedStatement ps = db.prepareStatement(sql)) {
            ps.setObject(1, UUID.fromString(user.getUserId()));
            ps.setString(2, user.getEmail());
            if (ps.executeUpdate() != 1)
                throw new SQLException("Sign in again");
        }
    }



    public void migrateVerified(UserSession user, String hash) throws SQLException, IOException {
        String sql = "INSERT INTO users " + "(full_name, email, password, supabase_id) " + "VALUES (?, ?, ?, ?)";

        try (Connection connection = DataBaseConnection.getConnection()) {
            connection.setAutoCommit(false);

            try (Statement statement = connection.createStatement();
                 PreparedStatement ps = connection.prepareStatement(sql)) {

                statement.execute("SET LOCAL lock_timeout = '3s'");
                statement.execute("LOCK TABLE users IN SHARE ROW EXCLUSIVE MODE");

                if (userExists(connection, user))
                    throw new SQLException("User already exists", "P0002");

                String name = findProfileName(connection, user);
                ps.setString(1, name);
                ps.setString(2, user.getEmail());
                ps.setString(3, hash);
                ps.setObject(4, UUID.fromString(user.getUserId()));

                ps.executeUpdate();
                connection.commit();

            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        }

    }


    // After login saveProfile
    private void saveProfile(Connection connection, UserSession user) throws SQLException {
        String sql = "INSERT INTO profiles (supabase_id, full_name, email) " + "VALUES (?, ?, ?) " + "ON CONFLICT (supabase_id) DO NOTHING";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setObject(1, UUID.fromString(user.getUserId()));
            ps.setString(2, user.getName());
            ps.setString(3, user.getEmail());
            ps.executeUpdate();
        }
    }


    public void updateName(String userId, String name) throws SQLException, IOException {
        try (Connection connection = DataBaseConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                int updated = updateNameInTable(connection, "UPDATE users SET full_name = ? WHERE supabase_id = ?", userId, name);
                if (updated == 0)
                    throw new SQLException("User not found");
                updateNameInTable(connection, "UPDATE profiles SET full_name = ? WHERE supabase_id = ?", userId, name);
                connection.commit();
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        }
    }


    private int updateNameInTable(Connection connection, String sql, String userId, String name) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setObject(2, UUID.fromString(userId));
            return ps.executeUpdate();
        }
    }


    private boolean userExists(Connection connection, UserSession user) throws SQLException {
        String sql = "SELECT id FROM users " + "WHERE LOWER(email) = LOWER(?) OR supabase_id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, user.getEmail());
            ps.setObject(2, UUID.fromString(user.getUserId()));

            ResultSet rs = ps.executeQuery();
            return rs.next();
        }
    }


    public void saveDevice(UUID userId, byte[] tokenHash) throws SQLException, IOException {
        String sql = "INSERT INTO coffee_trusted_devices " + "(supabase_id, token_hash, expires_at) " + "VALUES (?, ?, NOW() + INTERVAL '30 days')";
        try (Connection connection = DataBaseConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setObject(1, userId);
            ps.setBytes(2, tokenHash);
            ps.executeUpdate();
        }
    }


    public boolean checkDevice(Connection connection, UUID userId, byte[] tokenHash) throws SQLException {
        String sql = "SELECT 1 FROM coffee_trusted_devices " + "WHERE supabase_id = ? AND token_hash = ? " + "AND expires_at > NOW()";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setObject(1, userId);
            ps.setBytes(2, tokenHash);

            ResultSet rs = ps.executeQuery();
            return rs.next();
        }
    }



    private String findProfileName(Connection connection, UserSession user) throws SQLException {
        String sql = "SELECT full_name FROM profiles " + "WHERE supabase_id = ? AND LOWER(email) = LOWER(?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setObject(1, UUID.fromString(user.getUserId()));
            ps.setString(2, user.getEmail());

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                String name = rs.getString("full_name");
                if (name == null || name.isEmpty())
                    return user.getName();

                return name;
            }

            throw new SQLException("Profile not found", "P0002");
        }
    }

    public void resetPassword(UserSession user, String hash) throws SQLException, IOException {
        String update = "UPDATE users SET password = ? WHERE supabase_id = ? AND LOWER(email) = LOWER(?)";
        String revoke = "DELETE FROM coffee_trusted_devices WHERE supabase_id = ?";
        UUID id = UUID.fromString(user.getUserId());
        try (Connection connection = DataBaseConnection.getConnection()) {
            connection.setAutoCommit(false);
            try (PreparedStatement password = connection.prepareStatement(update);
                 PreparedStatement devices = connection.prepareStatement(revoke)) {
                password.setString(1, hash);
                password.setObject(2, id);
                password.setString(3, user.getEmail());
                if (password.executeUpdate() != 1)
                    throw new SQLException("No unique linked account");
                devices.setObject(1, id);
                devices.executeUpdate();
                connection.commit();
            } catch (SQLException ex) {
                connection.rollback();
                throw ex;
            }
        }
    }

}
