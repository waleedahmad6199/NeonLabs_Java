package com.NeonLabs.UI;

/**
 * In-memory demo user session helper.
 *
 * <p>
 * Purpose: - Provide a tiny, application-wide session for the demo so UI panels
 * can verify authentication state and show simple flows (login, register,
 * logout).
 *
 * <p>
 * Design notes & warnings: - This class intentionally uses static fields and
 * simple credential checks for demo purposes only. Do NOT use this approach in
 * a production system: it lacks persistence, security, multi-user support, and
 * proper password handling. - TODO: Replace with an injectable authentication
 * service that performs secure credential verification and token/session
 * management.
 */
public final class UserSession {

    private static String username;
    private static String email;
    // Map to store registered users (username -> password for demo only)
    private static final java.util.Map<String, String> registeredUsers = new java.util.HashMap<>();

    private UserSession() {
        // utility class - prevent instantiation
    }

    /**
     * Validates credentials and sets session information on success.
     *
     * <p>
     * Note: This implementation checks against registered users and sets static
     * session state. It exists solely for demo flows where a real auth backend
     * is out-of-scope.
     *
     * @param user username or email to validate
     * @param pass plaintext password (used only for demo validation)
     * @return {@code true} if credentials are considered valid
     */
    public static boolean checkCredentials(String user, String pass) {
        // Check if user exists in registered users
        if (registeredUsers.containsKey(user) && registeredUsers.get(user).equals(pass)) {
            username = user;
            email = user + "@neonlabs.com"; // Simple email generation for demo
            return true;
        }
        // Also allow hard-coded admin account for demo purposes
        if ("admin".equals(user) && "admin123".equals(pass)) {
            username = user;
            email = "admin@test.com";
            return true;
        }
        return false;
    }

    /**
     * Registers a user into the demo session.
     *
     * <p>
     * Why this exists: provides a visible registration flow for the demo and
     * stores the user in a simple map so they can later log in. In production
     * this would create a persistent account with hashed passwords and
     * server-side validation.
     *
     * @param user username
     * @param mail email address
     * @param pass plaintext password (DO NOT store raw passwords in production)
     */
    public static void registerUser(String user, String mail, String pass) {
        // Store the user credentials in the demo map
        registeredUsers.put(user, pass);
        // Also set the current session
        username = user;
        email = mail;
    }

    public static boolean isLoggedIn() {
        return username != null;
    }

    public static void logout() {
        username = null;
        email = null;
    }

    public static String getUsername() {
        return username;
    }

    public static String getEmail() {
        return email;
    }
}
