package controller;

import dao.UserDAO;
import model.User;

/**
 * Controller for authentication operations.
 */
public class AuthController {
    private final UserDAO userDAO = new UserDAO();

    /**
     * Attempts to log in a user.
     * @return User object on success, null on failure.
     */
    public User login(String username, String password) {
        if (username == null || username.trim().isEmpty() || password == null || password.trim().isEmpty()) {
            return null;
        }
        return userDAO.authenticate(username.trim(), password);
    }

    /**
     * Registers a new user.
     * @return true on success, false if username exists or validation fails.
     */
    public boolean register(String username, String password, String fullName, String email, String phone) {
        // Input validation
        if (username == null || username.trim().length() < 3) return false;
        if (password == null || password.length() < 6) return false;
        if (fullName == null || fullName.trim().isEmpty()) return false;
        if (email == null || !email.contains("@")) return false;

        if (userDAO.usernameExists(username.trim())) return false;

        User user = new User(username.trim(), password, fullName.trim(), email.trim(), phone, "USER");
        return userDAO.register(user);
    }
}
