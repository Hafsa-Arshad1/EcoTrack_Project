package dao;

import model.Activity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import util.DBConnection;
import util.DatabaseInitializer;

import java.sql.Connection;
import java.sql.Statement;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests for ActivityDAO.
 *
 * Each test wipes the Activities table and starts fresh so results
 * are predictable and independent of other tests.
 *
 * The tests use the real SQLite driver against a temp file so the
 * full SQL stack is exercised.
 *
 * To run: mvn test   OR   right-click in IntelliJ → Run
 */
@DisplayName("ActivityDAO Tests")
class ActivityDAOTest {

    private ActivityDAO dao;

    private static final int    USER_ID  = 1;
    private static final String DATE     = "2026-06-01";
    private static final String OTHER_DATE = "2026-06-02";

    @BeforeEach
    void setUp() throws Exception {
        System.setProperty("user.dir", System.getProperty("java.io.tmpdir"));
        DatabaseInitializer.ensureSchema();

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.executeUpdate("DELETE FROM Activities");
        }

        dao = new ActivityDAO();
    }

    // ── addActivity ──────────────────────────────────────────────────────────

    @Test
    @DisplayName("TC-09: addActivity returns true when insert succeeds")
    void testAddActivity_success() {
        boolean result = dao.addActivity(USER_ID, "transport", "car", 12.5, 2.625, DATE);
        assertTrue(result, "addActivity should return true when the insert succeeds");
    }

    @Test
    @DisplayName("TC-09: inserted activity appears in listActivities")
    void testAddActivity_appearsInList() {
        dao.addActivity(USER_ID, "transport", "car", 12.5, 2.625, DATE);
        List<Activity> list = dao.listActivities(USER_ID, DATE);
        assertEquals(1, list.size(), "One activity should appear in the list after insert");
        assertEquals("transport", list.get(0).category());
        assertEquals("car", list.get(0).subtype());
        assertEquals(12.5, list.get(0).value(), 0.001);
        assertEquals(2.625, list.get(0).co2e(), 0.001);
    }

    // ── getDailyTotal ────────────────────────────────────────────────────────

    @Test
    @DisplayName("getDailyTotal returns 0.0 when no activities logged for that date")
    void testGetDailyTotal_empty() {
        double total = dao.getDailyTotal(USER_ID, DATE);
        assertEquals(0.0, total, 0.001, "Daily total should be 0.0 when nothing is logged");
    }

    @Test
    @DisplayName("getDailyTotal sums CO2e correctly for multiple activities")
    void testGetDailyTotal_multipleActivities() {
        dao.addActivity(USER_ID, "transport", "car",  10, 2.1,  DATE);
        dao.addActivity(USER_ID, "food",      "beef",  1, 5.0,  DATE);
        dao.addActivity(USER_ID, "energy",    "gas",   5, 1.0,  DATE);

        double total = dao.getDailyTotal(USER_ID, DATE);
        assertEquals(8.1, total, 0.001, "Daily total should be sum of all CO2e values");
    }

    @Test
    @DisplayName("getDailyTotal only counts the requested date, not other dates")
    void testGetDailyTotal_doesNotCountOtherDates() {
        dao.addActivity(USER_ID, "transport", "car", 10, 2.1, DATE);
        dao.addActivity(USER_ID, "transport", "car", 10, 2.1, OTHER_DATE);

        double total = dao.getDailyTotal(USER_ID, DATE);
        assertEquals(2.1, total, 0.001, "Daily total should only count the specified date");
    }

    // ── getCategoryTotal ─────────────────────────────────────────────────────

    @Test
    @DisplayName("getCategoryTotal returns 0.0 when no activities in that category")
    void testGetCategoryTotal_empty() {
        double total = dao.getCategoryTotal(USER_ID, DATE, "food");
        assertEquals(0.0, total, 0.001, "Category total should be 0.0 when nothing is logged");
    }

    @Test
    @DisplayName("getCategoryTotal only sums the requested category")
    void testGetCategoryTotal_correctCategory() {
        dao.addActivity(USER_ID, "transport", "car",  10, 2.1, DATE);
        dao.addActivity(USER_ID, "food",      "beef",  2, 10.0, DATE);
        dao.addActivity(USER_ID, "energy",    "gas",   5, 1.0,  DATE);

        assertEquals(2.1,  dao.getCategoryTotal(USER_ID, DATE, "transport"), 0.001);
        assertEquals(10.0, dao.getCategoryTotal(USER_ID, DATE, "food"),      0.001);
        assertEquals(1.0,  dao.getCategoryTotal(USER_ID, DATE, "energy"),    0.001);
    }

    // ── deleteActivity ───────────────────────────────────────────────────────

    @Test
    @DisplayName("deleteActivity removes the row and returns true")
    void testDeleteActivity_success() {
        dao.addActivity(USER_ID, "transport", "car", 10, 2.1, DATE);
        List<Activity> before = dao.listActivities(USER_ID, DATE);
        assertEquals(1, before.size(), "Should have 1 activity before delete");

        boolean deleted = dao.deleteActivity(before.get(0).id());
        assertTrue(deleted, "deleteActivity should return true");

        List<Activity> after = dao.listActivities(USER_ID, DATE);
        assertEquals(0, after.size(), "List should be empty after delete");
    }

    @Test
    @DisplayName("deleteActivity returns false for a non-existent ID")
    void testDeleteActivity_nonExistentId() {
        boolean result = dao.deleteActivity(999999);
        assertFalse(result, "deleteActivity should return false when the ID does not exist");
    }

    // ── listActivities ───────────────────────────────────────────────────────

    @Test
    @DisplayName("listActivities returns empty list when no activities for that date")
    void testListActivities_empty() {
        List<Activity> list = dao.listActivities(USER_ID, DATE);
        assertNotNull(list, "listActivities should never return null");
        assertTrue(list.isEmpty(), "List should be empty when nothing is logged");
    }

    @Test
    @DisplayName("listActivities returns activities in newest-first order")
    void testListActivities_order() {
        dao.addActivity(USER_ID, "transport", "car",  1, 0.21, DATE);
        dao.addActivity(USER_ID, "food",      "beef", 1, 5.00, DATE);

        List<Activity> list = dao.listActivities(USER_ID, DATE);
        assertEquals(2, list.size());
        // Newest first (ORDER BY id DESC)
        assertEquals("beef", list.get(0).subtype(),
                "Most recently inserted activity should appear first");
    }
}
