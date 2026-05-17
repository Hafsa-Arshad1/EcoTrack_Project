package util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Purpose:
 * Provides password hashing utilities for user authentication.
 *
 * Parameters:
 * N/A
 *
 * Returns:
 * N/A
 *
 * Description:
 * - Uses SHA-256 hashing to store password hashes in the database instead of plaintext.
 * - Used by `dao.UserDAO` during registration and authentication.
 */
public final class PasswordUtil {
    private PasswordUtil() {}

    /**
     * Purpose:
     * Computes a SHA-256 hash of an input string and returns it as lowercase hex.
     *
     * Parameters:
     * - input: Plaintext string (e.g., user-entered password).
     *
     * Returns:
     * - String: SHA-256 hash represented as a hexadecimal string.
     *
     * Description:
     * - Encodes using UTF-8 for deterministic hashing across platforms.
     * - Throws IllegalStateException if SHA-256 is unavailable (highly unlikely on modern JREs).
     */
    public static String sha256Hex(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(hash.length * 2);
            for (byte b : hash) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 not supported", e);
        }
    }
}
