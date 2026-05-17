package app;

import dao.ActivityDAO;
import service.CO2Calculator;
import service.InsightService;
import util.DatabaseInitializer;

/**
 * Purpose:
 * Lightweight console-based demonstration of core non-UI functionality.
 *
 * Parameters:
 * N/A
 *
 * Returns:
 * N/A
 *
 * Description:
 * - Initializes schema, inserts an example activity, and prints totals/insights.
 * - Useful for quickly validating DAO + service logic without launching JavaFX.
 *
 * Design implementation mapping:
 * - Uses the same DAO and service layers as the JavaFX controllers.
 */
public class ConsoleDemo {
    /**
     * Purpose:
     * Runs a basic command-line demo of database + business logic.
     *
     * Parameters:
     * - args: Command-line arguments (unused).
     *
     * Returns:
     * - void
     *
     * Description:
     * Demonstrates end-to-end flow: schema init → compute CO2 → insert → query totals → insights.
     */
    public static void main(String[] args) {
        DatabaseInitializer.ensureSchema();

        ActivityDAO dao = new ActivityDAO();
        InsightService insight = new InsightService(dao);

        // Sample values for demonstration/testing.
        int userId = 1;
        String date = "2026-05-03";

        String category = "transport";
        String subtype = "car";
        double value = 10;

        double co2 = CO2Calculator.calculateCO2(category, subtype, value);
        System.out.println("Calculated CO2: " + co2);

        dao.addActivity(userId, category, subtype, value, co2, date);

        double total = dao.getDailyTotal(userId, date);
        System.out.println("\nToday's CO2: " + total);

        System.out.println("\n--- CATEGORY BREAKDOWN ---");
        System.out.println("Transport: " + dao.getCategoryTotal(userId, date, "transport"));
        System.out.println("Food: " + dao.getCategoryTotal(userId, date, "food"));
        System.out.println("Energy: " + dao.getCategoryTotal(userId, date, "energy"));

        System.out.println("\n--- INSIGHTS ---");
        System.out.println("Highest Category: " + insight.getHighestCategory(userId, date));
        System.out.println("Over Limit (>5kg): " + insight.isOverLimit(userId, date));
        System.out.println("Tip: " + insight.getTip(userId, date));
    }
}
