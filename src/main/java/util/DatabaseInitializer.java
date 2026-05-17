package util;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Purpose:
 * Ensures the SQLite database schema exists and seeds default data.
 *
 * Parameters:
 * N/A
 *
 * Returns:
 * N/A
 *
 * Description:
 * - Creates required tables (`Users`, `Activities`) if they do not exist.
 * - Creates an index to optimize dashboard daily queries.
 * - Seeds a default admin account on first run using `INSERT OR IGNORE`.
 *
 * Error handling:
 * - Wraps SQL failures in a RuntimeException to indicate the application cannot proceed safely.
 */
public final class DatabaseInitializer {
    private DatabaseInitializer() {}

    /**
     * Purpose:
     * Creates tables/indexes and seeds default records.
     *
     * Parameters:
     * - None
     *
     * Returns:
     * - void
     *
     * Description:
     * - Called at application startup (`app.EcoTrackApp.start`).
     * - Safe to call multiple times; schema creation uses `IF NOT EXISTS` and seeding uses `OR IGNORE`.
     */
    public static void ensureSchema() {
        try (Connection conn = DBConnection.getConnection()) {
            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate("""
                        CREATE TABLE IF NOT EXISTS Users (
                          id INTEGER PRIMARY KEY AUTOINCREMENT,
                          username TEXT NOT NULL UNIQUE,
                          password_hash TEXT NOT NULL,
                          role TEXT NOT NULL DEFAULT 'User'
                        )
                        """);

                stmt.executeUpdate("""
                        CREATE TABLE IF NOT EXISTS Activities (
                          id INTEGER PRIMARY KEY AUTOINCREMENT,
                          user_id INTEGER NOT NULL,
                          category TEXT NOT NULL,
                          subtype TEXT NOT NULL,
                          value REAL NOT NULL,
                          co2e REAL NOT NULL,
                          date TEXT NOT NULL,
                          FOREIGN KEY(user_id) REFERENCES Users(id)
                        )
                        """);

                stmt.executeUpdate("CREATE INDEX IF NOT EXISTS idx_activities_user_date ON Activities(user_id, date)");
            }

            // Data flow: seeding provides a default user for first-run login and demonstration.
            seedAdmin(conn);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to initialize database", e);
        }
    }

    /**
     * Purpose:
     * Inserts a default admin user if it does not already exist.
     *
     * Parameters:
     * - conn: Open JDBC connection (reused from schema initialization for efficiency).
     *
     * Returns:
     * - void
     *
     * Description:
     * - Uses SHA-256 password hashing via `PasswordUtil`.
     * - Uses `INSERT OR IGNORE` to avoid duplicate insertion on subsequent runs.
     */
    private static void seedAdmin(Connection conn) throws SQLException {
        String sql = "INSERT OR IGNORE INTO Users(username, password_hash, role) VALUES(?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "admin");
            ps.setString(2, PasswordUtil.sha256Hex("admin"));
            // Some older DBs enforce role values via a CHECK constraint (e.g. 'User'/'Admin').
            ps.setString(3, "Admin");
            ps.executeUpdate();
        }
    }
}
