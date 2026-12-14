
package kz.iitu.finalexam.repository;

import kz.iitu.finalexam.DataBase.DataBaseConnection;
import kz.iitu.finalexam.authentication.UserSession;
import kz.iitu.finalexam.model.User;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;

public class UserRepository {

    // Save new user
    public boolean saveUser(User user) throws SQLException, IOException {

        String sql = "INSERT INTO users (full_name, email, password) VALUES (?, ?, ?)";

        try (Connection connection = DataBaseConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, user.getFullName());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getPassword());

            ps.executeUpdate();

            return true;
        }
    }

    // Find user by email
    public User findByEmail(String email) throws SQLException, IOException {

        String sql = "SELECT * FROM users WHERE email = ?";

        try (Connection connection = DataBaseConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, email);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                User user = new User(
                        rs.getInt("id"),
                        rs.getString("full_name"),
                        rs.getString("email"),
                        rs.getString("password")
                );

                return user;
            }
        }

        return null;
    }

    // Check if email exists
    public boolean emailExists(String email) throws SQLException, IOException {

        String sql = "SELECT id FROM users WHERE email = ?";

        try (Connection connection = DataBaseConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, email);

            ResultSet rs = ps.executeQuery();

            return rs.next();
        }
    }

    // Save profile after login
    public void saveProfile(UserSession session) throws SQLException, IOException {

        String sql = "INSERT INTO profiles (supabase_id, full_name, email) VALUES (?, ?, ?)";

        try (Connection connection = DataBaseConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setObject(1, UUID.fromString(session.getUserId()));
            ps.setString(2, session.getName());
            ps.setString(3, session.getEmail());

            ps.executeUpdate();
        }
    }

    public boolean profilesExists(String userId) throws SQLException, IOException {
        String sql = "SELECT id FROM profiles WHERE supabase_id = ?";

        try(Connection connection = DataBaseConnection.getConnection();
            PreparedStatement ps = connection.prepareStatement(sql))  {

            ps.setObject(1, UUID.fromString(userId));

            ResultSet rs = ps.executeQuery();
            return rs.next();
        }
    }
}
