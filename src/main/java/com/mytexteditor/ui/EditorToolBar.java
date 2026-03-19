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

        // Rich Text Formatting Group
        Separator separator5 = new Separator();

        // Heading dropdown
        ComboBox<String> headingCombo = new ComboBox<>();
        headingCombo.getItems().addAll("Normal", "H1", "H2", "H3");
        headingCombo.setValue("Normal");
        headingCombo.setPrefWidth(80);
        headingCombo.setTooltip(new Tooltip("Heading style (H1, H2, H3)"));
        headingCombo.setOnAction(e -> {
            String selected = headingCombo.getValue();
            int level = 0;
            if ("H1".equals(selected)) level = 1;
            else if ("H2".equals(selected)) level = 2;
            else if ("H3".equals(selected)) level = 3;
            editorWindow.setHeadingLevel(level);
        });

        // Font family dropdown (pre-defined fonts with CSS support)
        ComboBox<String> fontCombo = new ComboBox<>();
        fontCombo.getItems().addAll(
            "Arial", "Times New Roman", "Courier New", "Georgia", "Verdana",
            "Trebuchet MS", "Impact", "Palatino", "Garamond", "Bookman",
            "Calibri", "Cambria", "Consolas", "Segoe UI", "Tahoma",
            "Comic Sans MS", "Helvetica", "Monaco", "Roboto", "Open Sans",
            "Lato", "Montserrat", "Poppins", "Raleway", "Merriweather",
            "Nunito", "Oswald", "Playfair Display", "Fira Code", "JetBrains Mono",
            "Source Code Pro", "DejaVu Sans", "DejaVu Sans Mono", "Ubuntu",
            "Noto Sans", "Noto Serif", "Liberation Sans"
        );
        fontCombo.setValue("Consolas");
        fontCombo.setPrefWidth(150);
        fontCombo.setTooltip(new Tooltip("Font family (applies to selection and new text)"));
        fontCombo.setOnAction(e -> {
            String font = fontCombo.getValue();
            if (font != null && !font.isEmpty()) {
                editorWindow.setFontFamily(font);
            }
        });

        // Clear formatting button
        Button clearFormatButton = createButton("Clear", "Clear all formatting", e -> editorWindow.clearFormatting());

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
            separator5,
            headingCombo, fontCombo, clearFormatButton,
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
