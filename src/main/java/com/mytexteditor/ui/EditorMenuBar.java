package com.mytexteditor.ui;

import com.mytexteditor.MyTextEditor;
import javafx.application.Platform;
import javafx.scene.control.*;
import javafx.scene.input.KeyCombination;

/**
 * EditorMenuBar provides the main menu bar for the text editor.
 *
 * <p>The menu bar contains the following menus:</p>
 * <ul>
 *   <li><b>File</b> - New, Open, Save, Save As, Close, Exit</li>
 *   <li><b>Edit</b> - Undo, Redo, Cut, Copy, Paste, Select All, Find</li>
 *   <li><b>View</b> - Zoom In, Zoom Out, Reset Zoom, Toggle Night Mode</li>
 *   <li><b>Help</b> - About</li>
 * </ul>
 *
 * @see EditorWindow
 */
public class EditorMenuBar extends MenuBar {

    private final EditorWindow editorWindow;

    /**
     * Constructs the menu bar.
     *
     * @param editorWindow reference to the parent window
     */
    public EditorMenuBar(EditorWindow editorWindow) {
        this.editorWindow = editorWindow;
        initializeMenus();
    }

    /**
     * Initializes all menus and menu items.
     */
    private void initializeMenus() {
        // File Menu
        Menu fileMenu = createFileMenu();

        // Edit Menu
        Menu editMenu = createEditMenu();

        // View Menu
        Menu viewMenu = createViewMenu();

        // Help Menu
        Menu helpMenu = createHelpMenu();

        // Add all menus to the menu bar
        getMenus().addAll(fileMenu, editMenu, viewMenu, helpMenu);
    }

    /**
     * Creates the File menu.
     *
     * @return the File menu
     */
    private Menu createFileMenu() {
        Menu menu = new Menu("_File");

        // New
        MenuItem newItem = new MenuItem("_New");
        newItem.setAccelerator(javafx.scene.input.KeyCombination.keyCombination("Ctrl+N"));
        newItem.setOnAction(e -> editorWindow.createNewTab());

        // Open
        MenuItem openItem = new MenuItem("_Open...");
        openItem.setAccelerator(javafx.scene.input.KeyCombination.keyCombination("Ctrl+O"));
        openItem.setOnAction(e -> editorWindow.showOpenDialog());

        // Save
        MenuItem saveItem = new MenuItem("_Save");
        saveItem.setAccelerator(javafx.scene.input.KeyCombination.keyCombination("Ctrl+S"));
        saveItem.setOnAction(e -> editorWindow.saveCurrentFile());

        // Save As
        MenuItem saveAsItem = new MenuItem("Save _As...");
        saveAsItem.setAccelerator(javafx.scene.input.KeyCombination.keyCombination("Ctrl+Shift+S"));
        saveAsItem.setOnAction(e -> editorWindow.saveCurrentFileAs());

        // Export
        MenuItem exportItem = new MenuItem("_Export...");
        exportItem.setAccelerator(javafx.scene.input.KeyCombination.keyCombination("Ctrl+E"));
        exportItem.setOnAction(e -> editorWindow.exportCurrentDocument());

        // Insert Image
        MenuItem insertImageItem = new MenuItem("Insert _Image...");
        insertImageItem.setAccelerator(javafx.scene.input.KeyCombination.keyCombination("Ctrl+Shift+I"));
        insertImageItem.setOnAction(e -> editorWindow.insertImage());

        // Separator
        SeparatorMenuItem separator1 = new SeparatorMenuItem();

        // Close Tab
        MenuItem closeItem = new MenuItem("_Close Tab");
        closeItem.setAccelerator(javafx.scene.input.KeyCombination.keyCombination("Ctrl+W"));
        closeItem.setOnAction(e -> editorWindow.closeCurrentTab());

        // Close All
        MenuItem closeAllItem = new MenuItem("Close All Tabs");
        closeAllItem.setOnAction(e -> editorWindow.closeAllTabs());

        // Separator
        SeparatorMenuItem separator2 = new SeparatorMenuItem();

        // Exit
        MenuItem exitItem = new MenuItem("E_xit");
        exitItem.setAccelerator(javafx.scene.input.KeyCombination.keyCombination("Alt+F4"));
        exitItem.setOnAction(e -> {
            if (editorWindow.closeAllTabs()) {
                Platform.exit();
            }
        });

        menu.getItems().addAll(
            newItem, openItem, saveItem, saveAsItem, exportItem, insertImageItem,
            separator1, closeItem, closeAllItem,
            separator2, exitItem
        );

        return menu;
    }

    /**
     * Creates the Edit menu.
     *
     * @return the Edit menu
     */
    private Menu createEditMenu() {
        Menu menu = new Menu("_Edit");

        // Undo
        MenuItem undoItem = new MenuItem("_Undo");
        undoItem.setAccelerator(javafx.scene.input.KeyCombination.keyCombination("Ctrl+Z"));
        undoItem.setOnAction(e -> editorWindow.undo());

        // Redo
        MenuItem redoItem = new MenuItem("_Redo");
        redoItem.setAccelerator(javafx.scene.input.KeyCombination.keyCombination("Ctrl+Y"));
        redoItem.setOnAction(e -> editorWindow.redo());

        // Separator
        SeparatorMenuItem separator1 = new SeparatorMenuItem();

        // Cut
        MenuItem cutItem = new MenuItem("Cu_t");
        cutItem.setAccelerator(javafx.scene.input.KeyCombination.keyCombination("Ctrl+X"));
        cutItem.setOnAction(e -> editorWindow.cut());

        // Copy
        MenuItem copyItem = new MenuItem("_Copy");
        copyItem.setAccelerator(javafx.scene.input.KeyCombination.keyCombination("Ctrl+C"));
        copyItem.setOnAction(e -> editorWindow.copy());

        // Paste
        MenuItem pasteItem = new MenuItem("_Paste");
        pasteItem.setAccelerator(javafx.scene.input.KeyCombination.keyCombination("Ctrl+V"));
        pasteItem.setOnAction(e -> editorWindow.paste());

        // Separator
        SeparatorMenuItem separator2 = new SeparatorMenuItem();

        // Select All
        MenuItem selectAllItem = new MenuItem("Select _All");
        selectAllItem.setAccelerator(javafx.scene.input.KeyCombination.keyCombination("Ctrl+A"));
        selectAllItem.setOnAction(e -> editorWindow.selectAll());

        // Separator
        SeparatorMenuItem separator3 = new SeparatorMenuItem();

        // Find
        MenuItem findItem = new MenuItem("_Find...");
        findItem.setAccelerator(javafx.scene.input.KeyCombination.keyCombination("Ctrl+F"));
        findItem.setOnAction(e -> editorWindow.showFindDialog());

        menu.getItems().addAll(
            undoItem, redoItem, separator1,
            cutItem, copyItem, pasteItem, separator2,
            selectAllItem, separator3, findItem
        );

        return menu;
    }

    /**
     * Creates the View menu.
     *
     * @return the View menu
     */
    private Menu createViewMenu() {
        Menu menu = new Menu("_View");

        // Zoom In
        MenuItem zoomInItem = new MenuItem("Zoom _In");
        zoomInItem.setAccelerator(javafx.scene.input.KeyCombination.keyCombination("Ctrl+Plus"));
        zoomInItem.setOnAction(e -> editorWindow.zoomIn());

        // Zoom Out
        MenuItem zoomOutItem = new MenuItem("Zoom _Out");
        zoomOutItem.setAccelerator(javafx.scene.input.KeyCombination.keyCombination("Ctrl+Minus"));
        zoomOutItem.setOnAction(e -> editorWindow.zoomOut());

        // Reset Zoom
        MenuItem resetZoomItem = new MenuItem("_Reset Zoom");
        resetZoomItem.setAccelerator(javafx.scene.input.KeyCombination.keyCombination("Ctrl+0"));
        resetZoomItem.setOnAction(e -> editorWindow.resetZoom());

        // Separator
        SeparatorMenuItem separator = new SeparatorMenuItem();

        // Toggle Night Mode
        CheckMenuItem nightModeItem = new CheckMenuItem("_Night Mode");
        nightModeItem.setSelected(editorWindow.isDarkMode());
        nightModeItem.setOnAction(e -> editorWindow.toggleTheme());

        // Toggle Markdown Preview
        MenuItem previewItem = new MenuItem("Toggle _Markdown Preview");
        previewItem.setAccelerator(javafx.scene.input.KeyCombination.keyCombination("Ctrl+M"));
        previewItem.setOnAction(e -> editorWindow.togglePreview());

        // Separator
        SeparatorMenuItem separator2 = new SeparatorMenuItem();

        // Settings
        MenuItem settingsItem = new MenuItem("_Settings...");
        settingsItem.setAccelerator(KeyCombination.keyCombination("Ctrl+Comma"));
        settingsItem.setOnAction(e -> editorWindow.showSettingsDialog());

        menu.getItems().addAll(
            zoomInItem, zoomOutItem, resetZoomItem,
            separator, nightModeItem, previewItem,
            separator2, settingsItem
        );

        return menu;
    }

    /**
     * Creates the Help menu.
     *
     * @return the Help menu
     */
    private Menu createHelpMenu() {
        Menu menu = new Menu("_Help");

        // About
        MenuItem aboutItem = new MenuItem("_About MyText Editor");
        aboutItem.setOnAction(e -> showAboutDialog());

        menu.getItems().add(aboutItem);

        return menu;
    }

    /**
     * Shows the About dialog.
     */
    private void showAboutDialog() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("About MyText Editor");
        alert.setHeaderText("MyText Editor " + MyTextEditor.VERSION);
        alert.setContentText(
            "A modern multi-tab text editor built with JavaFX.\n\n" +
            "Features:\n" +
            "- Multi-tab document interface\n" +
            "- Syntax highlighting\n" +
            "- Night mode support\n" +
            "- Find and replace\n" +
            "- Zoom in/out\n" +
            "- Undo/Redo support\n\n" +
            "Built with Java " + System.getProperty("java.version")
        );
        alert.showAndWait();
    }
}
