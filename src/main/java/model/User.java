package model;

/**
 * Purpose:
 * Represents an authenticated user in the application domain model.
 *
 * Parameters:
 * - id: Database primary key from `Users` table.
 * - username: Unique username.
 * - role: User role label (e.g., User/Admin).
 *
 * Returns:
 * N/A
 *
 * Description:
 * Used by `UserDAO` to return typed authentication results to controllers.
 */
public record User(int id, String username, String role) {}
