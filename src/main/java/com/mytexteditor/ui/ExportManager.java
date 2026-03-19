package com.mytexteditor.ui;

import javafx.stage.FileChooser;

import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

/**
 * ExportManager handles exporting documents to various formats.
 *
 * <p>Supported export formats:</p>
 * <ul>
 *   <li>Plain Text (.txt)</li>
 *   <li>HTML (.html)</li>
 *   <li>Markdown (.md)</li>
 *   <li>Rich Text Format (.rtf)</li>
 * </ul>
 *
 * @see EditorTab
 */
public class ExportManager {

    private final EditorWindow editorWindow;
    private final FileChooser fileChooser;

    /**
     * Constructs the export manager.
     *
     * @param editorWindow reference to the parent window
     */
    public ExportManager(EditorWindow editorWindow) {
        this.editorWindow = editorWindow;
        this.fileChooser = new FileChooser();
        setupFileChooser();
    }

    /**
     * Sets up the file chooser with export formats.
     */
    private void setupFileChooser() {
        fileChooser.getExtensionFilters().addAll(
            new FileChooser.ExtensionFilter("Text Files", "*.txt"),
            new FileChooser.ExtensionFilter("HTML Files", "*.html"),
            new FileChooser.ExtensionFilter("Markdown Files", "*.md"),
            new FileChooser.ExtensionFilter("Rich Text Format", "*.rtf"),
            new FileChooser.ExtensionFilter("All Files", "*.*")
        );
    }

    /**
     * Exports the current document to a user-selected format.
     */
    public void exportCurrentDocument() {
        EditorTab currentTab = editorWindow.getCurrentTab();
        if (currentTab == null) {
            return;
        }

        fileChooser.setTitle("Export Document");
        // Suggest filename based on current tab
        String baseName = currentTab.getTitle().replaceAll("[*\\s]", "");
        fileChooser.setInitialFileName(baseName + ".txt");

        File file = fileChooser.showSaveDialog(editorWindow.getPrimaryStage());
        if (file != null) {
            String filename = file.getName().toLowerCase();
            try {
                if (filename.endsWith(".html") || filename.endsWith(".htm")) {
                    exportAsHtml(currentTab, file);
                } else if (filename.endsWith(".md") || filename.endsWith(".markdown")) {
                    exportAsMarkdown(currentTab, file);
                } else if (filename.endsWith(".rtf")) {
                    exportAsRtf(currentTab, file);
                } else {
                    exportAsPlainText(currentTab, file);
                }
                editorWindow.updateStatusBar();
            } catch (IOException e) {
                showError("Export Failed", "Could not export file: " + e.getMessage());
            }
        }
    }

    /**
     * Exports the document as plain text.
     *
     * @param tab  the tab to export
     * @param file the target file
     */
    public void exportAsPlainText(EditorTab tab, File file) throws IOException {
        writeToFile(file, tab.getDocumentText());
    }

    /**
     * Exports the document as HTML with basic styling.
     *
     * @param tab  the tab to export
     * @param file the target file
     */
    public void exportAsHtml(EditorTab tab, File file) throws IOException {
        StringBuilder html = new StringBuilder();
        html.append("<!DOCTYPE html>\n");
        html.append("<html lang=\"en\">\n");
        html.append("<head>\n");
        html.append("  <meta charset=\"UTF-8\">\n");
        html.append("  <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\n");
        html.append("  <title>").append(escapeHtml(tab.getTitle())).append("</title>\n");
        html.append("  <style>\n");
        html.append("    body {\n");
        html.append("      font-family: 'Consolas', 'Monaco', 'Courier New', monospace;\n");
        html.append("      font-size: 14px;\n");
        html.append("      line-height: 1.6;\n");
        html.append("      margin: 20px;\n");
        html.append("      background-color: #f5f5f5;\n");
        html.append("    }\n");
        html.append("    pre {\n");
        html.append("      background-color: white;\n");
        html.append("      padding: 20px;\n");
        html.append("      border-radius: 8px;\n");
        html.append("      box-shadow: 0 2px 4px rgba(0,0,0,0.1);\n");
        html.append("      overflow-x: auto;\n");
        html.append("      white-space: pre-wrap;\n");
        html.append("      word-wrap: break-word;\n");
        html.append("    }\n");
        html.append("    h1 { color: #1976d2; border-bottom: 2px solid #1976d2; padding-bottom: 10px; }\n");
        html.append("  </style>\n");
        html.append("</head>\n");
        html.append("<body>\n");
        html.append("  <h1>").append(escapeHtml(tab.getTitle())).append("</h1>\n");
        html.append("  <pre>").append(escapeHtml(tab.getDocumentText())).append("</pre>\n");
        html.append("</body>\n");
        html.append("</html>\n");

        writeToFile(file, html.toString());
    }

    /**
     * Exports the document as Markdown.
     *
     * @param tab  the tab to export
     * @param file the target file
     */
    public void exportAsMarkdown(EditorTab tab, File file) throws IOException {
        StringBuilder md = new StringBuilder();
        md.append("# ").append(tab.getTitle()).append("\n\n");
        md.append("```\n");
        md.append(tab.getDocumentText());
        if (!tab.getDocumentText().endsWith("\n")) {
            md.append("\n");
        }
        md.append("```\n");
        writeToFile(file, md.toString());
    }

    /**
     * Exports the document as Rich Text Format.
     *
     * @param tab  the tab to export
     * @param file the target file
     */
    public void exportAsRtf(EditorTab tab, File file) throws IOException {
        StringBuilder rtf = new StringBuilder();
        rtf.append("{\\rtf1\\ansi\\deff0\n");
        rtf.append("{\\fonttbl{\\f0\\fmodern Consolas;}}\n");
        rtf.append("\\f0\\fs28\n"); // 14pt font (28 half-points)

        String text = tab.getDocumentText();
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == '\n') {
                rtf.append("\\par\n");
            } else if (c == '\\' || c == '{' || c == '}') {
                rtf.append("\\").append(c);
            } else if (c > 127) {
                rtf.append("\\u").append((int) c).append("?");
            } else {
                rtf.append(c);
            }
        }
        rtf.append("}");

        writeToFile(file, rtf.toString());
    }

    /**
     * Writes content to a file.
     */
    private void writeToFile(File file, String content) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(file.toPath(), StandardCharsets.UTF_8)) {
            writer.write(content);
        }
    }

    /**
     * Escapes HTML special characters.
     */
    private String escapeHtml(String text) {
        if (text == null) return "";
        return text.replace("&", "&amp;")
                   .replace("<", "&lt;")
                   .replace(">", "&gt;")
                   .replace("\"", "&quot;")
                   .replace("'", "&#39;");
    }

    /**
     * Shows an error dialog.
     */
    private void showError(String title, String message) {
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(
            javafx.scene.control.Alert.AlertType.ERROR
        );
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    /**
     * Gets the file chooser for advanced export scenarios.
     */
    public FileChooser getFileChooser() {
        return fileChooser;
    }
}
