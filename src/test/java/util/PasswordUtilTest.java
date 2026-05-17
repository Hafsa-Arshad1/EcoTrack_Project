package util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for PasswordUtil.
 *
 * Verifies that SHA-256 hashing produces consistent, correct results
 * and that the utility handles edge cases safely.
 */
@DisplayName("PasswordUtil Tests")
class PasswordUtilTest {

    @Test
    @DisplayName("SHA-256 hash of 'admin' should match known value")
    void testAdminHash() {
        // Known SHA-256 of "admin"
        String expected = "8c6976e5b5410415bde908bd4dee15dfb167a9c873fc4bb8a81f6f2ab448a918";
        assertEquals(expected, PasswordUtil.sha256Hex("admin"),
                "Hash of 'admin' should match the pre-computed SHA-256 value");
    }

    @Test
    @DisplayName("Same input always produces the same hash")
    void testDeterministic() {
        String h1 = PasswordUtil.sha256Hex("mypassword");
        String h2 = PasswordUtil.sha256Hex("mypassword");
        assertEquals(h1, h2, "Hashing the same input twice should give the same result");
    }

    @Test
    @DisplayName("Different passwords produce different hashes")
    void testDifferentPasswordsDifferentHashes() {
        String h1 = PasswordUtil.sha256Hex("password1");
        String h2 = PasswordUtil.sha256Hex("password2");
        assertNotEquals(h1, h2, "Two different passwords should never produce the same hash");
    }

    @Test
    @DisplayName("Hash output is always a 64-character hex string")
    void testHashLength() {
        String hash = PasswordUtil.sha256Hex("test");
        assertEquals(64, hash.length(),
                "SHA-256 always produces a 64-character hexadecimal string");
    }

    @Test
    @DisplayName("Empty string input should not throw and should return a valid hash")
    void testEmptyInput() {
        assertDoesNotThrow(() -> {
            String hash = PasswordUtil.sha256Hex("");
            assertNotNull(hash);
            assertEquals(64, hash.length());
        }, "Hashing an empty string should not throw an exception");
    }
}
