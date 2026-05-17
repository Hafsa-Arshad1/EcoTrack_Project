package app;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.stage.Stage;
import util.DatabaseInitializer;

import java.net.URL;
import java.util.Objects;

/**
 * Purpose:
 * Entry point for the EcoTrack JavaFX application.
 *
 * Parameters:
 * N/A
 *
 * Returns:
 * N/A
 *
 * Description:
 * - Initializes required infrastructure (SQLite schema) on startup.
 * - Loads the initial UI (Login screen) from FXML and displays it in the primary stage.
 * - Acts as the bridge between the application's design (FXML views + MVC layers) and runtime execution.
 *
 * Design implementation mapping:
 * - UI Layer: `src/main/resources/ui/*.fxml` (JavaFX views)
 * - Controller Layer: `src/main/java/controller/*Controller.java` (event handling + UI logic)
 * - Service Layer: `src/main/java/service/*` (business rules and computations)
 * - DAO Layer: `src/main/java/dao/*` (data access to SQLite)
 * - Utility Layer: `src/main/java/util/*` (session, DB connection, hashing, DB initialization)
 */
public class EcoTrackApp extends Application {

    @Override
    /**
     * Purpose:
     * Bootstraps the JavaFX UI and shows the first screen.
     *
     * Parameters:
     * - stage: Primary application window provided by the JavaFX runtime.
     *
     * Returns:
     * - void
     *
     * Description:
     * - Ensures the database schema exists before any DAO operations occur.
     * - Loads `Login.fxml` and attaches it to the stage as the initial scene.
     * - Applies basic window constraints to match the intended UI layout.
     *
     * Error handling:
     * - Displays a user-friendly error dialog and exits if startup fails
     *   (e.g., database initialization or missing FXML resource).
     */
    public void start(Stage stage) {
        try {
            // Data flow: UI needs DAO access; DAOs require schema and a working SQLite connection.
            DatabaseInitializer.ensureSchema();

            // Validation: Ensure the FXML resource exists at runtime; fail fast with a clear message.
            URL loginFxml = Objects.requireNonNull(
                    getClass().getResource("/ui/Login.fxml"),
                    "Missing resource: /ui/Login.fxml"
            );

            FXMLLoader loader = new FXMLLoader(loginFxml);
            Scene scene = new Scene(loader.load());

            stage.setTitle("EcoTrack");
            stage.setScene(scene);

            // UI constraint: minimum dimensions prevent layout breakage in the dashboard views.
            stage.setMinWidth(1100);
            stage.setMinHeight(650);

            stage.show();
        } catch (Exception e) {
            showFatalErrorAndExit("EcoTrack failed to start.", e);
        }
    }

    /**
     * Purpose:
     * Application launch entry point for the JVM.
     *
     * Parameters:
     * - args: Command-line arguments (unused by default).
     *
     * Returns:
     * - void
     *
     * Description:
     * Delegates to JavaFX `launch(...)`, which eventually invokes `start(Stage)`.
     */
    public static void main(String[] args) {
        launch(args);
    }

    /**
     * Purpose:
     * Centralized fatal startup error reporting.
     *
     * Parameters:
     * - header: Short user-facing error title.
     * - error: The underlying exception that caused startup to fail.
     *
     * Returns:
     * - void
     *
     * Description:
     * - Shows a modal alert with a concise message.
     * - Terminates the JavaFX platform to avoid leaving the app in a partially initialized state.
     */
    private static void showFatalErrorAndExit(String header, Exception error) {
        try {
            Alert alert = new Alert(AlertType.ERROR);
            alert.setTitle("Startup Error");
            alert.setHeaderText(header);
            alert.setContentText(error == null ? "Unknown error." : String.valueOf(error.getMessage()));
            alert.showAndWait();
        } finally {
            Platform.exit();
        }
    }
}
