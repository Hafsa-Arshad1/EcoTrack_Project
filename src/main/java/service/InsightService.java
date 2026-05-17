package service;

import dao.ActivityDAO;

/**
 * Purpose:
 * Generates simple daily insights and recommendations from stored activity data.
 *
 * Parameters:
 * - dao: Data-access dependency used to fetch totals from SQLite.
 *
 * Returns:
 * N/A
 *
 * Description:
 * - Computes which category contributes the most CO2e for the selected day.
 * - Checks whether the user's daily total exceeds a defined threshold.
 * - Produces a user-facing tip aligned with the highest category.
 *
 * Design implementation mapping:
 * - Called from `controller/DashboardController` to populate "Highest Category" and "Tip" labels.
 */
public class InsightService {

    private final ActivityDAO dao;

    /**
     * Purpose:
     * Daily threshold for "over limit" insight.
     *
     * Parameters:
     * N/A
     *
     * Returns:
     * N/A
     *
     * Description:
     * Value is expressed in kg CO2e for a single day.
     */
    private static final double LIMIT = 5.0;

    /**
     * Purpose:
     * Constructs the service with an ActivityDAO dependency.
     *
     * Parameters:
     * - dao: DAO used to compute category and daily totals.
     *
     * Returns:
     * N/A
     *
     * Description:
     * The DAO is injected to keep the service testable and to avoid controllers directly querying DB totals.
     */
    public InsightService(ActivityDAO dao) {
        this.dao = dao;
    }

    /**
     * Purpose:
     * Determines which activity category contributes the most CO2e on a given day.
     *
     * Parameters:
     * - userId: Logged-in user identifier.
     * - date: ISO date string (e.g., "2026-05-15").
     *
     * Returns:
     * - String: One of "transport", "food", or "energy".
     *
     * Description:
     * Compares totals across fixed categories and returns the highest.
     */
    public String getHighestCategory(int userId, String date) {
        double transport = dao.getCategoryTotal(userId, date, "transport");
        double food = dao.getCategoryTotal(userId, date, "food");
        double energy = dao.getCategoryTotal(userId, date, "energy");

        if (transport >= food && transport >= energy) return "transport";
        if (food >= transport && food >= energy) return "food";
        return "energy";
    }

    /**
     * Purpose:
     * Checks whether a user's daily total CO2e exceeds the configured limit.
     *
     * Parameters:
     * - userId: Logged-in user identifier.
     * - date: ISO date string for which totals are evaluated.
     *
     * Returns:
     * - boolean: true if daily total > limit; otherwise false.
     *
     * Description:
     * Used by the UI to communicate if the user is above the suggested daily threshold.
     */
    public boolean isOverLimit(int userId, String date) {
        return dao.getDailyTotal(userId, date) > LIMIT;
    }

    /**
     * Purpose:
     * Provides a recommendation based on the user's highest contributing category.
     *
     * Parameters:
     * - userId: Logged-in user identifier.
     * - date: ISO date string.
     *
     * Returns:
     * - String: A user-facing tip message.
     *
     * Description:
     * Maps the dominant category to a practical recommendation shown in the dashboard.
     */
    public String getTip(int userId, String date) {
        return switch (getHighestCategory(userId, date)) {
            case "transport" -> "Use public transport or bike instead of car.";
            case "food" -> "Reduce beef consumption and choose plant-based meals.";
            case "energy" -> "Turn off unused lights and save electricity.";
            default -> "Keep maintaining a low-carbon lifestyle!";
        };
    }
}
