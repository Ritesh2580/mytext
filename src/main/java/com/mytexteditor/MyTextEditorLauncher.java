package com.mytexteditor;

/**
 * Launcher class for MyText Editor.
 * This class serves as the entry point for the application when packaged as a JAR.
 * It works around the JavaFX module system restrictions by NOT extending Application.
 */
public class MyTextEditorLauncher {
    public static void main(String[] args) {
        MyTextEditor.main(args);
    }
}
