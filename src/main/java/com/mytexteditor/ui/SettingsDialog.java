package com.mytexteditor.ui;

import com.mytexteditor.config.Settings;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Modality;
import javafx.stage.Stage;

/**
 * SettingsDialog provides a user interface for configuring application settings.
 *
 * <p>Configurable options include:</p>
 * <ul>
 *   <li>Auto-save enable/disable</li>
 *   <li>Auto-save interval (in milliseconds)</li>
 *   <li>Theme preference</li>
 * </ul>
 *
 * @see com.mytexteditor.config.Settings
 */
public class SettingsDialog {

    private final EditorWindow editorWindow;
    private Stage dialogStage;
    private CheckBox autoSaveCheckBox;
    private Spinner<Integer> intervalSpinner;
    private ComboBox<String> intervalUnitCombo;
    private ColorPicker highlightColorPicker;
    private Settings settings;

    /**
     * Constructs the settings dialog.
     *
     * @param editorWindow reference to the parent window
     */
    public SettingsDialog(EditorWindow editorWindow) {
        this.editorWindow = editorWindow;
        this.settings = Settings.getInstance();
        createDialog();
    }

    /**
     * Creates the dialog UI.
     */
    private void createDialog() {
        dialogStage = new Stage();
        dialogStage.setTitle("Settings");
        dialogStage.initModality(Modality.APPLICATION_MODAL);
        dialogStage.initOwner(editorWindow.getPrimaryStage());
        dialogStage.setResizable(false);

        // Main container
        VBox root = new VBox(20);
        root.setPadding(new Insets(20));
        root.setAlignment(Pos.CENTER);
        root.getStyleClass().add("settings-dialog");

        // Auto-save section
        TitledPane autoSavePane = createAutoSavePane();

        // Theme section
        TitledPane themePane = createThemePane();

        // Editor section
        TitledPane editorPane = createEditorPane();

        // Buttons
        HBox buttonBox = new HBox(10);
        buttonBox.setAlignment(Pos.CENTER_RIGHT);

        Button saveButton = new Button("Save");
        saveButton.setDefaultButton(true);
        saveButton.setOnAction(e -> saveSettings());

        Button cancelButton = new Button("Cancel");
        cancelButton.setOnAction(e -> dialogStage.close());

        Button resetButton = new Button("Reset to Defaults");
        resetButton.setOnAction(e -> resetToDefaults());

        buttonBox.getChildren().addAll(resetButton, cancelButton, saveButton);

        // Add all components to root
        root.getChildren().addAll(
            autoSavePane,
            themePane,
            editorPane,
            buttonBox
        );

        // Create scene
        Scene scene = new Scene(root, 450, 400);
        dialogStage.setScene(scene);

        // Load current settings
        loadSettings();
    }

    /**
     * Creates the auto-save settings pane.
     *
     * @return the titled pane
     */
    private TitledPane createAutoSavePane() {
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(15);
        grid.setPadding(new Insets(10));

        // Auto-save enabled checkbox
        autoSaveCheckBox = new CheckBox("Enable auto-save");
        autoSaveCheckBox.setTooltip(new Tooltip("Automatically save documents after a period of inactivity"));
        GridPane.setConstraints(autoSaveCheckBox, 0, 0, 2, 1);

        // Interval label
        Label intervalLabel = new Label("Auto-save interval:");
        GridPane.setConstraints(intervalLabel, 0, 1);

        // Interval spinner
        intervalSpinner = new Spinner<>(
            Settings.MIN_AUTO_SAVE_INTERVAL / 1000,
            Settings.MAX_AUTO_SAVE_INTERVAL / 1000,
            Settings.DEFAULT_AUTO_SAVE_INTERVAL / 1000
        );
        intervalSpinner.setEditable(true);
        intervalSpinner.setPrefWidth(100);
        intervalSpinner.setTooltip(new Tooltip("Time period of inactivity before auto-saving (5 seconds to 5 minutes)"));

        // Unit selection
        intervalUnitCombo = new ComboBox<>();
        intervalUnitCombo.getItems().addAll("seconds", "minutes");
        intervalUnitCombo.setValue("seconds");
        intervalUnitCombo.setPrefWidth(100);

        HBox intervalBox = new HBox(10);
        intervalBox.setAlignment(Pos.CENTER_LEFT);
        intervalBox.getChildren().addAll(intervalSpinner, intervalUnitCombo);
        GridPane.setConstraints(intervalBox, 1, 1);

        // Info label
        Label infoLabel = new Label("Documents will be saved automatically after the specified\nperiod of inactivity.");
        infoLabel.getStyleClass().add("info-label");
        infoLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: gray;");
        GridPane.setConstraints(infoLabel, 0, 2, 2, 1);

        grid.getChildren().addAll(autoSaveCheckBox, intervalLabel, intervalBox, infoLabel);

        TitledPane pane = new TitledPane("Auto-Save", grid);
        pane.setCollapsible(false);
        return pane;
    }

    /**
     * Creates the theme settings pane.
     *
     * @return the titled pane
     */
    private TitledPane createThemePane() {
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(10));

        Label themeLabel = new Label("Theme settings are applied immediately\nfrom the View menu.");
        themeLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: gray;");
        GridPane.setConstraints(themeLabel, 0, 0);

        grid.getChildren().add(themeLabel);

        TitledPane pane = new TitledPane("Appearance", grid);
        pane.setCollapsible(false);
        return pane;
    }

    /**
     * Creates the editor settings pane.
     *
     * @return the titled pane
     */
    private TitledPane createEditorPane() {
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(15);
        grid.setPadding(new Insets(10));

        // Highlight color label
        Label highlightLabel = new Label("Search Highlight Color:");
        GridPane.setConstraints(highlightLabel, 0, 0);

        // Color picker
        highlightColorPicker = new ColorPicker();
        highlightColorPicker.setPrefWidth(120);
        highlightColorPicker.setTooltip(new Tooltip("Color used for search text highlighting"));
        GridPane.setConstraints(highlightColorPicker, 1, 0);

        // Info label
        Label infoLabel = new Label("This color is used when highlighting search results.");
        infoLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: gray;");
        GridPane.setConstraints(infoLabel, 0, 1, 2, 1);

        grid.getChildren().addAll(highlightLabel, highlightColorPicker, infoLabel);

        TitledPane pane = new TitledPane("Editor", grid);
        pane.setCollapsible(false);
        return pane;
    }

    /**
     * Loads current settings into the UI.
     */
    private void loadSettings() {
        // Auto-save
        autoSaveCheckBox.setSelected(settings.isAutoSaveEnabled());

        int intervalMs = settings.getAutoSaveInterval();
        if (intervalMs < 60000) {
            intervalSpinner.getValueFactory().setValue(intervalMs / 1000);
            intervalUnitCombo.setValue("seconds");
        } else {
            intervalSpinner.getValueFactory().setValue(intervalMs / 60000);
            intervalUnitCombo.setValue("minutes");
        }

        // Highlight color
        String hlColor = settings.getHighlightColor();
        highlightColorPicker.setValue(Color.web(hlColor));
    }

    /**
     * Saves settings from the UI.
     */
    private void saveSettings() {
        // Auto-save enabled
        settings.setAutoSaveEnabled(autoSaveCheckBox.isSelected());

        // Auto-save interval
        int value = intervalSpinner.getValue();
        String unit = intervalUnitCombo.getValue();
        int intervalMs;
        if ("minutes".equals(unit)) {
            intervalMs = value * 60000;
        } else {
            intervalMs = value * 1000;
        }
        settings.setAutoSaveInterval(intervalMs);

        // Highlight color
        Color color = highlightColorPicker.getValue();
        String hexColor = String.format("#%02X%02X%02X",
            (int) (color.getRed() * 255),
            (int) (color.getGreen() * 255),
            (int) (color.getBlue() * 255));
        settings.setHighlightColor(hexColor);

        // Save to file
        settings.save();

        // Notify editor window to update auto-save and highlight color
        editorWindow.updateAutoSaveSettings();
        editorWindow.updateHighlightColor();

        dialogStage.close();
    }

    /**
     * Resets settings to default values.
     */
    private void resetToDefaults() {
        autoSaveCheckBox.setSelected(false);
        intervalSpinner.getValueFactory().setValue(Settings.DEFAULT_AUTO_SAVE_INTERVAL / 1000);
        intervalUnitCombo.setValue("seconds");
        highlightColorPicker.setValue(Color.web(Settings.DEFAULT_HIGHLIGHT_COLOR));
    }

    /**
     * Shows the settings dialog.
     */
    public void show() {
        loadSettings();
        dialogStage.showAndWait();
    }
}
