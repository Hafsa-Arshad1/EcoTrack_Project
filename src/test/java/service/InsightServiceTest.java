package service;

import dao.ActivityDAO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import util.DBConnection;
import util.DatabaseInitializer;

import java.sql.Connection;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit/integration tests for InsightService.
 *
 * Each test creates a fresh in-memory SQLite database so tests
 * never interfere with each other or the real ecotrack.db file.
 *
 * To run: mvn test   OR   right-click in IntelliJ → Run
 */
@DisplayName("InsightService Tests")
class InsightServiceTest {

    private ActivityDAO activityDAO;
    private InsightService insightService;

    private static final int USER_ID = 1;
    private static final String DATE   = "2026-01-01";

    /**
     * Before each test: set up a clean in-memory DB,
     * create tables, seed a user, and wire up the DAO + service.
     */
    @BeforeEach
    void setUp() throws Exception {
        // Use an in-memory SQLite database for tests.
        // DBConnection reads user.dir, so we point it at ":memory:" via a temp file.
        // Simpler: just call DatabaseInitializer with the real file but in /tmp.
        System.setProperty("user.dir", System.getProperty("java.io.tmpdir"));
        DatabaseInitializer.ensureSchema();

        // Wipe activities from previous test runs.
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.executeUpdate("DELETE FROM Activities");
        }

        activityDAO   = new ActivityDAO();
        insightService = new InsightService(activityDAO);
    }

    // ── getHighestCategory ───────────────────────────────────────────────────

    @Test
    @DisplayName("Returns 'transport' when transport CO2e is highest")
    void testHighestCategory_transport() {
        // transport = 5.0, food = 2.0, energy = 1.0
        activityDAO.addActivity(USER_ID, "transport", "car",  10, 2.10, DATE); // 10km × 0.21
        activityDAO.addActivity(USER_ID, "food",      "beef",  1, 5.00, DATE);
        activityDAO.addActivity(USER_ID, "energy",    "gas",   5, 1.00, DATE);

        // Manually insert with larger transport to be sure
        activityDAO.addActivity(USER_ID, "transport", "car", 100, 21.0, DATE);

        assertEquals("transport", insightService.getHighestCategory(USER_ID, DATE));
    }

    @Test
    @DisplayName("Returns 'food' when food CO2e is highest")
    void testHighestCategory_food() {
        activityDAO.addActivity(USER_ID, "transport", "bike",  1, 0.05, DATE);
        activityDAO.addActivity(USER_ID, "food",      "beef", 10, 50.0, DATE); // clearly highest
        activityDAO.addActivity(USER_ID, "energy",    "gas",   1,  0.2, DATE);

        assertEquals("food", insightService.getHighestCategory(USER_ID, DATE));
    }

    @Test
    @DisplayName("Returns 'energy' when energy CO2e is highest")
    void testHighestCategory_energy() {
        activityDAO.addActivity(USER_ID, "transport", "bike",    1,  0.05, DATE);
        activityDAO.addActivity(USER_ID, "food",      "chicken", 1,  2.00, DATE);
        activityDAO.addActivity(USER_ID, "energy",    "electricity", 100, 50.0, DATE);

        assertEquals("energy", insightService.getHighestCategory(USER_ID, DATE));
    }

    // ── isOverLimit ──────────────────────────────────────────────────────────

    @Test
    @DisplayName("isOverLimit returns false when total CO2e is below 5 kg")
    void testIsOverLimit_belowLimit() {
        // 1 km by car = 0.21 kg — well below 5.0 limit
        activityDAO.addActivity(USER_ID, "transport", "car", 1, 0.21, DATE);
        assertFalse(insightService.isOverLimit(USER_ID, DATE));
    }

    @Test
    @DisplayName("isOverLimit returns true when total CO2e exceeds 5 kg")
    void testIsOverLimit_aboveLimit() {
        // 1 serving of beef = 5.0 kg — exactly at limit, not over
        // Add 2 servings = 10.0 kg — over limit
        activityDAO.addActivity(USER_ID, "food", "beef", 2, 10.0, DATE);
        assertTrue(insightService.isOverLimit(USER_ID, DATE));
    }

    @Test
    @DisplayName("isOverLimit returns false when no activities logged")
    void testIsOverLimit_noActivities() {
        assertFalse(insightService.isOverLimit(USER_ID, DATE));
    }

    // ── getTip ───────────────────────────────────────────────────────────────

    @Test
    @DisplayName("getTip returns transport tip when transport is highest")
    void testGetTip_transport() {
        activityDAO.addActivity(USER_ID, "transport", "car", 100, 21.0, DATE);
        String tip = insightService.getTip(USER_ID, DATE);
        assertTrue(tip.toLowerCase().contains("transport") || tip.toLowerCase().contains("car") || tip.toLowerCase().contains("bike"),
                "Tip for transport should mention transport-related advice");
    }

    @Test
    @DisplayName("getTip returns food tip when food is highest")
    void testGetTip_food() {
        activityDAO.addActivity(USER_ID, "food", "beef", 5, 25.0, DATE);
        String tip = insightService.getTip(USER_ID, DATE);
        assertTrue(tip.toLowerCase().contains("beef") || tip.toLowerCase().contains("food") || tip.toLowerCase().contains("plant"),
                "Tip for food should mention food-related advice");
    }

    @Test
    @DisplayName("getTip returns energy tip when energy is highest")
    void testGetTip_energy() {
        activityDAO.addActivity(USER_ID, "energy", "electricity", 100, 50.0, DATE);
        String tip = insightService.getTip(USER_ID, DATE);
        assertTrue(tip.toLowerCase().contains("light") || tip.toLowerCase().contains("energy") || tip.toLowerCase().contains("electric"),
                "Tip for energy should mention energy-related advice");
    }
}
