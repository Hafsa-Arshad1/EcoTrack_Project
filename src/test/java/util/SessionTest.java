package util;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for Session.
 *
 * Because Session uses static fields, each test clears the session
 * in an @AfterEach so tests don't affect each other.
 */
@DisplayName("Session Tests")
class SessionTest {

    @AfterEach
    void tearDown() {
        Session.clear();
    }

    @Test
    @DisplayName("set() stores values that can be retrieved immediately")
    void testSetAndGet() {
        Session.set(42, "hafsa", "User");
        assertEquals(42,      Session.requireUserId(), "userId should match what was set");
        assertEquals("hafsa", Session.getUsername(),   "username should match what was set");
        assertEquals("User",  Session.getRole(),       "role should match what was set");
    }

    @Test
    @DisplayName("clear() resets all session fields to null")
    void testClear() {
        Session.set(1, "admin", "Admin");
        Session.clear();

        assertNull(Session.getUsername(), "username should be null after clear");
        assertNull(Session.getRole(),     "role should be null after clear");
    }

    @Test
    @DisplayName("requireUserId() throws when no user is in session")
    void testRequireUserId_throwsWhenNotSet() {
        assertThrows(IllegalStateException.class,
                Session::requireUserId,
                "requireUserId should throw when session is empty");
    }

    @Test
    @DisplayName("requireUserId() returns the correct ID after set()")
    void testRequireUserId_returnsId() {
        Session.set(7, "murtaza", "User");
        assertEquals(7, Session.requireUserId(), "requireUserId should return the set userId");
    }

    @Test
    @DisplayName("getUsername() returns null when session has been cleared")
    void testGetUsername_afterClear() {
        Session.set(1, "admin", "Admin");
        Session.clear();
        assertNull(Session.getUsername(), "getUsername should return null after clear");
    }
}
