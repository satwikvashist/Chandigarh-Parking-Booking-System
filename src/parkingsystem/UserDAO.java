package parkingsystem;

import java.sql.*;
import javax.swing.JOptionPane;

/**
 * Data-Access Object for User registration and login (plain SQL + PreparedStatement).
 */
public class UserDAO {

    /**
     * Registers a new user. Returns generated user_id, or -1 on failure.
     */
    public int registerUser(User user) {
        String sql = "INSERT INTO users (full_name, email, phone, password) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection()) {
            if (conn == null) return -1;

            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, user.getFullName());
                ps.setString(2, user.getEmail());
                ps.setString(3, user.getPhone());
                ps.setString(4, user.getPassword());
                ps.executeUpdate();

                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) return rs.getInt(1);
                }
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            JOptionPane.showMessageDialog(null,
                "Email already registered. Please use a different email.",
                "Registration Error", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null,
                "Registration failed: " + e.getMessage(),
                "Database Error", JOptionPane.ERROR_MESSAGE);
        }
        return -1;
    }

    /**
     * Authenticates a user by email and password. Returns User if valid, else null.
     */
    public User loginUser(String email, String password) {
        String sql = "SELECT user_id, full_name, email, phone FROM users WHERE email = ? AND password = ?";
        try (Connection conn = DBConnection.getConnection()) {
            if (conn == null) return null;

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, email);
                ps.setString(2, password);

                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        User u = new User();
                        u.setUserId(rs.getInt("user_id"));
                        u.setFullName(rs.getString("full_name"));
                        u.setEmail(rs.getString("email"));
                        u.setPhone(rs.getString("phone"));
                        return u;
                    }
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null,
                "Login failed: " + e.getMessage(),
                "Database Error", JOptionPane.ERROR_MESSAGE);
        }
        return null;
    }
}
