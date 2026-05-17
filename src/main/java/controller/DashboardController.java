package controller;

import dao.ActivityDAO;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;
import model.Activity;
import service.CO2Calculator;
import service.InsightService;
import util.Session;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

/**
 * Purpose:
 * Manages the main dashboard UI: activity entry, CO2 preview, totals, and insights.
 *
 * Parameters:
 * N/A
 *
 * Returns:
 * N/A
 *
 * Description:
 * - Initializes UI controls (date/category/subtype/table bindings).
 * - Validates and persists new activities via `ActivityDAO`.
 * - Computes real-time CO2 previews using `CO2Calculator`.
 * - Displays daily totals and insights using `InsightService`.
 *
 * Data flow:
 * UI inputs → validation → CO2 calculation → DAO insert → DAO queries → UI labels/table.
 */
public class DashboardController {

    @FXML
    private AnchorPane rootPane;

    @FXML
    private Label welcomeLabel;

    @FXML
    private DatePicker datePicker;

    @FXML
    private ChoiceBox<String> categoryChoice;

    @FXML
    private ChoiceBox<String> subtypeChoice;

    @FXML
    private TextField valueField;

    @FXML
    private Label co2PreviewLabel;

    @FXML
    private Label totalLabel;

    @FXML
    private Label highestCategoryLabel;

    @FXML
    private Label tipLabel;

    @FXML
    private TableView<Activity> activityTable;

    @FXML
    private TableColumn<Activity, String> colCategory;

    @FXML
    private TableColumn<Activity, String> colSubtype;

    @FXML
    private TableColumn<Activity, Number> colValue;

    @FXML
    private TableColumn<Activity, Number> colCO2;

    private final ActivityDAO activityDAO = new ActivityDAO();
    private final InsightService insightService = new InsightService(activityDAO);
    private final ObservableList<Activity> activityRows = FXCollections.observableArrayList();

    @FXML
    /**
     * Purpose:
     * Initializes the dashboard view after FXML loading.
     *
     * Parameters:
     * - None (called automatically by JavaFX)
     *
     * Returns:
     * - void
     *
     * Description:
     * - Sets default UI state and wires listeners for reactive updates.
     * - Binds table columns to `Activity` record values.
     * - Triggers initial data load via `refresh()`.
     */
    public void initialize() {
        welcomeLabel.setText("Welcome, " + (Session.getUsername() == null ? "User" : Session.getUsername()));

        datePicker.setValue(LocalDate.now());
        categoryChoice.setItems(FXCollections.observableArrayList("transport", "food", "energy"));
        categoryChoice.setValue("transport");

        subtypeChoice.setItems(FXCollections.observableArrayList("car", "bus", "bike"));
        subtypeChoice.setValue("car");

        categoryChoice.getSelectionModel().selectedItemProperty().addListener((obs, oldV, newV) -> {
            subtypeChoice.setItems(FXCollections.observableArrayList(supportedSubtypes(newV)));
            subtypeChoice.setValue(subtypeChoice.getItems().isEmpty() ? null : subtypeChoice.getItems().get(0));
            updatePreview();
        });
        subtypeChoice.getSelectionModel().selectedItemProperty().addListener((obs, oldV, newV) -> updatePreview());
        valueField.textProperty().addListener((obs, oldV, newV) -> updatePreview());
        datePicker.valueProperty().addListener((obs, oldV, newV) -> refresh());

        colCategory.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().category()));
        colSubtype.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().subtype()));
        colValue.setCellValueFactory(c -> new SimpleDoubleProperty(c.getValue().value()));
        colCO2.setCellValueFactory(c -> new SimpleDoubleProperty(c.getValue().co2e()));
        activityTable.setItems(activityRows);

        refresh();
    }

    @FXML
    /**
     * Purpose:
     * Adds a new activity based on the current form fields.
     *
     * Parameters:
     * - None (reads UI values)
     *
     * Returns:
     * - void
     *
     * Description:
     * - Parses the numeric value from `valueField`.
     * - Calculates CO2e and persists to SQLite via `ActivityDAO`.
     * - Refreshes the dashboard totals and list after successful insert.
     *
     * Validation logic:
     * - Rejects non-numeric input for `value`.
     *
     * Error handling:
     * - Shows a user-facing message if persistence fails.
     */
    public void handleAddActivity() {
        String category = categoryChoice.getValue();
        String subtype = subtypeChoice.getValue();
        String date = datePicker.getValue() == null ? LocalDate.now().toString() : datePicker.getValue().toString();

        double value;
        try {
            value = Double.parseDouble(valueField.getText());
        } catch (Exception e) {
            co2PreviewLabel.setText("Enter a valid number for value.");
            return;
        }

        double co2 = CO2Calculator.calculateCO2(category, subtype, value);
        boolean ok = activityDAO.addActivity(Session.requireUserId(), category, subtype, value, co2, date);
        if (!ok) {
            co2PreviewLabel.setText("Failed to save activity.");
            return;
        }

        valueField.setText("");
        refresh();
    }

    @FXML
    /**
     * Purpose:
     * Deletes the activity row currently selected in the table.
     *
     * Parameters:
     * - None (reads selection from activityTable)
     *
     * Returns:
     * - void
     *
     * Description:
     * - If no row is selected, shows a message and returns early.
     * - Calls ActivityDAO to delete the record by ID.
     * - Refreshes the dashboard after a successful delete.
     */
    public void handleDeleteActivity() {
        Activity selected = activityTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            co2PreviewLabel.setText("Select an activity to delete.");
            return;
        }
        boolean ok = activityDAO.deleteActivity(selected.id());
        if (ok) {
            refresh();
        } else {
            co2PreviewLabel.setText("Failed to delete activity.");
        }
    }

    @FXML
    /**
     * Purpose:
     * Logs out the current user and returns to the login screen.
     *
     * Parameters:
     * - None
     *
     * Returns:
     * - void
     *
     * Description:
     * Clears the session and swaps the scene root back to `Login.fxml`.
     */
    public void handleLogout() throws IOException {
        Session.clear();
        Stage stage = (Stage) rootPane.getScene().getWindow();
        Parent root = FXMLLoader.load(getClass().getResource("/ui/Login.fxml"));
        stage.getScene().setRoot(root);
    }

    /**
     * Purpose:
     * Refreshes totals, insights, and the activity list for the selected date.
     *
     * Parameters:
     * - None
     *
     * Returns:
     * - void
     *
     * Description:
     * Queries DAO totals, updates labels, reloads table items, and updates CO2 preview.
     */
    private void refresh() {
        String date = datePicker.getValue() == null ? LocalDate.now().toString() : datePicker.getValue().toString();
        int userId = Session.requireUserId();

        double total = activityDAO.getDailyTotal(userId, date);
        totalLabel.setText(String.format("Total CO2e Today: %.2f kg", total));

        String highest = insightService.getHighestCategory(userId, date);
        highestCategoryLabel.setText("Highest Category: " + highest);
        tipLabel.setText("Tip: " + insightService.getTip(userId, date));

        List<Activity> items = activityDAO.listActivities(userId, date);
        activityRows.setAll(items);
        updatePreview();
    }

    /**
     * Purpose:
     * Updates the CO2 preview label for the current form inputs.
     *
     * Parameters:
     * - None
     *
     * Returns:
     * - void
     *
     * Description:
     * - If the value is not numeric, shows a placeholder preview.
     * - Otherwise, calculates and displays the estimated CO2e.
     */
    private void updatePreview() {
        String category = categoryChoice.getValue();
        String subtype = subtypeChoice.getValue();
        double value;
        try {
            value = Double.parseDouble(valueField.getText());
        } catch (Exception e) {
            co2PreviewLabel.setText("CO2e: -");
            return;
        }
        double co2 = CO2Calculator.calculateCO2(category, subtype, value);
        co2PreviewLabel.setText(String.format("CO2e: %.2f kg", co2));
    }

    /**
     * Purpose:
     * Returns the allowed subtype list for a given category.
     *
     * Parameters:
     * - category: Selected category string.
     *
     * Returns:
     * - String[]: Allowed subtypes; empty array for null/unknown category.
     *
     * Description:
     * Used by the category change listener to populate the subtype choice box.
     */
    private String[] supportedSubtypes(String category) {
        if (category == null) return new String[0];
        return switch (category) {
            case "transport" -> new String[]{"car", "bus", "bike"};
            case "food" -> new String[]{"beef", "chicken", "vegetarian"};
            case "energy" -> new String[]{"electricity", "gas"};
            default -> new String[0];
        };
    }
}
