package dao;

import model.Activity;
import util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Purpose:
 * Provides persistence operations for `Activities` in SQLite.
 *
 * Parameters:
 * N/A
 *
 * Returns:
 * N/A
 *
 * Description:
 * - Inserts new activity records for a user.
 * - Computes daily totals and category totals for dashboard insights.
 * - Lists activities for the selected date to populate the UI table.
 *
 * Data flow:
 * DashboardController → ActivityDAO → SQLite `Activities` table → returned totals/list → UI labels/table.
 */
public class ActivityDAO {

    /**
     * Purpose:
     * Inserts a new activity record.
     *
     * Parameters:
     * - userId: Logged-in user identifier (FK to Users table).
     * - category: Main category (transport/food/energy).
     * - subtype: Selected subtype (e.g., car, beef).
     * - value: User-entered quantity.
     * - co2e: Calculated CO2e for the activity.
     * - date: ISO date string for the activity.
     *
     * Returns:
     * - boolean: true if insert succeeded; false otherwise.
     *
     * Description:
     * Called when the user clicks "Add" on the dashboard after validation and CO2 calculation.
     */
    public boolean addActivity(int userId, String category, String subtype,
                               double value, double co2e, String date) {

        String sql = "INSERT INTO Activities (user_id, category, subtype, value, co2e, date) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            pstmt.setString(2, category);
            pstmt.setString(3, subtype);
            pstmt.setDouble(4, value);
            pstmt.setDouble(5, co2e);
            pstmt.setString(6, date);

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    /**
     * Purpose:
     * Computes the user's daily total CO2e for a specific date.
     *
     * Parameters:
     * - userId: Logged-in user identifier.
     * - date: ISO date string.
     *
     * Returns:
     * - double: Sum of `co2e` for that date; 0.0 if none found or on error.
     *
     * Description:
     * Used by the dashboard to display the daily total and to support "over limit" checks.
     */
    public double getDailyTotal(int userId, String date) {
        String sql = "SELECT COALESCE(SUM(co2e), 0) FROM Activities WHERE user_id = ? AND date = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            pstmt.setString(2, date);

            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next() ? rs.getDouble(1) : 0.0;
            }
        } catch (SQLException e) {
            return 0.0;
        }
    }

    /**
     * Purpose:
     * Computes CO2e total for a single category on a specific date.
     *
     * Parameters:
     * - userId: Logged-in user identifier.
     * - date: ISO date string.
     * - category: Category name used in the Activities table.
     *
     * Returns:
     * - double: Sum of `co2e` for the category; 0.0 if none or on error.
     *
     * Description:
     * Supports insights such as highest contributing category and category breakdowns.
     */
    public double getCategoryTotal(int userId, String date, String category) {
        String sql = "SELECT COALESCE(SUM(co2e), 0) FROM Activities WHERE user_id = ? AND date = ? AND category = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            pstmt.setString(2, date);
            pstmt.setString(3, category);

            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next() ? rs.getDouble(1) : 0.0;
            }
        } catch (SQLException e) {
            return 0.0;
        }
    }

    /**
     * Purpose:
     * Deletes a specific activity record by its ID.
     *
     * Parameters:
     * - activityId: The primary key of the activity row to delete.
     *
     * Returns:
     * - boolean: true if the row was deleted; false if not found or on error.
     *
     * Description:
     * Called from DashboardController when the user selects a row
     * in the activity table and clicks the Delete button.
     */
    public boolean deleteActivity(int activityId) {
        String sql = "DELETE FROM Activities WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, activityId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    /**
     * Purpose:
     * Lists all activities for a given user and date.
     *
     * Parameters:
     * - userId: Logged-in user identifier.
     * - date: ISO date string.
     *
     * Returns:
     * - List<Activity>: Activities ordered from newest to oldest.
     *
     * Description:
     * Used to populate the dashboard table view for the selected date.
     */
    public List<Activity> listActivities(int userId, String date) {
        String sql = """
                SELECT id, user_id, category, subtype, value, co2e, date
                FROM Activities
                WHERE user_id = ? AND date = ?
                ORDER BY id DESC
                """;

        List<Activity> activities = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, date);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    activities.add(new Activity(
                            rs.getInt("id"),
                            rs.getInt("user_id"),
                            rs.getString("category"),
                            rs.getString("subtype"),
                            rs.getDouble("value"),
                            rs.getDouble("co2e"),
                            rs.getString("date")
                    ));
                }
            }
        } catch (SQLException ignored) {
        }
        return activities;
    }
}
