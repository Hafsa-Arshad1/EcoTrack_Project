package service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for CO2Calculator.
 *
 * These tests verify that the emission factor lookup and multiplication
 * work correctly for every supported category/subtype combination,
 * and that unknown or null inputs safely return 0.0.
 *
 * To run in IntelliJ IDEA:
 *   Right-click this file → Run 'CO2CalculatorTest'
 *
 * To run from the command line (Maven):
 *   mvn test
 */
@DisplayName("CO2Calculator Tests")
class CO2CalculatorTest {

    // ── Transport ────────────────────────────────────────────────────────────

    @Test
    @DisplayName("TC-07a: transport/car — 10 km should return 2.1 kg CO2e")
    void testTransportCar() {
        double result = CO2Calculator.calculateCO2("transport", "car", 10);
        assertEquals(2.1, result, 0.001,
                "10 km by car x 0.21 factor should equal 2.1");
    }

    @Test
    @DisplayName("TC-07b: transport/bus — 10 km should return 1.0 kg CO2e")
    void testTransportBus() {
        double result = CO2Calculator.calculateCO2("transport", "bus", 10);
        assertEquals(1.0, result, 0.001,
                "10 km by bus x 0.10 factor should equal 1.0");
    }

    @Test
    @DisplayName("TC-07c: transport/bike — 10 km should return 0.5 kg CO2e")
    void testTransportBike() {
        double result = CO2Calculator.calculateCO2("transport", "bike", 10);
        assertEquals(0.5, result, 0.001,
                "10 km by bike x 0.05 factor should equal 0.5");
    }

    // ── Energy ───────────────────────────────────────────────────────────────

    @Test
    @DisplayName("TC-07d: energy/electricity — 10 units should return 5.0 kg CO2e")
    void testEnergyElectricity() {
        double result = CO2Calculator.calculateCO2("energy", "electricity", 10);
        assertEquals(5.0, result, 0.001,
                "10 units x 0.50 factor should equal 5.0");
    }

    @Test
    @DisplayName("TC-07e: energy/gas — 10 units should return 2.0 kg CO2e")
    void testEnergyGas() {
        double result = CO2Calculator.calculateCO2("energy", "gas", 10);
        assertEquals(2.0, result, 0.001,
                "10 units x 0.20 factor should equal 2.0");
    }

    // ── Food ─────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("TC-07f: food/beef — 2 servings should return 10.0 kg CO2e")
    void testFoodBeef() {
        double result = CO2Calculator.calculateCO2("food", "beef", 2);
        assertEquals(10.0, result, 0.001,
                "2 servings x 5.0 factor should equal 10.0");
    }

    @Test
    @DisplayName("TC-07g: food/chicken — 3 servings should return 6.0 kg CO2e")
    void testFoodChicken() {
        double result = CO2Calculator.calculateCO2("food", "chicken", 3);
        assertEquals(6.0, result, 0.001,
                "3 servings x 2.0 factor should equal 6.0");
    }

    @Test
    @DisplayName("TC-07h: food/vegetarian — 4 servings should return 4.0 kg CO2e")
    void testFoodVegetarian() {
        double result = CO2Calculator.calculateCO2("food", "vegetarian", 4);
        assertEquals(4.0, result, 0.001,
                "4 servings x 1.0 factor should equal 4.0");
    }

    // ── Fallback / Edge Cases ────────────────────────────────────────────────

    @Test
    @DisplayName("TC-08: unknown category and subtype should return 0.0")
    void testUnknownCategoryReturnsZero() {
        double result = CO2Calculator.calculateCO2("x", "y", 10);
        assertEquals(0.0, result, 0.001,
                "Unknown category/subtype should fall back to 0.0");
    }

    @Test
    @DisplayName("TC-11: value of zero should always return 0.0 regardless of category")
    void testZeroValueReturnsZero() {
        assertEquals(0.0, CO2Calculator.calculateCO2("transport", "car", 0), 0.001,
                "Zero value should always produce 0.0 CO2e");
    }

    @Test
    @DisplayName("Null category should return 0.0 safely")
    void testNullCategoryReturnsZero() {
        double result = CO2Calculator.calculateCO2(null, "car", 10);
        assertEquals(0.0, result, 0.001,
                "Null category should return 0.0 without throwing");
    }

    @Test
    @DisplayName("Null subtype should return 0.0 safely")
    void testNullSubtypeReturnsZero() {
        double result = CO2Calculator.calculateCO2("transport", null, 10);
        assertEquals(0.0, result, 0.001,
                "Null subtype should return 0.0 without throwing");
    }

    @Test
    @DisplayName("Category matching should be case-insensitive")
    void testCaseInsensitiveInput() {
        double result = CO2Calculator.calculateCO2("TRANSPORT", "CAR", 10);
        assertEquals(2.1, result, 0.001,
                "Uppercase category and subtype should still match correctly");
    }
}
