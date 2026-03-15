package com.mytexteditor.ui;

import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;

/**
 * EditorToolBar provides a toolbar with quick access to common actions.
 *
 * <p>The toolbar contains buttons for:</p>
 * <ul>
 *   <li>File operations (New, Open, Save)</li>
 *   <li>Edit operations (Cut, Copy, Paste)</li>
 *   <li>Navigation (Undo, Redo)</li>
 *   <li>Search (Find)</li>
 *   <li>Zoom controls</li>
 * </ul>
 *
 * @see EditorWindow
 */
public class EditorToolBar extends ToolBar {

    private final EditorWindow editorWindow;

    /**
     * Constructs the tool bar.
     *
     * @param editorWindow reference to the parent window
     */
    public EditorToolBar(EditorWindow editorWindow) {
        this.editorWindow = editorWindow;
        initializeToolBar();
    }

    /**
     * Initializes the toolbar with buttons and separators.
     */
    private void initializeToolBar() {
        getStyleClass().add("editor-toolbar");

        // File Operations Group
        Button newButton = createButton("New", "Create new document", e -> editorWindow.createNewTab());
        Button openButton = createButton("Open", "Open existing file", e -> editorWindow.showOpenDialog());
        Button saveButton = createButton("Save", "Save current document", e -> editorWindow.saveCurrentFile());

        Separator separator1 = new Separator();

        // Edit Operations Group
        Button cutButton = createButton("Cut", "Cut selection", e -> editorWindow.cut());
        Button copyButton = createButton("Copy", "Copy selection", e -> editorWindow.copy());
        Button pasteButton = createButton("Paste", "Paste from clipboard", e -> editorWindow.paste());

        Separator separator2 = new Separator();

        // Undo/Redo Group
        Button undoButton = createButton("Undo", "Undo last action", e -> editorWindow.undo());
        Button redoButton = createButton("Redo", "Redo last undone action", e -> editorWindow.redo());

        Separator separator3 = new Separator();

        // Search Group
        Button findButton = createButton("Find", "Find in document", e -> editorWindow.showFindDialog());

        Separator separator4 = new Separator();

        // Zoom Group
        Button zoomOutButton = createButton("Zoom Out", "Decrease font size", e -> editorWindow.zoomOut());
        Button zoomInButton = createButton("Zoom In", "Increase font size", e -> editorWindow.zoomIn());

        // Spacer to push remaining items to the right
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // Theme Toggle
        ToggleButton themeToggle = new ToggleButton("Night Mode");
        themeToggle.setSelected(editorWindow.isDarkMode());
        themeToggle.setTooltip(new Tooltip("Toggle night mode"));
        themeToggle.setOnAction(e -> editorWindow.toggleTheme());

        // Settings Button
        Button settingsButton = createButton("Settings", "Open settings", e -> editorWindow.showSettingsDialog());

        // Add all items to toolbar
        getItems().addAll(
            newButton, openButton, saveButton,
            separator1,
            cutButton, copyButton, pasteButton,
            separator2,
            undoButton, redoButton,
            separator3,
            findButton,
            separator4,
            zoomOutButton, zoomInButton,
            spacer,
            themeToggle,
            settingsButton
        );
    }

    /**
     * Creates a toolbar button with text and tooltip.
     *
     * @param text    the button text
     * @param tooltip the tooltip text
     * @param action  the action to perform on click
     * @return the configured button
     */
    private Button createButton(String text, String tooltip, javafx.event.EventHandler<javafx.event.ActionEvent> action) {
        Button button = new Button(text);
        button.setTooltip(new Tooltip(tooltip));
        button.setOnAction(action);
        return button;
    }
}
