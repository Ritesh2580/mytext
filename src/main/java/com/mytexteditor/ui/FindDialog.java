package com.mytexteditor.ui;

import javafx.animation.PauseTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.util.Duration;

/**
 * FindDialog provides a search and replace interface for finding and replacing text in documents.
 *
 * <p>The dialog includes:</p>
 * <ul>
 *   <li>Search text input field</li>
 *   <li>Replace text input field</li>
 *   <li>Case sensitive search option</li>
 *   <li>Regex search option</li>
 *   <li>Find Next, Find Previous, Replace, Replace All buttons</li>
 *   <li>Result status display</li>
 * </ul>
 *
 * <p>The dialog is non-modal and can remain open while editing.</p>
 *
 * @see EditorWindow
 * @see EditorTab
 */
public class FindDialog {

    private final EditorWindow editorWindow;
    private Stage dialogStage;
    private TextField searchField;
    private TextField replaceField;
    private CheckBox caseSensitiveCheckBox;
    private CheckBox regexCheckBox;
    private Label statusLabel;
    private PauseTransition debounceTimer;

    /**
     * Delay in milliseconds before triggering dynamic search
     */
    private static final int SEARCH_DELAY_MS = 150;

    /**
     * Constructs the find dialog.
     *
     * @param editorWindow reference to the parent window
     */
    public FindDialog(EditorWindow editorWindow) {
        this.editorWindow = editorWindow;
        createDialog();
    }

    /**
     * Creates the dialog UI.
     */
    private void createDialog() {
        dialogStage = new Stage();
        dialogStage.setTitle("Find");
        dialogStage.initModality(Modality.NONE);
        dialogStage.initOwner(editorWindow.getPrimaryStage());
        dialogStage.setResizable(false);

        // Main container
        VBox root = new VBox(10);
        root.setPadding(new Insets(15));
        root.setAlignment(Pos.CENTER_LEFT);
        root.getStyleClass().add("find-dialog");

        // Grid for find and replace fields
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setAlignment(Pos.CENTER_LEFT);

        // Search field
        Label searchLabel = new Label("Find:");
        searchField = new TextField();
        searchField.setPrefWidth(300);
        searchField.setPromptText("Enter search text...");
        GridPane.setConstraints(searchLabel, 0, 0);
        GridPane.setConstraints(searchField, 1, 0);

        // Replace field
        Label replaceLabel = new Label("Replace:");
        replaceField = new TextField();
        replaceField.setPrefWidth(300);
        replaceField.setPromptText("Enter replacement text...");
        GridPane.setConstraints(replaceLabel, 0, 1);
        GridPane.setConstraints(replaceField, 1, 1);

        grid.getChildren().addAll(searchLabel, searchField, replaceLabel, replaceField);

        // Search on Enter key
        searchField.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ENTER) {
                findNext();
            }
        });

        // Replace on Enter key in replace field
        replaceField.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ENTER) {
                replaceNext();
            }
        });

        // Setup debounce timer for dynamic search
        debounceTimer = new PauseTransition(Duration.millis(SEARCH_DELAY_MS));
        debounceTimer.setOnFinished(e -> performDynamicSearch());

        // Add listener for dynamic search as user types
        searchField.textProperty().addListener((obs, oldText, newText) -> {
            // Cancel any pending search
            debounceTimer.stop();

            if (newText == null || newText.isEmpty()) {
                // Clear highlights when search field is empty
                EditorTab currentTab = editorWindow.getCurrentTab();
                if (currentTab != null) {
                    currentTab.clearHighlights();
                }
                statusLabel.setText("");
                return;
            }

            // Start the debounce timer
            debounceTimer.playFromStart();
        });

        // Options
        caseSensitiveCheckBox = new CheckBox("Case sensitive");
        caseSensitiveCheckBox.getStyleClass().add("case-sensitive-checkbox");
        caseSensitiveCheckBox.selectedProperty().addListener((obs, oldVal, newVal) -> {
            // Re-run search when case sensitivity changes
            if (!searchField.getText().isEmpty()) {
                debounceTimer.playFromStart();
            }
        });

        regexCheckBox = new CheckBox("Use regular expressions");
        regexCheckBox.getStyleClass().add("regex-checkbox");
        regexCheckBox.setTooltip(new Tooltip("Enable regex search (e.g., \\d+ for numbers, [a-z]+ for lowercase words)"));
        regexCheckBox.selectedProperty().addListener((obs, oldVal, newVal) -> {
            // Re-run search when regex mode changes
            if (!searchField.getText().isEmpty()) {
                debounceTimer.playFromStart();
            }
        });

        // Buttons
        HBox findButtonBox = new HBox(10);
        findButtonBox.setAlignment(Pos.CENTER_LEFT);

        Button highlightAllButton = new Button("Highlight All");
        highlightAllButton.setOnAction(e -> highlightAll());

        Button clearHighlightsButton = new Button("Clear");
        clearHighlightsButton.setOnAction(e -> clearHighlights());

        Button findNextButton = new Button("Find Next");
        findNextButton.setDefaultButton(true);
        findNextButton.setOnAction(e -> findNext());

        Button findPrevButton = new Button("Find Previous");
        findPrevButton.setOnAction(e -> findPrevious());

        findButtonBox.getChildren().addAll(highlightAllButton, clearHighlightsButton, findNextButton, findPrevButton);

        // Replace buttons
        HBox replaceButtonBox = new HBox(10);
        replaceButtonBox.setAlignment(Pos.CENTER_LEFT);

        Button replaceButton = new Button("Replace");
        replaceButton.setOnAction(e -> replaceNext());

        Button replaceAllButton = new Button("Replace All");
        replaceAllButton.setOnAction(e -> replaceAll());

        Button closeButton = new Button("Close");
        closeButton.setOnAction(e -> hide());

        replaceButtonBox.getChildren().addAll(replaceButton, replaceAllButton, closeButton);

        // Status label
        statusLabel = new Label("");
        statusLabel.getStyleClass().add("find-status-label");

        // Add all components to root
        root.getChildren().addAll(
            grid,
            caseSensitiveCheckBox,
            regexCheckBox,
            findButtonBox,
            replaceButtonBox,
            statusLabel
        );

        // Create scene
        Scene scene = new Scene(root);
        dialogStage.setScene(scene);

        // Position dialog near the top of the parent window
        dialogStage.setOnShown(e -> {
            Stage parent = editorWindow.getPrimaryStage();
            double x = parent.getX() + (parent.getWidth() - dialogStage.getWidth()) / 2;
            double y = parent.getY() + 100;
            dialogStage.setX(x);
            dialogStage.setY(y);
        });
    }

    /**
     * Shows the find dialog.
     */
    public void show() {
        if (!dialogStage.isShowing()) {
            dialogStage.show();
        }
        dialogStage.toFront();
        searchField.requestFocus();

        // Pre-populate with selected text if any
        EditorTab currentTab = editorWindow.getCurrentTab();
        if (currentTab != null) {
            String selectedText = currentTab.getSelectedText();
            if (selectedText != null && !selectedText.isEmpty() && !selectedText.contains("\n")) {
                searchField.setText(selectedText);
                searchField.selectAll();
            }
        }
    }

    /**
     * Hides the find dialog.
     */
    public void hide() {
        // Clear highlights when closing
        EditorTab currentTab = editorWindow.getCurrentTab();
        if (currentTab != null) {
            currentTab.clearHighlights();
        }
        dialogStage.hide();
    }

    /**
     * Performs dynamic search as user types.
     * Highlights all matches and selects the first one.
     */
    private void performDynamicSearch() {
        String searchText = searchField.getText();
        if (searchText == null || searchText.isEmpty()) {
            return;
        }

        // First, highlight all occurrences
        int count = editorWindow.highlightAll(searchText, caseSensitiveCheckBox.isSelected(), regexCheckBox.isSelected());

        // Then, find and select the first occurrence
        boolean found = editorWindow.findNext(searchText, caseSensitiveCheckBox.isSelected(), regexCheckBox.isSelected());

        // Update status based on results
        if (count > 0) {
            statusLabel.setText("Found " + count + " occurrence" + (count == 1 ? "" : "s"));
            statusLabel.getStyleClass().remove("not-found");
            statusLabel.getStyleClass().add("found");
        } else {
            statusLabel.setText("Not found");
            statusLabel.getStyleClass().remove("found");
            statusLabel.getStyleClass().add("not-found");
        }
    }

    /**
     * Finds the next occurrence of the search text.
     */
    private void findNext() {
        String searchText = searchField.getText();
        if (searchText == null || searchText.isEmpty()) {
            statusLabel.setText("Please enter search text");
            return;
        }

        boolean found = editorWindow.findNext(searchText, caseSensitiveCheckBox.isSelected(), regexCheckBox.isSelected());
        updateStatus(found);
    }

    /**
     * Finds the previous occurrence of the search text.
     */
    private void findPrevious() {
        String searchText = searchField.getText();
        if (searchText == null || searchText.isEmpty()) {
            statusLabel.setText("Please enter search text");
            return;
        }

        boolean found = editorWindow.findPrevious(searchText, caseSensitiveCheckBox.isSelected(), regexCheckBox.isSelected());
        updateStatus(found);
    }

    /**
     * Highlights all occurrences of the search pattern in the document.
     */
    private void highlightAll() {
        String searchText = searchField.getText();
        if (searchText == null || searchText.isEmpty()) {
            statusLabel.setText("Please enter search text");
            return;
        }

        int count = editorWindow.highlightAll(searchText, caseSensitiveCheckBox.isSelected(), regexCheckBox.isSelected());
        if (count > 0) {
            statusLabel.setText("Highlighted " + count + " occurrence" + (count == 1 ? "" : "s"));
            statusLabel.getStyleClass().remove("not-found");
            statusLabel.getStyleClass().add("found");
        } else {
            statusLabel.setText("No matches found");
            statusLabel.getStyleClass().remove("found");
            statusLabel.getStyleClass().add("not-found");
        }
    }

    /**
     * Clears all search highlights.
     */
    private void clearHighlights() {
        EditorTab currentTab = editorWindow.getCurrentTab();
        if (currentTab != null) {
            currentTab.clearHighlights();
        }
        statusLabel.setText("Highlights cleared");
        statusLabel.getStyleClass().remove("not-found");
        statusLabel.getStyleClass().remove("found");
    }

    /**
     * Replaces the next occurrence of the search text with the replacement text.
     */
    private void replaceNext() {
        String searchText = searchField.getText();
        if (searchText == null || searchText.isEmpty()) {
            statusLabel.setText("Please enter search text");
            return;
        }

        String replacement = replaceField.getText();
        if (replacement == null) {
            replacement = "";
        }

        boolean replaced = editorWindow.replaceNext(searchText, replacement,
            caseSensitiveCheckBox.isSelected(), regexCheckBox.isSelected());

        if (replaced) {
            statusLabel.setText("Replaced");
            statusLabel.getStyleClass().remove("not-found");
            statusLabel.getStyleClass().add("found");
        } else {
            statusLabel.setText("Not found");
            statusLabel.getStyleClass().remove("found");
            statusLabel.getStyleClass().add("not-found");
        }
    }

    /**
     * Replaces all occurrences of the search text with the replacement text.
     */
    private void replaceAll() {
        String searchText = searchField.getText();
        if (searchText == null || searchText.isEmpty()) {
            statusLabel.setText("Please enter search text");
            return;
        }

        String replacement = replaceField.getText();
        if (replacement == null) {
            replacement = "";
        }

        int count = editorWindow.replaceAll(searchText, replacement,
            caseSensitiveCheckBox.isSelected(), regexCheckBox.isSelected());

        if (count > 0) {
            statusLabel.setText("Replaced " + count + " occurrence" + (count == 1 ? "" : "s"));
            statusLabel.getStyleClass().remove("not-found");
            statusLabel.getStyleClass().add("found");
        } else {
            statusLabel.setText("Not found");
            statusLabel.getStyleClass().remove("found");
            statusLabel.getStyleClass().add("not-found");
        }
    }

    /**
     * Updates the status label based on search result.
     *
     * @param found true if text was found, false otherwise
     */
    private void updateStatus(boolean found) {
        if (found) {
            statusLabel.setText("Found");
            statusLabel.getStyleClass().remove("not-found");
            statusLabel.getStyleClass().add("found");
        } else {
            statusLabel.setText("Not found");
            statusLabel.getStyleClass().remove("found");
            statusLabel.getStyleClass().add("not-found");
        }
    }
}
