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
import model.User;
import util.Session;

import java.io.IOException;

/**
 * Purpose:
 * Handles login screen UI events and navigation.
 *
 * Parameters:
 * N/A
 *
 * Returns:
 * N/A
 *
 * Description:
 * - Validates login form input.
 * - Delegates authentication to `UserDAO`.
 * - On success, initializes the in-memory `Session` and navigates to the dashboard.
 *
 * Design implementation mapping:
 * - View: `ui/Login.fxml`
 * - Controller: this class (JavaFX @FXML handlers)
 * - Model/DAO: `model.User`, `dao.UserDAO`
 * - Session: `util.Session`
 */
public class LoginController {

    @FXML
    private AnchorPane rootPane;

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Label messageLabel;

    private final UserDAO dao = new UserDAO();

    @FXML
    /**
     * Purpose:
     * Processes the login button action.
     *
     * Parameters:
     * - None (uses bound UI fields)
     *
     * Returns:
     * - void
     *
     * Description:
     * - Trims username and checks for blank input.
     * - Calls DAO authentication and branches on success/failure.
     * - On success: sets session and switches to dashboard.
     * - On failure: shows a message without leaving the screen.
     *
     * Validation logic:
     * - Blocks login if username/password are empty/blank.
     *
     * Error handling:
     * - Scene loading errors are caught and reported to the user via `messageLabel`.
     */
    public void handleLogin() {
        String username = usernameField.getText() == null ? "" : usernameField.getText().trim();
        String password = passwordField.getText() == null ? "" : passwordField.getText();

        // Validation: prevent unnecessary DB calls when required fields are missing.
        if (username.isBlank() || password.isBlank()) {
            messageLabel.setText("Enter username and password.");
            return;
        }

        dao.authenticate(username, password).ifPresentOrElse(user -> {
            // Data flow: persist authenticated user context for later DAO calls (dashboard).
            Session.set(user.id(), user.username(), user.role());
            messageLabel.setText("");
            try {
                switchScene("/ui/Dashboard.fxml");
            } catch (IOException e) {
                // Error handling: keep user on the same screen and show a friendly message.
                messageLabel.setText("Failed to open dashboard.");
            }
        }, () -> messageLabel.setText("Invalid username or password."));
    }

    @FXML
    /**
     * Purpose:
     * Navigates from login screen to the registration screen.
     *
     * Parameters:
     * - None
     *
     * Returns:
     * - void
     *
     * Description:
     * Loads `Register.fxml` and replaces the current scene root.
     */
    public void goToRegister() throws IOException {
        switchScene("/ui/Register.fxml");
    }

    /**
     * Purpose:
     * Replaces the scene root with a new FXML view.
     *
     * Parameters:
     * - fxmlPath: Classpath resource path to the FXML (e.g., `/ui/Dashboard.fxml`).
     *
     * Returns:
     * - void
     *
     * Description:
     * - Resolves the current `Stage` via the root pane.
     * - Loads the new view and applies it to the existing scene.
     *
     * Error handling:
     * - Propagates IOException to the caller, which decides how to display errors.
     */
    private void switchScene(String fxmlPath) throws IOException {
        Stage stage = (Stage) rootPane.getScene().getWindow();
        Parent root = FXMLLoader.load(getClass().getResource(fxmlPath));
        stage.getScene().setRoot(root);
    }
}
