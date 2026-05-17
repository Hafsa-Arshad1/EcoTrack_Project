package dao;

import model.User;
import util.DBConnection;
import util.PasswordUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

/**
 * Purpose:
 * Provides persistence and authentication operations for `Users` in SQLite.
 *
 * Parameters:
 * N/A
 *
 * Returns:
 * N/A
 *
 * Description:
 * - Handles user registration (insert with hashed password).
 * - Handles authentication (verify hashed password; supports legacy plaintext migration).
 * - Returns simple success/failure outcomes for controller consumption.
 *
 * Error handling:
 * - Most SQL exceptions are caught and converted to safe default outcomes (false/empty).
 *   This prevents UI crashes but can reduce diagnostics unless logged externally.
 */
public class UserDAO {

    /**
     * Purpose:
     * Registers a new user record.
     *
     * Parameters:
     * - username: Desired username (trimmed before saving).
     * - password: Plaintext password (hashed before saving).
     * - role: Role label ("User"/"Admin").
     *
     * Returns:
     * - boolean: true if insert succeeded; false otherwise (e.g., duplicate username).
     *
     * Description:
     * - Hashes the password using SHA-256.
     * - Normalizes the role value to keep compatibility with older DB constraints.
     */
    public boolean registerUser(String username, String password, String role) {
        String sql = "INSERT INTO Users (username, password_hash, role) VALUES (?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username.trim());
            pstmt.setString(2, PasswordUtil.sha256Hex(password));
            // Keep role values compatible with older DBs that enforce 'User'/'Admin' via CHECK.
            String normalizedRole = normalizeRole(role);
            pstmt.setString(3, normalizedRole);

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    /**
     * Purpose:
     * Authenticates a user by username and password.
     *
     * Parameters:
     * - username: Username entered on the login screen.
     * - password: Password entered on the login screen.
     *
     * Returns:
     * - Optional<User>: Present when authentication succeeds; empty otherwise.
     *
     * Description:
     * - Fetches the stored password hash for the user.
     * - Compares the SHA-256 hash of the entered password against the stored hash.
     * - Plaintext fallback has been removed (BR-05 fix). All passwords must be hashed.
     */
    public Optional<User> authenticate(String username, String password) {
        String sql = "SELECT id, username, password_hash, role FROM Users WHERE username = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username.trim());
            try (ResultSet rs = pstmt.executeQuery()) {
                if (!rs.next()) return Optional.empty();

                int id = rs.getInt("id");
                String uname = rs.getString("username");
                String stored = rs.getString("password_hash");
                String role = rs.getString("role");

                // BR-05 fix: verify against SHA-256 hash only. Plaintext fallback removed.
                String enteredHash = PasswordUtil.sha256Hex(password);
                boolean ok = stored != null && stored.equals(enteredHash);
                if (!ok) return Optional.empty();

                return Optional.of(new User(id, uname, role));
            }
        } catch (SQLException e) {
            return Optional.empty();
        }
    }

    /**
     * Purpose:
     * Normalizes role values for consistent storage and backward compatibility.
     *
     * Parameters:
     * - role: Raw role string from UI or caller.
     *
     * Returns:
     * - String: Normalized role ("User", "Admin", or trimmed custom value).
     *
     * Description:
     * Keeps role values compatible with DB constraints that may enforce fixed enumerations.
     */
    private static String normalizeRole(String role) {
        String value = role == null ? "" : role.trim();
        if (value.isBlank()) return "User";
        if (value.equalsIgnoreCase("admin")) return "Admin";
        if (value.equalsIgnoreCase("user")) return "User";
        return value;
    }
}
