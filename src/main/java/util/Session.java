package util;

/**
 * Purpose:
 * Stores the currently logged-in user's session information for the running application.
 *
 * Parameters:
 * N/A
 *
 * Returns:
 * N/A
 *
 * Description:
 * - Acts as an in-memory session store for JavaFX controllers.
 * - Populated on successful login and cleared on logout.
 *
 * Important variables:
 * - userId: Primary key from the `Users` table.
 * - username: Display name shown in the dashboard.
 * - role: Authorization role (e.g., User/Admin) for future expansion.
 */
public final class Session {
    private static Integer userId;
    private static String username;
    private static String role;

    private Session() {}

    /**
     * Purpose:
     * Sets the active session values after successful authentication.
     *
     * Parameters:
     * - userId: User identifier.
     * - username: Username to display in UI.
     * - role: User role label.
     *
     * Returns:
     * - void
     *
     * Description:
     * Called by `LoginController` after a user is authenticated.
     */
    public static void set(int userId, String username, String role) {
        Session.userId = userId;
        Session.username = username;
        Session.role = role;
    }

    /**
     * Purpose:
     * Clears the active session (logout behavior).
     *
     * Parameters:
     * - None
     *
     * Returns:
     * - void
     *
     * Description:
     * Called by controllers when the user logs out or when the app needs to reset state.
     */
    public static void clear() {
        userId = null;
        username = null;
        role = null;
    }

    /**
     * Purpose:
     * Enforces that a user is logged in before performing user-specific operations.
     *
     * Parameters:
     * - None
     *
     * Returns:
     * - int: Current logged-in user's id.
     *
     * Description:
     * - Throws IllegalStateException when no user is set.
     * - Used by DAOs/controllers that require a valid user context.
     */
    public static int requireUserId() {
        if (userId == null) throw new IllegalStateException("No user in session");
        return userId;
    }

    /**
     * Purpose:
     * Returns the currently logged-in username (may be null if not logged in).
     *
     * Parameters:
     * - None
     *
     * Returns:
     * - String: Username or null.
     *
     * Description:
     * Used for UI display (e.g., welcome message).
     */
    public static String getUsername() {
        return username;
    }

    /**
     * Purpose:
     * Returns the current role (may be null if not logged in).
     *
     * Parameters:
     * - None
     *
     * Returns:
     * - String: Role label or null.
     *
     * Description:
     * Present for authorization/feature expansion; currently used for basic session storage.
     */
    public static String getRole() {
        return role;
    }
}
