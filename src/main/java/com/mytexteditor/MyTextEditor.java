package com.mytexteditor;

import com.mytexteditor.ui.EditorWindow;
import javafx.application.Application;
import javafx.stage.Stage;

/**
 * MyText Editor - A modern multi-tab text editor built with JavaFX.
 *
 * <p>This is the main entry point for the application. It initializes the JavaFX
 * application and launches the primary editor window.</p>
 *
 * <h2>Features (Initial Release)</h2>
 * <ul>
 *   <li>Multi-tab document interface</li>
 *   <li>Create, open, and save files</li>
 *   <li>Support for multiple file formats (TXT, MD, JAVA, XML, JSON, etc.)</li>
 *   <li>Night mode / Day mode toggle</li>
 *   <li>Find text within documents</li>
 *   <li>Zoom in/out functionality</li>
 *   <li>Undo/Redo support</li>
 * </ul>
 *
 * <h2>Architecture</h2>
 * <p>The application follows a modular architecture:</p>
 * <ul>
 *   <li>{@link EditorWindow} - Main application window and controller</li>
 *   <li>{@link com.mytexteditor.ui.EditorTab} - Individual document tab</li>
 *   <li>{@link com.mytexteditor.ui.EditorMenuBar} - Application menu bar</li>
 *   <li>{@link com.mytexteditor.ui.EditorToolBar} - Quick access toolbar</li>
 *   <li>{@link com.mytexteditor.ui.FindDialog} - Find functionality dialog</li>
 * </ul>
 *
 * @author MyText Editor Team
 * @version 1.0.0
 */
public class MyTextEditor extends Application {

    /**
     * Application version
     */
    public static final String VERSION = "1.0.0";

    /**
     * Application name
     */
    public static final String APP_NAME = "MyText Editor";

    /**
     * Default window width
     */
    private static final double DEFAULT_WIDTH = 1200;

    /**
     * Default window height
     */
    private static final double DEFAULT_HEIGHT = 800;

    /**
     * The main editor window instance
     */
    private EditorWindow editorWindow;

    /**
     * JavaFX application entry point.
     *
     * @param primaryStage the primary stage for this application
     * @throws Exception if the application cannot be started
     */
    @Override
    public void start(Stage primaryStage) throws Exception {
        editorWindow = new EditorWindow(primaryStage);
        editorWindow.initialize(DEFAULT_WIDTH, DEFAULT_HEIGHT);

        // Handle command line arguments (open files)
        getParameters().getRaw().forEach(editorWindow::openFile);
    }

    /**
     * Called when the application is about to stop.
     * Ensures all documents are properly handled before closing.
     */
    @Override
    public void stop() {
        if (editorWindow != null) {
            editorWindow.shutdown();
        }
    }

    /**
     * Standard Java entry point.
     *
     * @param args command line arguments - file paths to open
     */
    public static void main(String[] args) {
        launch(args);
    }
}
