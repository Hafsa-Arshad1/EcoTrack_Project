package util;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Purpose:
 * Centralizes SQLite connection creation for the application.
 *
 * Parameters:
 * N/A
 *
 * Returns:
 * N/A
 *
 * Description:
 * - Uses a local file-based SQLite database (`ecotrack.db`) stored in the project working directory.
 * - Referenced by DAO classes to keep DB path logic consistent and avoid duplication.
 *
 * Data flow:
 * Controllers → DAOs → DBConnection → SQLite (`ecotrack.db`)
 */
public class DBConnection {

    private static final String JDBC_PREFIX = "jdbc:sqlite:";

    /**
     * Purpose:
     * Opens a JDBC connection to the local SQLite database file.
     *
     * Parameters:
     * - None
     *
     * Returns:
     * - Connection: An open JDBC connection to SQLite.
     *
     * Description:
     * - Resolves the DB file relative to `user.dir` (project folder when launched via Maven scripts).
     * - Throws SQLException to allow callers to handle DB connectivity issues appropriately.
     */
    public static Connection getConnection() throws SQLException {
        Path dbPath = Path.of(System.getProperty("user.dir"), "ecotrack.db");
        return DriverManager.getConnection(JDBC_PREFIX + dbPath.toAbsolutePath());
    }
}
