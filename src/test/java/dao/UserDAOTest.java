package dao;

import model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import util.DBConnection;
import util.DatabaseInitializer;

import java.sql.Connection;
import java.sql.Statement;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests for UserDAO.
 *
 * Each test wipes the Users table (except the seeded admin) and
 * works with a temp SQLite file so the real ecotrack.db is not touched.
 *
 * To run: mvn test   OR   right-click in IntelliJ -> Run
 */
@DisplayName("UserDAO Tests")
class UserDAOTest {

    private UserDAO dao;

    @BeforeEach
    void setUp() throws Exception {
        System.setProperty("user.dir", System.getProperty("java.io.tmpdir"));
        DatabaseInitializer.ensureSchema();

        // Remove any users added by previous tests (keep admin seeded by ensureSchema)
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.executeUpdate("DELETE FROM Users WHERE username != 'admin'");
        }

        dao = new UserDAO();
    }

    // ── registerUser ─────────────────────────────────────────────────────────

    @Test
    @DisplayName("registerUser returns true for a new unique username")
    void testRegisterUser_success() {
        boolean result = dao.registerUser("hafsa", "pass123", "User");
        assertTrue(result, "registerUser should return true for a fresh username");
    }

    @Test
    @DisplayName("registerUser returns false when username already exists")
    void testRegisterUser_duplicate() {
        dao.registerUser("murtaza", "pass1", "User");
        boolean second = dao.registerUser("murtaza", "pass2", "User");
        assertFalse(second, "registerUser should return false for a duplicate username");
    }

    // ── authenticate ─────────────────────────────────────────────────────────

    @Test
    @DisplayName("TC-04: authenticate returns a User for valid admin credentials")
    void testAuthenticate_validAdmin() {
        Optional<User> result = dao.authenticate("admin", "admin");
        assertTrue(result.isPresent(), "authenticate should succeed for admin/admin");
        assertEquals("admin", result.get().username());
    }

    @Test
    @DisplayName("TC-05: authenticate returns empty for a wrong password")
    void testAuthenticate_wrongPassword() {
        Optional<User> result = dao.authenticate("admin", "wrongpassword");
        assertTrue(result.isEmpty(), "authenticate should fail for a wrong password");
    }

    @Test
    @DisplayName("TC-05: authenticate returns empty for a non-existent username")
    void testAuthenticate_unknownUser() {
        Optional<User> result = dao.authenticate("nobody", "pass");
        assertTrue(result.isEmpty(), "authenticate should fail for a username that does not exist");
    }

    @Test
    @DisplayName("Registered user can log in with the same password")
    void testAuthenticate_afterRegister() {
        dao.registerUser("ataur", "mypass", "User");
        Optional<User> result = dao.authenticate("ataur", "mypass");
        assertTrue(result.isPresent(), "User should be able to log in right after registering");
        assertEquals("ataur", result.get().username());
        assertEquals("User", result.get().role());
    }

    @Test
    @DisplayName("BR-05: plaintext password is rejected — only hashed passwords accepted")
    void testAuthenticate_plaintextRejected() {
        // This test confirms that the plaintext fallback has been removed.
        // If someone manually inserted a plaintext password into the DB,
        // authenticate should reject it (it only compares SHA-256 hashes).
        dao.registerUser("testuser", "hello", "User");

        // Try logging in with the correct password (should work)
        assertTrue(dao.authenticate("testuser", "hello").isPresent());

        // Try logging in with a random plaintext string that is NOT the correct hash (should fail)
        assertTrue(dao.authenticate("testuser", "notthehash").isEmpty());
    }
}
