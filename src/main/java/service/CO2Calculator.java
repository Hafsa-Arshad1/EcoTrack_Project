package service;

import java.util.Locale;
import java.util.Map;

/**
 * Purpose:
 * Provides deterministic CO2e calculations using fixed emission factors.
 *
 * Parameters:
 * N/A
 *
 * Returns:
 * N/A
 *
 * Description:
 * - Encapsulates emission factors in a single location to keep controllers/DAOs free of business rules.
 * - Calculation is a simple factor lookup (category + subtype) followed by multiplication.
 * - Designed for fast, real-time UI preview updates (e.g., Dashboard CO2 preview label).
 */
public class CO2Calculator {

    /**
     * Purpose:
     * Lookup table for emission factors.
     *
     * Parameters:
     * N/A
     *
     * Returns:
     * N/A
     *
     * Description:
     * Key format is `category:subtype` (lowercase). Values represent kg CO2e per unit of `value`.
     */
    private static final Map<String, Double> FACTORS = Map.ofEntries(
            Map.entry("transport:car", 0.21),
            Map.entry("transport:bus", 0.10),
            Map.entry("transport:bike", 0.05),
            Map.entry("energy:electricity", 0.50),
            Map.entry("energy:gas", 0.20),
            Map.entry("food:beef", 5.00),
            Map.entry("food:chicken", 2.00),
            Map.entry("food:vegetarian", 1.00)
    );

    /**
     * Purpose:
     * Computes CO2e based on a category/subtype emission factor.
     *
     * Parameters:
     * - category: High-level activity type (e.g., transport/food/energy).
     * - subtype: Specific activity subtype (e.g., car/bus/beef/electricity).
     * - value: Quantity entered by the user (e.g., km, servings, kWh).
     *
     * Returns:
     * - double: Calculated CO2e estimate in kg.
     *
     * Description:
     * - Normalizes keys using `Locale.ROOT` for predictable case conversion.
     * - If category/subtype is null or unknown, returns `0.0` (safe fallback).
     */
    public static double calculateCO2(String category, String subtype, double value) {
        if (category == null || subtype == null) return 0.0;
        String key = category.toLowerCase(Locale.ROOT) + ":" + subtype.toLowerCase(Locale.ROOT);
        double factor = FACTORS.getOrDefault(key, 0.0);
        return value * factor;
    }
}
