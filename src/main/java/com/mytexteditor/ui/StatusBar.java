package com.mytexteditor.ui;

import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;

/**
 * StatusBar displays information about the current document and editor state.
 *
 * <p>The status bar shows:</p>
 * <ul>
 *   <li>Current cursor position (line, column)</li>
 *   <li>Document statistics (lines, characters)</li>
 *   <li>Current zoom level</li>
 *   <li>Current theme mode</li>
 *   <li>Document modification status</li>
 * </ul>
 *
 * @see EditorWindow
 * @see EditorTab
 */
public class StatusBar extends HBox {

    private final Label positionLabel;
    private final Label statsLabel;
    private final Label zoomLabel;
    private final Label themeLabel;
    private final Label tabCountLabel;
    private final Label statusLabel;

    /**
     * Constructs the status bar.
     */
    public StatusBar() {
        getStyleClass().add("status-bar");
        setSpacing(10);

        // Status label (left side)
        statusLabel = new Label("Ready");
        statusLabel.getStyleClass().add("status-label");

        // Spacer to push other items to the right
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // Position label (line:column)
        positionLabel = new Label("Ln 1, Col 1");
        positionLabel.getStyleClass().add("status-item");
        positionLabel.setTooltip(new javafx.scene.control.Tooltip("Current line and column"));

        // Stats label (lines, characters)
        statsLabel = new Label("0 lines, 0 chars");
        statsLabel.getStyleClass().add("status-item");
        statsLabel.setTooltip(new javafx.scene.control.Tooltip("Document statistics"));

        // Zoom label
        zoomLabel = new Label("100%");
        zoomLabel.getStyleClass().add("status-item");
        zoomLabel.setTooltip(new javafx.scene.control.Tooltip("Zoom level"));

        // Theme label
        themeLabel = new Label("Light");
        themeLabel.getStyleClass().add("status-item");
        themeLabel.setTooltip(new javafx.scene.control.Tooltip("Current theme"));

        // Tab count label
        tabCountLabel = new Label("1 tab");
        tabCountLabel.getStyleClass().add("status-item");
        tabCountLabel.setTooltip(new javafx.scene.control.Tooltip("Number of open tabs"));

        // Add separators between items
        Separator sep1 = new Separator();
        sep1.setOrientation(javafx.geometry.Orientation.VERTICAL);

        Separator sep2 = new Separator();
        sep2.setOrientation(javafx.geometry.Orientation.VERTICAL);

        Separator sep3 = new Separator();
        sep3.setOrientation(javafx.geometry.Orientation.VERTICAL);

        Separator sep4 = new Separator();
        sep4.setOrientation(javafx.geometry.Orientation.VERTICAL);

        // Add all items to the status bar
        getChildren().addAll(
            statusLabel,
            spacer,
            tabCountLabel, sep4,
            positionLabel, sep1,
            statsLabel, sep2,
            zoomLabel, sep3,
            themeLabel
        );
    }

    /**
     * Updates the status bar with information from the current tab.
     *
     * @param tab the current editor tab
     */
    public void update(EditorTab tab) {
        if (tab == null) {
            clear();
            return;
        }

        // Update position
        int line = tab.getCurrentLine();
        int column = tab.getCurrentColumn();
        positionLabel.setText(String.format("Ln %d, Col %d", line, column));

        // Update stats
        int lines = tab.getLineCount();
        int chars = tab.getCharacterCount();
        statsLabel.setText(String.format("%d lines, %d chars", lines, chars));

        // Update zoom
        int zoomPercent = (int) (tab.getZoomLevel() * 100);
        zoomLabel.setText(zoomPercent + "%");

        // Update status
        if (tab.isModified()) {
            statusLabel.setText("Modified");
            statusLabel.getStyleClass().add("modified");
        } else {
            statusLabel.setText("Ready");
            statusLabel.getStyleClass().remove("modified");
        }
    }

    /**
     * Updates the tab count display.
     *
     * @param count number of open tabs
     */
    public void setTabCount(int count) {
        if (count == 1) {
            tabCountLabel.setText("1 tab");
        } else {
            tabCountLabel.setText(count + " tabs");
        }
    }

    /**
     * Clears the status bar to default values.
     */
    public void clear() {
        positionLabel.setText("Ln 1, Col 1");
        statsLabel.setText("0 lines, 0 chars");
        zoomLabel.setText("100%");
        statusLabel.setText("Ready");
        statusLabel.getStyleClass().remove("modified");
    }

    /**
     * Sets the theme display text.
     *
     * @param theme the theme name (e.g., "Light", "Dark")
     */
    public void setTheme(String theme) {
        themeLabel.setText(theme);
    }

    /**
     * Sets a custom status message.
     *
     * @param message the status message
     */
    public void setStatus(String message) {
        statusLabel.setText(message);
    }
}
