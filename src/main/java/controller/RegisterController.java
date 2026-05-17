package controller;

import dao.UserDAO;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Purpose:
 * Handles user registration UI events and navigation.
 *
 * Parameters:
 * N/A
 *
 * Returns:
 * N/A
 *
 * Description:
 * - Validates username/password/confirmation fields.
 * - Delegates user creation to `UserDAO`.
 * - Displays success/error messages without leaving the screen.
 * - Provides navigation back to the login screen.
 *
 * Design implementation mapping:
 * - View: `ui/Register.fxml`
 * - Controller: this class
 * - DAO: `dao.UserDAO` (writes into `Users` table)
 */
public class RegisterController {

    @FXML
    private AnchorPane rootPane;

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private PasswordField confirmPasswordField;

    @FXML
    private Label messageLabel;

    private final UserDAO dao = new UserDAO();

    @FXML
    /**
     * Purpose:
     * Processes the register button action.
     *
     * Parameters:
     * - None (uses bound UI fields)
     *
     * Returns:
     * - void
     *
     * Description:
     * - Validates required fields and password confirmation.
     * - Inserts the new user via DAO with role "User".
     * - Shows a success message when the account is created.
     *
     * Validation logic:
     * - Username and password must be non-blank.
     * - Password and confirm password must match.
     *
     * Error handling:
     * - DAO returns false on failure (e.g., duplicate username); UI displays a friendly message.
     */
    public void handleRegister() {
        String username = usernameField.getText() == null ? "" : usernameField.getText().trim();
        String password = passwordField.getText() == null ? "" : passwordField.getText();
        String confirm = confirmPasswordField.getText() == null ? "" : confirmPasswordField.getText();

        // Validation: enforce minimum required fields.
        if (username.isBlank() || password.isBlank()) {
            messageLabel.setText("Username and password are required.");
            return;
        }
        // Validation: prevent accidental account creation with unintended password.
        if (!password.equals(confirm)) {
            messageLabel.setText("Passwords do not match.");
            return;
        }

        boolean ok = dao.registerUser(username, password, "User");
        if (ok) {
            messageLabel.setText("Account created. You can login now.");
        } else {
            messageLabel.setText("Registration failed. Try a different username.");
        }
    }

    @FXML
    /**
     * Purpose:
     * Navigates from registration screen back to the login screen.
     *
     * Parameters:
     * - None
     *
     * Returns:
     * - void
     *
     * Description:
     * Loads `Login.fxml` and swaps the current scene root.
     */
    public void goToLogin() throws IOException {
        Stage stage = (Stage) rootPane.getScene().getWindow();
        Parent root = FXMLLoader.load(getClass().getResource("/ui/Login.fxml"));
        stage.getScene().setRoot(root);
    }
}
