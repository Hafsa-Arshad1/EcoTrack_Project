package model;

/**
 * Purpose:
 * Represents a single tracked activity entry with its calculated CO2e footprint.
 *
 * Parameters:
 * - id: Database primary key from `Activities` table.
 * - userId: Foreign key referencing `Users.id`.
 * - category: Main category (transport/food/energy).
 * - subtype: Specific subtype (e.g., car, beef, electricity).
 * - value: User-entered quantity.
 * - co2e: Calculated CO2e estimate for this activity.
 * - date: ISO date string (YYYY-MM-DD).
 *
 * Returns:
 * N/A
 *
 * Description:
 * Used by `ActivityDAO.listActivities(...)` to populate the dashboard table.
 */
public record Activity(
        int id,
        int userId,
        String category,
        String subtype,
        double value,
        double co2e,
        String date
) {}
