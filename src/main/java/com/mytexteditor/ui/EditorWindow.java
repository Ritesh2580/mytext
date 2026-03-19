package com.mytexteditor.ui;

import com.mytexteditor.MyTextEditor;
import com.mytexteditor.config.Settings;
import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.Dragboard;
import javafx.scene.input.KeyCombination;
import javafx.scene.input.TransferMode;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.File;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * EditorWindow is the main application window that manages the entire UI.
 *
 * <p>This class serves as the central controller for the text editor, managing:
 * <ul>
 *   <li>The tabbed document interface</li>
 *   <li>Menu bar and toolbar actions</li>
 *   <li>File operations (new, open, save)</li>
 *   <li>Theme management (day/night mode)</li>
 *   <li>Global search functionality</li>
 * </ul>
 *
 * <h3>Layout Structure</h3>
 * <pre>
 * +------------------------------------------+
 * | Menu Bar                                 |
 * +------------------------------------------+
 * | Tool Bar                                 |
 * +------------------------------------------+
 * | Tab Pane (EditorTab instances)           |
 * | +--------------------------------------+ |
 * | | Code Area / Text Editor              | |
 * | +--------------------------------------+ |
 * +------------------------------------------+
 * | Status Bar                               |
 * +------------------------------------------+
 * </pre>
 *
 * @see EditorTab
 * @see EditorMenuBar
 * @see EditorToolBar
 */
public class EditorWindow {

    /**
     * The primary stage for this window
     */
    private final Stage primaryStage;

    /**
     * The root layout container
     */
    private BorderPane rootLayout;

    /**
     * The tab pane containing all open documents
     */
    private TabPane tabPane;

    /**
     * The menu bar component
     */
    private EditorMenuBar menuBar;

    /**
     * The tool bar component
     */
    private EditorToolBar toolBar;

    /**
     * The status bar component
     */
    private StatusBar statusBar;

    /**
     * The find dialog for search operations
     */
    private FindDialog findDialog;

    /**
     * The settings dialog
     */
    private SettingsDialog settingsDialog;

    /**
     * The export manager for document export
     */
    private ExportManager exportManager;

    /**
     * The image insert manager for inserting images
     */
    private ImageInsertManager imageInsertManager;

    /**
     * Current theme mode
     */
    private boolean isDarkMode = false;

    /**
     * Auto-save timers for each tab
     */
    private final Map<EditorTab, PauseTransition> autoSaveTimers = new HashMap<>();

    /**
     * Settings instance
     */
    private final Settings settings = Settings.getInstance();

    /**
     * Counter for new untitled documents
     */
    private int untitledCounter = 1;

    /**
     * File chooser for open/save operations
     */
    private final FileChooser fileChooser;

    /**
     * History of recently closed tabs for "Reopen Closed Tab" feature
     */
    private final java.util.Deque<ClosedTabInfo> closedTabHistory = new java.util.ArrayDeque<>();

    /**
     * Maximum number of closed tabs to remember
     */
    private static final int MAX_CLOSED_TAB_HISTORY = 10;

    /**
     * Records information about a closed tab for reopening
     */
    private record ClosedTabInfo(String content, String title, File file, boolean wasPinned) {}

    /**
     * Supported file extensions
     */
    private static final String[][] FILE_EXTENSIONS = {
        {"All Files", "*.*"},
        {"Text Files", "*.txt"},
        {"Java Files", "*.java"},
        {"Markdown Files", "*.md"},
        {"XML Files", "*.xml"},
        {"JSON Files", "*.json"},
        {"HTML Files", "*.html", "*.htm"},
        {"CSS Files", "*.css"},
        {"JavaScript Files", "*.js"},
        {"Python Files", "*.py"},
        {"Properties Files", "*.properties"}
    };

    /**
     * Constructs a new EditorWindow.
     *
     * @param stage the primary stage
     */
    public EditorWindow(Stage stage) {
        this.primaryStage = stage;
        this.fileChooser = new FileChooser();
        setupFileChooser();
    }

    /**
     * Initializes the editor window with the specified dimensions.
     *
     * @param width  initial window width
     * @param height initial window height
     */
    public void initialize(double width, double height) {
        // Set up the stage
        primaryStage.setTitle(MyTextEditor.APP_NAME);
        primaryStage.setMinWidth(800);
        primaryStage.setMinHeight(600);

        // Create the root layout
        rootLayout = new BorderPane();

        // Initialize components
        initializeMenuBar();
        initializeToolBar();
        initializeTabPane();
        initializeStatusBar();

        // Create the scene
        Scene scene = new Scene(rootLayout, width, height);

        // Apply initial theme
        applyTheme(scene, isDarkMode);

        // Set up keyboard shortcuts
        setupKeyboardShortcuts(scene);

        // Set the scene and show
        primaryStage.setScene(scene);
        primaryStage.show();

        // Create a new untitled document
        createNewTab();

        // Update status bar
        updateStatusBar();
    }

    /**
     * Sets up the file chooser with supported extensions.
     */
    private void setupFileChooser() {
        for (String[] ext : FILE_EXTENSIONS) {
            FileChooser.ExtensionFilter filter =
                new FileChooser.ExtensionFilter(ext[0], ext[1]);
            fileChooser.getExtensionFilters().add(filter);
        }
    }

    /**
     * Initializes the menu bar.
     */
    private void initializeMenuBar() {
        menuBar = new EditorMenuBar(this);
        rootLayout.setTop(menuBar);
    }

    /**
     * Initializes the tool bar.
     */
    private void initializeToolBar() {
        toolBar = new EditorToolBar(this);

        // Create a VBox to hold both menu bar and tool bar
        VBox topContainer = new VBox();
        topContainer.getChildren().addAll(menuBar, toolBar);
        rootLayout.setTop(topContainer);
    }

    /**
     * Initializes the tab pane for documents.
     */
    private void initializeTabPane() {
        tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.ALL_TABS);

        // Listen for tab selection changes
        tabPane.getSelectionModel().selectedItemProperty().addListener(
            (obs, oldTab, newTab) -> updateStatusBar()
        );

        // Add context menu support to tabs
        tabPane.setOnContextMenuRequested(e -> {
            Tab selectedTab = tabPane.getSelectionModel().getSelectedItem();
            if (selectedTab instanceof EditorTab) {
                showTabContextMenu((EditorTab) selectedTab, e.getScreenX(), e.getScreenY());
            }
        });

        // Enable tab drag reordering
        enableTabDragReordering();

        rootLayout.setCenter(tabPane);
    }

    /**
     * Enables drag-and-drop reordering of tabs.
     */
    private void enableTabDragReordering() {
        tabPane.setOnDragDetected(e -> {
            Tab selectedTab = tabPane.getSelectionModel().getSelectedItem();
            if (selectedTab != null) {
                Dragboard db = tabPane.startDragAndDrop(TransferMode.MOVE);
                ClipboardContent content = new ClipboardContent();
                content.putString(selectedTab.getText());
                db.setContent(content);
                e.consume();
            }
        });

        tabPane.setOnDragOver(e -> {
            if (e.getGestureSource() != tabPane && e.getDragboard().hasString()) {
                e.acceptTransferModes(TransferMode.MOVE);
            }
            e.consume();
        });

        tabPane.setOnDragDropped(e -> {
            Dragboard db = e.getDragboard();
            if (db.hasString()) {
                // Find the tab that was dragged (by matching text - simple approach)
                // In a real implementation, you'd track the dragged tab reference
                e.setDropCompleted(true);
            }
            e.consume();
        });
    }

    /**
     * Shows the context menu for a tab.
     *
     * @param tab      the tab to show menu for
     * @param screenX  screen X coordinate
     * @param screenY  screen Y coordinate
     */
    private void showTabContextMenu(EditorTab tab, double screenX, double screenY) {
        ContextMenu menu = new ContextMenu();

        // Close Tab
        MenuItem closeItem = new MenuItem("Close Tab");
        closeItem.setAccelerator(KeyCombination.keyCombination("Ctrl+W"));
        closeItem.setOnAction(e -> closeTab(tab));
        closeItem.setDisable(tab.isPinned());

        // Close Other Tabs
        MenuItem closeOtherItem = new MenuItem("Close Other Tabs");
        closeOtherItem.setOnAction(e -> closeOtherTabs(tab));

        // Close All Tabs
        MenuItem closeAllItem = new MenuItem("Close All Tabs");
        closeAllItem.setOnAction(e -> closeAllTabs());

        // Close Tabs to Right
        MenuItem closeRightItem = new MenuItem("Close Tabs to Right");
        closeRightItem.setOnAction(e -> closeTabsToRight(tab));

        // Separator
        SeparatorMenuItem sep1 = new SeparatorMenuItem();

        // Pin/Unpin Tab
        String pinText = tab.isPinned() ? "Unpin Tab" : "Pin Tab";
        MenuItem pinItem = new MenuItem(pinText);
        pinItem.setOnAction(e -> tab.setPinned(!tab.isPinned()));

        // Duplicate Tab
        MenuItem duplicateItem = new MenuItem("Duplicate Tab");
        duplicateItem.setOnAction(e -> duplicateTab(tab));

        // Separator
        SeparatorMenuItem sep2 = new SeparatorMenuItem();

        // Copy Path (if file exists)
        MenuItem copyPathItem = new MenuItem("Copy File Path");
        copyPathItem.setDisable(tab.getFile() == null);
        copyPathItem.setOnAction(e -> {
            if (tab.getFile() != null) {
                java.awt.Toolkit.getDefaultToolkit()
                    .getSystemClipboard()
                    .setContents(new java.awt.datatransfer.StringSelection(tab.getFile().getAbsolutePath()), null);
                statusBar.setStatus("Path copied to clipboard");
            }
        });

        // Open in File Explorer (if file exists)
        MenuItem openExplorerItem = new MenuItem("Open in File Explorer");
        openExplorerItem.setDisable(tab.getFile() == null);
        openExplorerItem.setOnAction(e -> {
            if (tab.getFile() != null && tab.getFile().exists()) {
                try {
                    java.awt.Desktop.getDesktop().open(tab.getFile().getParentFile());
                } catch (Exception ex) {
                    statusBar.setStatus("Could not open file explorer");
                }
            }
        });

        menu.getItems().addAll(
            closeItem, closeOtherItem, closeAllItem, closeRightItem,
            sep1,
            pinItem, duplicateItem,
            sep2,
            copyPathItem, openExplorerItem
        );

        menu.show(primaryStage.getScene().getWindow(), screenX, screenY);
    }

    /**
     * Closes all tabs except the specified one.
     *
     * @param keepTab the tab to keep open
     */
    public void closeOtherTabs(EditorTab keepTab) {
        java.util.List<EditorTab> tabsToClose = new java.util.ArrayList<>();
        for (Tab tab : tabPane.getTabs()) {
            if (tab instanceof EditorTab && tab != keepTab && !((EditorTab) tab).isPinned()) {
                tabsToClose.add((EditorTab) tab);
            }
        }
        for (EditorTab tab : tabsToClose) {
            closeTab(tab);
        }
    }

    /**
     * Closes all tabs to the right of the specified tab.
     *
     * @param referenceTab the reference tab
     */
    public void closeTabsToRight(EditorTab referenceTab) {
        int index = tabPane.getTabs().indexOf(referenceTab);
        if (index < 0) return;

        java.util.List<EditorTab> tabsToClose = new java.util.ArrayList<>();
        for (int i = index + 1; i < tabPane.getTabs().size(); i++) {
            Tab tab = tabPane.getTabs().get(i);
            if (tab instanceof EditorTab && !((EditorTab) tab).isPinned()) {
                tabsToClose.add((EditorTab) tab);
            }
        }
        for (EditorTab tab : tabsToClose) {
            closeTab(tab);
        }
    }

    /**
     * Duplicates the specified tab.
     *
     * @param tab the tab to duplicate
     */
    public void duplicateTab(EditorTab tab) {
        EditorTab copy = tab.duplicate();
        int index = tabPane.getTabs().indexOf(tab);
        tabPane.getTabs().add(index + 1, copy);
        tabPane.getSelectionModel().select(copy);
        setupAutoSaveForTab(copy);
        updateStatusBar();
    }

    /**
     * Reopens the most recently closed tab.
     */
    public void reopenClosedTab() {
        if (closedTabHistory.isEmpty()) {
            statusBar.setStatus("No closed tabs to reopen");
            return;
        }

        ClosedTabInfo info = closedTabHistory.pollFirst();
        EditorTab tab;
        if (info.file != null && info.file.exists()) {
            tab = new EditorTab(info.file, this);
        } else {
            tab = new EditorTab(info.title, this);
            tab.setDocumentText(info.content);
        }
        tab.setPinned(info.wasPinned);
        tabPane.getTabs().add(tab);
        tabPane.getSelectionModel().select(tab);
        setupAutoSaveForTab(tab);
        updateStatusBar();
        statusBar.setStatus("Reopened: " + tab.getTitle());
    }

    /**
     * Records a tab's state before closing for potential reopening.
     *
     * @param tab the tab being closed
     */
    private void recordClosedTab(EditorTab tab) {
        if (closedTabHistory.size() >= MAX_CLOSED_TAB_HISTORY) {
            closedTabHistory.pollLast();
        }
        closedTabHistory.addFirst(new ClosedTabInfo(
            tab.getDocumentText(),
            tab.getTitle(),
            tab.getFile(),
            tab.isPinned()
        ));
    }

    /**
     * Initializes the status bar.
     */
    private void initializeStatusBar() {
        statusBar = new StatusBar();
        rootLayout.setBottom(statusBar);
    }

    /**
     * Sets up global keyboard shortcuts.
     *
     * @param scene the scene to attach shortcuts to
     */
    private void setupKeyboardShortcuts(Scene scene) {
        // Ctrl+F for Find
        scene.getAccelerators().put(
            KeyCombination.keyCombination("Ctrl+F"),
            this::showFindDialog
        );

        // Ctrl+N for New
        scene.getAccelerators().put(
            KeyCombination.keyCombination("Ctrl+N"),
            this::createNewTab
        );

        // Ctrl+O for Open
        scene.getAccelerators().put(
            KeyCombination.keyCombination("Ctrl+O"),
            this::showOpenDialog
        );

        // Ctrl+S for Save
        scene.getAccelerators().put(
            KeyCombination.keyCombination("Ctrl+S"),
            this::saveCurrentFile
        );

        // Ctrl+Shift+S for Save As
        scene.getAccelerators().put(
            KeyCombination.keyCombination("Ctrl+Shift+S"),
            this::saveCurrentFileAs
        );

        // Ctrl+W to close current tab
        scene.getAccelerators().put(
            KeyCombination.keyCombination("Ctrl+W"),
            this::closeCurrentTab
        );

        // Ctrl++ for Zoom In
        scene.getAccelerators().put(
            KeyCombination.keyCombination("Ctrl+EQUALS"),
            this::zoomIn
        );

        // Ctrl+- for Zoom Out
        scene.getAccelerators().put(
            KeyCombination.keyCombination("Ctrl+MINUS"),
            this::zoomOut
        );

        // Ctrl+0 for Reset Zoom
        scene.getAccelerators().put(
            KeyCombination.keyCombination("Ctrl+DIGIT0"),
            this::resetZoom
        );

        // Ctrl+Shift+T for Reopen Closed Tab
        scene.getAccelerators().put(
            KeyCombination.keyCombination("Ctrl+Shift+T"),
            this::reopenClosedTab
        );

        // Ctrl+D for Duplicate Tab
        scene.getAccelerators().put(
            KeyCombination.keyCombination("Ctrl+D"),
            () -> {
                EditorTab tab = getCurrentTab();
                if (tab != null) duplicateTab(tab);
            }
        );

        // Ctrl+E for Export
        scene.getAccelerators().put(
            KeyCombination.keyCombination("Ctrl+E"),
            this::exportCurrentDocument
        );

        // Ctrl+M for Toggle Markdown Preview
        scene.getAccelerators().put(
            KeyCombination.keyCombination("Ctrl+M"),
            this::togglePreview
        );
    }

    /**
     * Toggles markdown preview for the current tab.
     */
    public void togglePreview() {
        EditorTab currentTab = getCurrentTab();
        if (currentTab != null) {
            currentTab.togglePreview();
            statusBar.setStatus(currentTab.isPreviewEnabled() ? "Preview enabled" : "Preview disabled");
        }
    }

    // ==================== Rich Text Formatting Methods ====================

    /**
     * Sets the font family for the current tab.
     */
    public void setFontFamily(String fontFamily) {
        EditorTab currentTab = getCurrentTab();
        if (currentTab != null) {
            currentTab.setFontFamily(fontFamily);
        }
    }

    /**
     * Sets the heading level for the current tab.
     */
    public void setHeadingLevel(int level) {
        EditorTab currentTab = getCurrentTab();
        if (currentTab != null) {
            currentTab.setHeadingLevel(level);
            String label = level == 0 ? "Normal" : "H" + level;
            statusBar.setStatus("Applied " + label);
        }
    }

    /**
     * Clears formatting from current selection.
     */
    public void clearFormatting() {
        EditorTab currentTab = getCurrentTab();
        if (currentTab != null) {
            currentTab.clearFormatting();
        }
    }

    /**
     * Gets list of available system fonts.
     */
    public java.util.List<String> getSystemFonts() {
        return EditorTab.getSystemFonts();
    }

    /**
     * Applies the theme (light/dark) to the scene.
     *
     * @param scene     the scene to style
     * @param darkMode  true for dark theme, false for light
     */
    private void applyTheme(Scene scene, boolean darkMode) {
        scene.getStylesheets().clear();

        String themeFile = darkMode ? "dark-theme.css" : "light-theme.css";
        String themePath = getClass().getResource("/com/mytexteditor/styles/" + themeFile).toExternalForm();

        scene.getStylesheets().add(themePath);

        // Add base styles
        String basePath = getClass().getResource("/com/mytexteditor/styles/base.css").toExternalForm();
        scene.getStylesheets().add(basePath);
    }

    /**
     * Toggles between day and night mode.
     */
    public void toggleTheme() {
        isDarkMode = !isDarkMode;
        applyTheme(primaryStage.getScene(), isDarkMode);
        statusBar.setTheme(isDarkMode ? "Dark" : "Light");
    }

    /**
     * Creates a new document tab.
     */
    public void createNewTab() {
        String title = "Untitled " + untitledCounter++;
        EditorTab tab = new EditorTab(title, this);
        tabPane.getTabs().add(tab);
        tabPane.getSelectionModel().select(tab);
        setupAutoSaveForTab(tab);
        updateStatusBar();
    }

    /**
     * Opens a file in a new tab.
     *
     * @param filePath the path to the file to open
     */
    public void openFile(String filePath) {
        File file = new File(filePath);
        if (file.exists() && file.isFile()) {
            openFile(file);
        }
    }

    /**
     * Opens a file in a new tab.
     *
     * @param file the file to open
     */
    public void openFile(File file) {
        // Check if file is already open
        for (Tab tab : tabPane.getTabs()) {
            if (tab instanceof EditorTab) {
                EditorTab editorTab = (EditorTab) tab;
                if (file.equals(editorTab.getFile())) {
                    tabPane.getSelectionModel().select(tab);
                    return;
                }
            }
        }

        EditorTab tab = new EditorTab(file, this);
        tabPane.getTabs().add(tab);
        tabPane.getSelectionModel().select(tab);
        setupAutoSaveForTab(tab);
        updateStatusBar();
    }

    /**
     * Shows the open file dialog.
     */
    public void showOpenDialog() {
        fileChooser.setTitle("Open File");
        File file = fileChooser.showOpenDialog(primaryStage);
        if (file != null) {
            openFile(file);
        }
    }

    /**
     * Saves the current file.
     */
    public void saveCurrentFile() {
        EditorTab currentTab = getCurrentTab();
        if (currentTab != null) {
            if (currentTab.getFile() == null) {
                saveCurrentFileAs();
            } else {
                currentTab.save();
                updateStatusBar();
            }
        }
    }

    /**
     * Shows the save as dialog for the current file.
     */
    public void saveCurrentFileAs() {
        EditorTab currentTab = getCurrentTab();
        if (currentTab != null) {
            fileChooser.setTitle("Save File As");
            File file = fileChooser.showSaveDialog(primaryStage);
            if (file != null) {
                currentTab.saveAs(file);
                updateStatusBar();
            }
        }
    }

    /**
     * Exports the current document to a user-selected format.
     */
    public void exportCurrentDocument() {
        if (exportManager == null) {
            exportManager = new ExportManager(this);
        }
        exportManager.exportCurrentDocument();
    }

    /**
     * Inserts an image into the current document.
     */
    public void insertImage() {
        if (imageInsertManager == null) {
            imageInsertManager = new ImageInsertManager(this);
        }
        imageInsertManager.insertImage();
    }

    /**
     * Closes the current tab, prompting to save if modified.
     */
    public void closeCurrentTab() {
        EditorTab currentTab = getCurrentTab();
        if (currentTab != null) {
            closeTab(currentTab);
        }
    }

    /**
     * Closes a specific tab, prompting to save if modified.
     *
     * @param tab the tab to close
     * @return true if the tab was closed, false if cancelled
     */
    public boolean closeTab(EditorTab tab) {
        if (tab.isPinned()) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Pinned Tab");
            alert.setHeaderText(tab.getTitle() + " is pinned");
            alert.setContentText("Unpin this tab to close it?");
            alert.getButtonTypes().setAll(new ButtonType("Unpin and Close"), new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE));
            Optional<ButtonType> result = alert.showAndWait();
            if (result.isEmpty() || result.get().getText().equals("Cancel")) {
                return false;
            }
            tab.setPinned(false);
        }

        if (tab.isModified()) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Unsaved Changes");
            alert.setHeaderText("Save changes to " + tab.getTitle() + "?");
            alert.setContentText("Your changes will be lost if you don't save them.");

            ButtonType saveButton = new ButtonType("Save");
            ButtonType dontSaveButton = new ButtonType("Don't Save");
            ButtonType cancelButton = new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);

            alert.getButtonTypes().setAll(saveButton, dontSaveButton, cancelButton);

            Optional<ButtonType> result = alert.showAndWait();
            if (result.isPresent()) {
                if (result.get() == saveButton) {
                    saveCurrentFile();
                    if (tab.isModified()) {
                        return false; // Save failed or cancelled
                    }
                } else if (result.get() == cancelButton) {
                    return false;
                }
            }
        }

        // Record tab for potential reopening
        recordClosedTab(tab);

        tabPane.getTabs().remove(tab);

        // If no tabs remain, create a new one
        if (tabPane.getTabs().isEmpty()) {
            createNewTab();
        }

        updateStatusBar();
        return true;
    }

    /**
     * Closes all tabs, prompting to save modified documents.
     *
     * @return true if all tabs were closed, false if cancelled
     */
    public boolean closeAllTabs() {
        while (!tabPane.getTabs().isEmpty()) {
            EditorTab tab = (EditorTab) tabPane.getTabs().get(0);
            if (!closeTab(tab)) {
                return false;
            }
        }
        return true;
    }

    /**
     * Gets the currently active tab.
     *
     * @return the current EditorTab, or null if none selected
     */
    public EditorTab getCurrentTab() {
        Tab selectedTab = tabPane.getSelectionModel().getSelectedItem();
        if (selectedTab instanceof EditorTab) {
            return (EditorTab) selectedTab;
        }
        return null;
    }

    /**
     * Shows the find dialog.
     */
    public void showFindDialog() {
        if (findDialog == null) {
            findDialog = new FindDialog(this);
        }
        findDialog.show();
    }

    /**
     * Finds the next occurrence of the search text.
     *
     * @param searchText the text to search for
     * @param caseSensitive whether the search is case sensitive
     * @param useRegex whether to treat searchText as a regular expression
     * @return true if found, false otherwise
     */
    public boolean findNext(String searchText, boolean caseSensitive, boolean useRegex) {
        EditorTab currentTab = getCurrentTab();
        if (currentTab != null) {
            return currentTab.findNext(searchText, caseSensitive, useRegex);
        }
        return false;
    }

    /**
     * Finds the previous occurrence of the search text.
     *
     * @param searchText the text to search for
     * @param caseSensitive whether the search is case sensitive
     * @param useRegex whether to treat searchText as a regular expression
     * @return true if found, false otherwise
     */
    public boolean findPrevious(String searchText, boolean caseSensitive, boolean useRegex) {
        EditorTab currentTab = getCurrentTab();
        if (currentTab != null) {
            return currentTab.findPrevious(searchText, caseSensitive, useRegex);
        }
        return false;
    }

    /**
     * Highlights all occurrences of the search pattern in the document.
     *
     * @param searchText the text or pattern to search for
     * @param caseSensitive whether the search is case sensitive
     * @param useRegex whether to treat searchText as a regular expression
     * @return the number of occurrences highlighted
     */
    public int highlightAll(String searchText, boolean caseSensitive, boolean useRegex) {
        EditorTab currentTab = getCurrentTab();
        if (currentTab != null) {
            return currentTab.highlightAll(searchText, caseSensitive, useRegex);
        }
        return 0;
    }

    /**
     * Replaces the next occurrence of the search text with the replacement text.
     *
     * @param searchText the text to search for
     * @param replacement the replacement text
     * @param caseSensitive whether the search is case sensitive
     * @param useRegex whether to treat searchText as a regular expression
     * @return true if replaced, false otherwise
     */
    public boolean replaceNext(String searchText, String replacement, boolean caseSensitive, boolean useRegex) {
        EditorTab currentTab = getCurrentTab();
        if (currentTab != null) {
            boolean replaced = currentTab.replaceNext(searchText, replacement, caseSensitive, useRegex);
            if (replaced) {
                updateStatusBar();
            }
            return replaced;
        }
        return false;
    }

    /**
     * Replaces all occurrences of the search text with the replacement text.
     *
     * @param searchText the text to search for
     * @param replacement the replacement text
     * @param caseSensitive whether the search is case sensitive
     * @param useRegex whether to treat searchText as a regular expression
     * @return the number of replacements made
     */
    public int replaceAll(String searchText, String replacement, boolean caseSensitive, boolean useRegex) {
        EditorTab currentTab = getCurrentTab();
        if (currentTab != null) {
            int count = currentTab.replaceAll(searchText, replacement, caseSensitive, useRegex);
            if (count > 0) {
                updateStatusBar();
            }
            return count;
        }
        return 0;
    }

    /**
     * Zooms in on the current document.
     */
    public void zoomIn() {
        EditorTab currentTab = getCurrentTab();
        if (currentTab != null) {
            currentTab.zoomIn();
            updateStatusBar();
        }
    }

    /**
     * Zooms out on the current document.
     */
    public void zoomOut() {
        EditorTab currentTab = getCurrentTab();
        if (currentTab != null) {
            currentTab.zoomOut();
            updateStatusBar();
        }
    }

    /**
     * Resets zoom to default level.
     */
    public void resetZoom() {
        EditorTab currentTab = getCurrentTab();
        if (currentTab != null) {
            currentTab.resetZoom();
            updateStatusBar();
        }
    }

    /**
     * Undoes the last action in the current document.
     */
    public void undo() {
        EditorTab currentTab = getCurrentTab();
        if (currentTab != null) {
            currentTab.undo();
        }
    }

    /**
     * Redoes the last undone action in the current document.
     */
    public void redo() {
        EditorTab currentTab = getCurrentTab();
        if (currentTab != null) {
            currentTab.redo();
        }
    }

    /**
     * Cuts the selected text in the current document.
     */
    public void cut() {
        EditorTab currentTab = getCurrentTab();
        if (currentTab != null) {
            currentTab.cut();
        }
    }

    /**
     * Copies the selected text in the current document.
     */
    public void copy() {
        EditorTab currentTab = getCurrentTab();
        if (currentTab != null) {
            currentTab.copy();
        }
    }

    /**
     * Pastes text into the current document.
     */
    public void paste() {
        EditorTab currentTab = getCurrentTab();
        if (currentTab != null) {
            currentTab.paste();
        }
    }

    /**
     * Selects all text in the current document.
     */
    public void selectAll() {
        EditorTab currentTab = getCurrentTab();
        if (currentTab != null) {
            currentTab.selectAll();
        }
    }

    /**
     * Updates the status bar with current document information.
     */
    public void updateStatusBar() {
        EditorTab currentTab = getCurrentTab();
        if (currentTab != null) {
            statusBar.update(currentTab);
        } else {
            statusBar.clear();
        }
        // Update tab count
        statusBar.setTabCount(tabPane.getTabs().size());
    }

    /**
     * Updates the highlight color for all tabs based on settings.
     */
    public void updateHighlightColor() {
        String color = settings.getHighlightColor();
        for (Tab tab : tabPane.getTabs()) {
            if (tab instanceof EditorTab) {
                ((EditorTab) tab).updateHighlightColor(color);
            }
        }
    }

    /**
     * Gets the primary stage.
     *
     * @return the primary stage
     */
    public Stage getPrimaryStage() {
        return primaryStage;
    }

    /**
     * Checks if dark mode is currently active.
     *
     * @return true if dark mode is active
     */
    public boolean isDarkMode() {
        return isDarkMode;
    }

    /**
     * Shows the settings dialog.
     */
    public void showSettingsDialog() {
        if (settingsDialog == null) {
            settingsDialog = new SettingsDialog(this);
        }
        settingsDialog.show();
    }

    /**
     * Updates auto-save settings based on current configuration.
     */
    public void updateAutoSaveSettings() {
        // Clear existing timers
        for (PauseTransition timer : autoSaveTimers.values()) {
            timer.stop();
        }
        autoSaveTimers.clear();

        // Re-setup auto-save for all tabs if enabled
        if (settings.isAutoSaveEnabled()) {
            for (Tab tab : tabPane.getTabs()) {
                if (tab instanceof EditorTab) {
                    setupAutoSaveForTab((EditorTab) tab);
                }
            }
        }
    }

    /**
     * Sets up auto-save for a specific tab.
     *
     * @param tab the tab to setup auto-save for
     */
    private void setupAutoSaveForTab(EditorTab tab) {
        if (!settings.isAutoSaveEnabled()) {
            return;
        }

        // Remove existing timer if any
        PauseTransition existingTimer = autoSaveTimers.remove(tab);
        if (existingTimer != null) {
            existingTimer.stop();
        }

        // Create new timer
        PauseTransition timer = new PauseTransition(Duration.millis(settings.getAutoSaveInterval()));
        timer.setOnFinished(e -> autoSave(tab));

        // Setup text change listener
        tab.getCodeArea().textProperty().addListener((obs, oldText, newText) -> {
            if (tab.isModified()) {
                timer.stop();
                timer.playFromStart();
            }
        });

        autoSaveTimers.put(tab, timer);
    }

    /**
     * Performs auto-save for the given tab.
     *
     * @param tab the tab to auto-save
     */
    private void autoSave(EditorTab tab) {
        if (tab.isModified() && tab.getFile() != null) {
            Platform.runLater(() -> {
                tab.save();
                updateStatusBar();
                statusBar.setStatus("Auto-saved");
            });
        }
    }

    /**
     * Called during application shutdown.
     */
    public void shutdown() {
        // Stop all auto-save timers
        for (PauseTransition timer : autoSaveTimers.values()) {
            timer.stop();
        }
        autoSaveTimers.clear();
    }
}
