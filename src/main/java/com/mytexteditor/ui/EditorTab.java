package com.mytexteditor.ui;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.geometry.Orientation;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.SplitPane;
import javafx.scene.control.Tab;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;
import org.fxmisc.flowless.VirtualizedScrollPane;
import org.fxmisc.richtext.CodeArea;
import org.fxmisc.richtext.LineNumberFactory;
import org.fxmisc.richtext.model.StyleSpan;
import org.fxmisc.richtext.model.StyleSpans;
import org.fxmisc.richtext.model.StyleSpansBuilder;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;
import java.util.stream.Collectors;

/**
 * EditorTab represents a single document tab in the editor.
 *
 * <p>Each tab contains a {@link CodeArea} for text editing with features like:
 * <ul>
 *   <li>Line numbers</li>
 *   <li>Syntax highlighting (basic)</li>
 *   <li>Undo/Redo support</li>
 *   <li>Find/Replace functionality</li>
 *   <li>Zoom support</li>
 * </ul>
 *
 * <p>The tab tracks its modification state and file association, updating its
 * title to reflect unsaved changes with an asterisk (*).</p>
 *
 * @see EditorWindow
 * @see CodeArea
 */
public class EditorTab extends Tab {

    /**
     * The code editor component
     */
    private final CodeArea codeArea;

    /**
     * Scroll pane containing the code area
     */
    private final VirtualizedScrollPane<CodeArea> scrollPane;

    /**
     * Reference to the parent window
     */
    private final EditorWindow editorWindow;

    /**
     * The file associated with this tab (null for new untitled documents)
     */
    private File file;

    /**
     * Property tracking whether the document has unsaved changes
     */
    private final BooleanProperty modified = new SimpleBooleanProperty(false);

    /**
     * The base title of the tab (filename without modification indicator)
     */
    private String baseTitle;

    /**
     * Current zoom level (1.0 = 100%)
     */
    private double zoomLevel = 1.0;

    /**
     * Minimum zoom level allowed
     */
    private static final double MIN_ZOOM = 0.5;

    /**
     * Maximum zoom level allowed
     */
    private static final double MAX_ZOOM = 3.0;

    /**
     * Zoom increment/decrement step
     */
    private static final double ZOOM_STEP = 0.1;

    /**
     * Base font size in pixels
     */
    private static final double BASE_FONT_SIZE = 14;

    /**
     * Current search position for find functionality
     */
    private int currentSearchPosition = 0;

    /**
     * List of highlighted ranges (start, end pairs)
     */
    private final List<int[]> highlightedRanges = new ArrayList<>();

    /**
     * Current highlight color (hex format)
     */
    private String currentHighlightColor = "#ffeb3b";

    /**
     * Property tracking whether the tab is pinned
     */
    private final BooleanProperty pinned = new SimpleBooleanProperty(false);

    /**
     * Tab graphic container for pin indicator
     */
    private HBox tabGraphic;

    /**
     * Pin icon label
     */
    private Label pinLabel;

    /**
     * Property tracking whether markdown preview is enabled
     */
    private final BooleanProperty previewEnabled = new SimpleBooleanProperty(false);

    /**
     * Split pane for editor/preview layout
     */
    private SplitPane contentSplitPane;

    /**
     * WebView for markdown preview
     */
    private WebView previewWebView;

    /**
     * WebEngine for preview rendering
     */
    private WebEngine previewWebEngine;

    /**
     * Current font family for rich text editing
     */
    private String currentFontFamily = "Consolas";

    /**
     * Current heading level (0 = normal, 1-3 = H1-H3)
     */
    private int currentHeadingLevel = 0;

    /**
     * Style class prefix for dynamic fonts
     */
    private static final String FONT_CLASS_PREFIX = "font-";

    /**
     * Style class prefix for headings
     */
    private static final String HEADING_CLASS_PREFIX = "heading-";

    /**
     * Creates a new untitled document tab.
     *
     * @param title        the initial title for the tab
     * @param editorWindow reference to the parent window
     */
    public EditorTab(String title, EditorWindow editorWindow) {
        this.editorWindow = editorWindow;
        this.baseTitle = title;
        this.file = null;

        // Create the code area
        codeArea = new CodeArea();
        setupCodeArea();

        // Create scroll pane
        scrollPane = new VirtualizedScrollPane<>(codeArea);

        // Set up the tab content (split pane for optional preview)
        setupContentPane();

        // Set up modification tracking
        setupModificationTracking();

        // Set up tab graphic with pin support
        setupTabGraphic();

        // Update the title
        updateTitle();
    }

    /**
     * Sets up the content pane with optional split view for preview.
     */
    private void setupContentPane() {
        // Create preview WebView
        previewWebView = new WebView();
        previewWebEngine = previewWebView.getEngine();
        previewWebView.setPrefWidth(400);

        // Create split pane (editor on left, preview on right)
        contentSplitPane = new SplitPane();
        contentSplitPane.setOrientation(Orientation.HORIZONTAL);
        contentSplitPane.getItems().add(scrollPane);
        contentSplitPane.setDividerPositions(1.0); // Start with preview hidden

        // Set up the tab content
        setContent(contentSplitPane);

        // Listen for preview toggle
        previewEnabled.addListener((obs, oldVal, newVal) -> {
            if (newVal) {
                enablePreview();
            } else {
                disablePreview();
            }
        });
    }

    /**
     * Enables markdown preview mode.
     */
    private void enablePreview() {
        // Add preview to split pane if not already present
        if (!contentSplitPane.getItems().contains(previewWebView)) {
            contentSplitPane.getItems().add(previewWebView);
        }
        // Adjust divider to show both
        contentSplitPane.setDividerPositions(0.5);
        // Initial render
        updatePreview();
    }

    /**
     * Disables markdown preview mode.
     */
    private void disablePreview() {
        contentSplitPane.getItems().remove(previewWebView);
        contentSplitPane.setDividerPositions(1.0);
    }

    /**
     * Toggles markdown preview mode on/off.
     */
    public void togglePreview() {
        setPreviewEnabled(!isPreviewEnabled());
    }

    /**
     * Checks if preview is enabled.
     */
    public boolean isPreviewEnabled() {
        return previewEnabled.get();
    }

    /**
     * Sets preview enabled state.
     */
    public void setPreviewEnabled(boolean enabled) {
        previewEnabled.set(enabled);
    }

    /**
     * Gets the preview enabled property.
     */
    public BooleanProperty previewEnabledProperty() {
        return previewEnabled;
    }

    /**
     * Updates the markdown preview with current document content.
     */
    public void updatePreview() {
        if (previewEnabled.get() && previewWebEngine != null) {
            String markdown = codeArea.getText();
            String html = renderMarkdownToHtml(markdown);
            previewWebEngine.loadContent(html);
        }
    }

    /**
     * Renders markdown text to HTML for preview.
     */
    private String renderMarkdownToHtml(String markdown) {
        if (markdown == null) markdown = "";

        StringBuilder html = new StringBuilder();
        html.append("<!DOCTYPE html><html><head>");
        html.append("<style>");
        html.append("body{font-family:-apple-system,BlinkMacSystemFont,'Segoe UI',Roboto,sans-serif;");
        html.append("font-size:14px;line-height:1.6;padding:20px;margin:0;}");
        html.append("h1,h2,h3{margin-top:24px;margin-bottom:16px;font-weight:600;}");
        html.append("h1{font-size:2em;border-bottom:1px solid #eee;padding-bottom:0.3em;}");
        html.append("h2{font-size:1.5em;border-bottom:1px solid #eee;padding-bottom:0.3em;}");
        html.append("h3{font-size:1.25em;}");
        html.append("code{background:#f6f8fa;padding:0.2em 0.4em;border-radius:3px;");
        html.append("font-family:'Consolas','Monaco',monospace;font-size:85%;}");
        html.append("pre{background:#f6f8fa;padding:16px;border-radius:6px;overflow-x:auto;}");
        html.append("pre code{background:none;padding:0;}");
        html.append("blockquote{border-left:4px solid #dfe2e5;margin:0;padding:0 16px;color:#6a737d;}");
        html.append("ul,ol{padding-left:2em;}li{margin:0.25em 0;}");
        html.append("a{color:#0366d6;text-decoration:none;}a:hover{text-decoration:underline;}");
        html.append("hr{border:0;border-top:1px solid #e1e4e8;margin:24px 0;}");
        html.append("strong{font-weight:600;}em{font-style:italic;}");
        html.append("</style></head><body>");

        html.append(renderMarkdownContent(markdown));

        html.append("</body></html>");
        return html.toString();
    }

    /**
     * Renders markdown content blocks.
     */
    private String renderMarkdownContent(String markdown) {
        StringBuilder html = new StringBuilder();
        String[] lines = markdown.split("\n", -1);
        boolean inCodeBlock = false;
        boolean inList = false;
        StringBuilder codeBlock = new StringBuilder();

        for (String line : lines) {
            // Code blocks
            if (line.startsWith("```")) {
                if (inCodeBlock) {
                    html.append("<pre><code>").append(escapeHtml(codeBlock.toString()));
                    html.append("</code></pre>\n");
                    codeBlock = new StringBuilder();
                    inCodeBlock = false;
                } else {
                    inCodeBlock = true;
                }
                continue;
            }
            if (inCodeBlock) {
                codeBlock.append(line).append("\n");
                continue;
            }

            // Headers
            if (line.matches("^#{1,6}\\s+.*")) {
                if (inList) { html.append("</ul>\n"); inList = false; }
                int level = Math.min(6, line.replaceAll("[^#].*", "").length());
                String text = line.replaceFirst("^#{1,6}\\s+", "");
                html.append("<h").append(level).append(">");
                html.append(renderInline(text)).append("</h").append(level).append(">\n");
                continue;
            }

            // Horizontal rules
            if (line.matches("^[-*_]{3,}\\s*$")) {
                if (inList) { html.append("</ul>\n"); inList = false; }
                html.append("<hr>\n");
                continue;
            }

            // Unordered lists
            if (line.matches("^\\s*[-*+]\\s+.*")) {
                if (!inList) { html.append("<ul>\n"); inList = true; }
                String text = line.replaceFirst("^\\s*[-*+]\\s+", "");
                html.append("<li>").append(renderInline(text)).append("</li>\n");
                continue;
            }

            // End list on empty line
            if (inList && line.trim().isEmpty()) {
                html.append("</ul>\n");
                inList = false;
                continue;
            }

            // Blockquotes
            if (line.startsWith(">")) {
                if (inList) { html.append("</ul>\n"); inList = false; }
                html.append("<blockquote>").append(renderInline(line.substring(1).trim()));
                html.append("</blockquote>\n");
                continue;
            }

            // Regular paragraph
            if (inList) { html.append("</ul>\n"); inList = false; }
            if (!line.trim().isEmpty()) {
                html.append("<p>").append(renderInline(line)).append("</p>\n");
            } else {
                html.append("<br>\n");
            }
        }

        if (inList) html.append("</ul>\n");
        if (inCodeBlock && codeBlock.length() > 0) {
            html.append("<pre><code>").append(escapeHtml(codeBlock.toString()));
            html.append("</code></pre>\n");
        }

        return html.toString();
    }

    /**
     * Renders inline markdown elements.
     */
    private String renderInline(String text) {
        text = escapeHtml(text);
        text = text.replaceAll("`([^`]+)`", "<code>$1</code>");
        text = text.replaceAll("\\*\\*\\*([^*]+)\\*\\*\\*", "<strong><em>$1</em></strong>");
        text = text.replaceAll("___([^_]+)___", "<strong><em>$1</em></strong>");
        text = text.replaceAll("\\*\\*([^*]+)\\*\\*", "<strong>$1</strong>");
        text = text.replaceAll("__([^_]+)__", "<strong>$1</strong>");
        text = text.replaceAll("\\*([^*]+)\\*", "<em>$1</em>");
        text = text.replaceAll("_([^_]+)_", "<em>$1</em>");
        text = text.replaceAll("~~([^~]+)~~", "<del>$1</del>");
        text = text.replaceAll("\\[([^\\]]+)\\]\\(([^)]+)\\)", "<a href=\"$2\">$1</a>");
        text = text.replaceAll("(https?://[^\\s<]+)", "<a href=\"$1\">$1</a>");
        return text;
    }

    /**
     * Escapes HTML special characters.
     */
    private String escapeHtml(String text) {
        if (text == null) return "";
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                   .replace("\"", "&quot;").replace("'", "&#39;");
    }

    // ==================== Rich Text Formatting Methods ====================

    /**
     * Gets all available system font families.
     */
    public static java.util.List<String> getSystemFonts() {
        return javafx.scene.text.Font.getFamilies();
    }

    /**
     * Gets the current font family.
     */
    public String getFontFamily() {
        return currentFontFamily;
    }

    /**
     * Sets the current font family and applies to selection or new text.
     *
     * @param fontFamily the font family name (e.g., "Arial", "Consolas")
     */
    public void setFontFamily(String fontFamily) {
        if (fontFamily == null || fontFamily.isEmpty()) {
            fontFamily = "Consolas";
        }
        this.currentFontFamily = fontFamily;

        // Apply to current selection if any
        if (codeArea.getSelection().getLength() > 0) {
            applyFontToSelection(fontFamily);
        }
        // Font for new text is handled in text change listener via currentFontFamily
    }

    /**
     * Applies the specified font to the current selection.
     */
    private void applyFontToSelection(String fontFamily) {
        int start = codeArea.getSelection().getStart();
        int end = codeArea.getSelection().getEnd();
        if (start < end) {
            applyStyleToRange(start, end, fontFamily, currentHeadingLevel);
        }
    }

    /**
     * Gets the current heading level (0 = normal, 1-3 = H1-H3).
     */
    public int getHeadingLevel() {
        return currentHeadingLevel;
    }

    /**
     * Sets the heading level for the current paragraph or selection.
     *
     * @param level 0 = normal, 1 = H1, 2 = H2, 3 = H3
     */
    public void setHeadingLevel(int level) {
        this.currentHeadingLevel = Math.max(0, Math.min(3, level));

        // Apply to current paragraph (from start of line to end)
        applyHeadingToCurrentParagraph();
    }

    /**
     * Applies heading style to the current paragraph.
     */
    private void applyHeadingToCurrentParagraph() {
        String text = codeArea.getText();
        int caretPos = codeArea.getCaretPosition();

        // Find start of current line
        int lineStart = caretPos;
        while (lineStart > 0 && text.charAt(lineStart - 1) != '\n') {
            lineStart--;
        }

        // Find end of current line
        int lineEnd = caretPos;
        while (lineEnd < text.length() && text.charAt(lineEnd) != '\n') {
            lineEnd++;
        }

        applyStyleToRange(lineStart, lineEnd, currentFontFamily, currentHeadingLevel);
    }

    /**
     * Applies font and heading style to a text range using RichTextFX StyleSpans.
     * This properly applies styles including inline font-family.
     */
    private void applyStyleToRange(int start, int end, String fontFamily, int headingLevel) {
        if (start >= end) return;

        try {
            // Build style classes list
            java.util.List<String> styleClasses = new java.util.ArrayList<>();

            // Add heading class
            if (headingLevel > 0 && headingLevel <= 3) {
                styleClasses.add(HEADING_CLASS_PREFIX + headingLevel);
            }

            // For font: use sanitized class name for known fonts, or add a generic marker
            if (fontFamily != null && !fontFamily.isEmpty()) {
                String sanitized = fontFamily.toLowerCase().replace(" ", "-").replace(".", "");
                styleClasses.add(FONT_CLASS_PREFIX + sanitized);
            }

            if (!styleClasses.isEmpty()) {
                codeArea.setStyle(start, end, styleClasses);
            } else {
                codeArea.setStyle(start, end, java.util.Collections.emptyList());
            }

            // ALSO apply font directly to the paragraph's text nodes via post-processing
            // This handles arbitrary fonts not in CSS
            applyFontDirectly(start, end, fontFamily);

        } catch (Exception e) {
            System.err.println("Error applying style: " + e.getMessage());
        }
    }

    /**
     * Ensures a CSS rule exists for the given font family.
     * Dynamically generates and injects CSS for arbitrary system fonts.
     */
    private static final java.util.Set<String> registeredFonts = new java.util.HashSet<>();

    private void ensureFontCss(String fontFamily) {
        if (fontFamily == null || fontFamily.isEmpty()) return;

        String sanitized = fontFamily.toLowerCase().replace(" ", "-").replace(".", "");
        if (registeredFonts.contains(sanitized)) return;
        registeredFonts.add(sanitized);

        // Generate CSS rule for this font
        String cssRule = String.format(
            ".font-%s { -fx-font-family: \"%s\"; }%n",
            sanitized, fontFamily.replace("\"", "\\\"")
        );

        // Add to scene's stylesheets dynamically
        javafx.application.Platform.runLater(() -> {
            if (editorWindow != null && editorWindow.getPrimaryStage() != null) {
                javafx.scene.Scene scene = editorWindow.getPrimaryStage().getScene();
                if (scene != null) {
                    try {
                        // Create a data URI stylesheet with the font rule
                        String dataUri = "data:text/css," + java.net.URLEncoder.encode(cssRule, "UTF-8");
                        if (!scene.getStylesheets().contains(dataUri)) {
                            scene.getStylesheets().add(dataUri);
                        }
                    } catch (Exception e) {
                        // Fallback: just ensure class is added, may not show font
                    }
                }
            }
        });
    }

    /**
     * Ensures CSS exists for the font family (registers if needed).
     * Called before applying styles to ensure the font class works.
     */
    private void applyFontDirectly(int start, int end, String fontFamily) {
        if (fontFamily == null || fontFamily.isEmpty()) return;

        // Ensure CSS rule exists for this font (adds data URI stylesheet if new)
        ensureFontCss(fontFamily);
        // Note: Actual style application is done by caller via setStyle()
    }

    /**
     * Applies rich text style to newly typed text.
     * Called from text change listener.
     */
    private void applyStyleToNewText(String oldText, String newText) {
        // Only apply if we have non-default formatting
        if (currentFontFamily.equals("Consolas") && currentHeadingLevel == 0) {
            return; // No custom formatting to apply
        }

        // Find the insertion point by comparing texts
        int minLen = Math.min(oldText.length(), newText.length());
        int commonPrefix = 0;
        while (commonPrefix < minLen && oldText.charAt(commonPrefix) == newText.charAt(commonPrefix)) {
            commonPrefix++;
        }

        // Find common suffix
        int commonSuffix = 0;
        int oldRemain = oldText.length() - commonPrefix;
        int newRemain = newText.length() - commonPrefix;
        while (commonSuffix < oldRemain && commonSuffix < newRemain &&
               oldText.charAt(oldText.length() - 1 - commonSuffix) ==
               newText.charAt(newText.length() - 1 - commonSuffix)) {
            commonSuffix++;
        }

        // The inserted text is from commonPrefix to (newText.length - commonSuffix)
        int insertStart = commonPrefix;
        int insertEnd = newText.length() - commonSuffix;

        if (insertEnd > insertStart) {
            applyStyleToRange(insertStart, insertEnd, currentFontFamily, currentHeadingLevel);
        }
    }

    /**
     * Clears all formatting from the current selection or entire document.
     */
    public void clearFormatting() {
        if (codeArea.getSelection().getLength() > 0) {
            int start = codeArea.getSelection().getStart();
            int end = codeArea.getSelection().getEnd();
            codeArea.setStyle(start, end, java.util.Collections.emptyList());
        } else {
            codeArea.clearStyle(0, codeArea.getText().length());
        }
        currentFontFamily = "Consolas";
        currentHeadingLevel = 0;
    }

    /**
     * Creates a new tab for an existing file.
     *
     * @param file         the file to open
     * @param editorWindow reference to the parent window
     */
    public EditorTab(File file, EditorWindow editorWindow) {
        this(file.getName(), editorWindow);
        this.file = file;
        this.baseTitle = file.getName();
        loadFile();
        updateTitle();

        // Auto-enable preview for markdown files
        if (isMarkdownFile()) {
            setPreviewEnabled(true);
        }
    }

    /**
     * Checks if this is a markdown file based on extension.
     */
    public boolean isMarkdownFile() {
        if (file == null) return baseTitle.toLowerCase().endsWith(".md");
        String name = file.getName().toLowerCase();
        return name.endsWith(".md") || name.endsWith(".markdown") || name.endsWith(".mdown");
    }

    /**
     * Sets up the code area with default settings.
     */
    private void setupCodeArea() {
        // Enable line numbers
        codeArea.setParagraphGraphicFactory(LineNumberFactory.get(codeArea));

        // Set default font size
        codeArea.setStyle(String.format("-fx-font-size: %.0fpx; -fx-font-family: 'Consolas', 'Monaco', 'Courier New', monospace;", BASE_FONT_SIZE));

        // Enable word wrap
        codeArea.setWrapText(true);

        // Add some initial styling support
        codeArea.textProperty().addListener((obs, oldText, newText) -> {
            if (file != null) {
                applySyntaxHighlighting();
            }
        });
    }

    /**
     * Sets up the tab graphic with pin indicator support.
     */
    private void setupTabGraphic() {
        tabGraphic = new HBox(5);
        tabGraphic.setAlignment(Pos.CENTER_LEFT);

        pinLabel = new Label("");
        pinLabel.setVisible(false);
        pinLabel.setManaged(false);
        pinLabel.setStyle("-fx-font-size: 10px;");
        pinLabel.setTooltip(new Tooltip("Pinned tab"));

        // Pin/unpin on double-click of pin icon
        pinLabel.setOnMouseClicked(e -> {
            if (e.getClickCount() == 1 && isPinned()) {
                setPinned(false);
            }
        });

        Label titleLabel = new Label();
        titleLabel.textProperty().bind(textProperty());

        tabGraphic.getChildren().addAll(pinLabel, titleLabel);

        // Set graphic and disable default text since we use custom graphic
        setGraphic(tabGraphic);

        // Listen for pinned changes
        pinned.addListener((obs, oldVal, newVal) -> updatePinDisplay());
    }

    /**
     * Sets up modification tracking for the document.
     */
    private void setupModificationTracking() {
        // Track text changes
        codeArea.textProperty().addListener((obs, oldText, newText) -> {
            setModified(true);
            // Apply rich text styles to newly typed text
            applyStyleToNewText(oldText, newText);
            // Auto-update preview if enabled
            if (isPreviewEnabled()) {
                updatePreview();
            }
        });

        // Listen for undo/redo availability changes
        codeArea.undoAvailableProperty().addListener((obs, oldVal, newVal) -> {
            // Could update UI state here
        });
    }

    /**
     * Loads the file content into the code area.
     */
    private void loadFile() {
        if (file == null || !file.exists()) {
            return;
        }

        try {
            String content = Files.readString(file.toPath(), StandardCharsets.UTF_8);
            codeArea.replaceText(content);
            codeArea.getUndoManager().forgetHistory();
            setModified(false);
        } catch (IOException e) {
            showError("Error Opening File", "Could not open file: " + file.getName() + "\n" + e.getMessage());
        }
    }

    /**
     * Saves the document to its associated file.
     *
     * @return true if saved successfully, false otherwise
     */
    public boolean save() {
        if (file == null) {
            return false;
        }
        return saveToFile(file);
    }

    /**
     * Saves the document to a new file.
     *
     * @param newFile the file to save to
     * @return true if saved successfully, false otherwise
     */
    public boolean saveAs(File newFile) {
        if (saveToFile(newFile)) {
            this.file = newFile;
            this.baseTitle = newFile.getName();
            updateTitle();
            return true;
        }
        return false;
    }

    /**
     * Writes the document content to a file.
     *
     * @param targetFile the file to write to
     * @return true if written successfully, false otherwise
     */
    private boolean saveToFile(File targetFile) {
        try (BufferedWriter writer = Files.newBufferedWriter(targetFile.toPath(), StandardCharsets.UTF_8)) {
            writer.write(codeArea.getText());
            setModified(false);
            return true;
        } catch (IOException e) {
            showError("Error Saving File", "Could not save file: " + targetFile.getName() + "\n" + e.getMessage());
            return false;
        }
    }

    /**
     * Updates the tab title based on current state.
     */
    private void updateTitle() {
        String title = baseTitle;
        if (isModified()) {
            title = "*" + title;
        }
        // When using custom graphic, we still need to set text for accessibility
        setText(title);
        updatePinDisplay();
    }

    /**
     * Updates the pin indicator display.
     */
    private void updatePinDisplay() {
        if (pinLabel != null) {
            if (isPinned()) {
                pinLabel.setText("📌");
                pinLabel.setVisible(true);
                pinLabel.setManaged(true);
            } else {
                pinLabel.setText("");
                pinLabel.setVisible(false);
                pinLabel.setManaged(false);
            }
        }
    }

    /**
     * Sets the modified state of the document.
     *
     * @param modified true if the document has unsaved changes
     */
    public void setModified(boolean modified) {
        this.modified.set(modified);
        updateTitle();
    }

    /**
     * Checks if the document has unsaved changes.
     *
     * @return true if modified, false otherwise
     */
    public boolean isModified() {
        return modified.get();
    }

    /**
     * Gets the modified property for binding.
     *
     * @return the modified property
     */
    public BooleanProperty modifiedProperty() {
        return modified;
    }

    /**
     * Gets the file associated with this tab.
     *
     * @return the file, or null if untitled
     */
    public File getFile() {
        return file;
    }

    /**
     * Checks if this tab is pinned.
     *
     * @return true if pinned, false otherwise
     */
    public boolean isPinned() {
        return pinned.get();
    }

    /**
     * Sets the pinned state of this tab.
     * Pinned tabs appear first and cannot be closed without unpinning.
     *
     * @param pinned true to pin, false to unpin
     */
    public void setPinned(boolean pinned) {
        this.pinned.set(pinned);
    }

    /**
     * Gets the pinned property for binding.
     *
     * @return the pinned property
     */
    public BooleanProperty pinnedProperty() {
        return pinned;
    }

    /**
     * Creates a duplicate of this tab with the same content.
     *
     * @return a new EditorTab with copied content
     */
    public EditorTab duplicate() {
        EditorTab copy;
        if (file != null) {
            copy = new EditorTab(file.getName() + " (copy)", editorWindow);
            copy.file = file; // Reference same file for save purposes
            copy.baseTitle = file.getName() + " (copy)";
        } else {
            copy = new EditorTab(baseTitle + " (copy)", editorWindow);
        }
        copy.codeArea.replaceText(codeArea.getText());
        copy.codeArea.getUndoManager().forgetHistory();
        copy.setModified(false);
        return copy;
    }

    /**
     * Gets the base title (filename without modification indicator).
     *
     * @return the base title
     */
    public String getTitle() {
        return baseTitle;
    }

    /**
     * Gets the document content.
     *
     * @return the document text
     */
    public String getDocumentText() {
        return codeArea.getText();
    }

    /**
     * Sets the document content.
     *
     * @param text the text to set
     */
    public void setDocumentText(String text) {
        codeArea.replaceText(text);
    }

    /**
     * Gets the code area component.
     *
     * @return the CodeArea instance
     */
    public CodeArea getCodeArea() {
        return codeArea;
    }

    /**
     * Finds the next occurrence of the search text.
     *
     * @param searchText    the text to search for
     * @param caseSensitive whether the search is case sensitive
     * @param useRegex      whether to treat searchText as a regular expression
     * @return true if found, false otherwise
     */
    public boolean findNext(String searchText, boolean caseSensitive, boolean useRegex) {
        if (searchText == null || searchText.isEmpty()) {
            return false;
        }

        String text = codeArea.getText();
        int startPos = codeArea.getCaretPosition();

        if (useRegex) {
            return findNextRegex(text, searchText, caseSensitive, startPos);
        } else {
            return findNextLiteral(text, searchText, caseSensitive, startPos);
        }
    }

    /**
     * Finds the next occurrence using literal string search.
     */
    private boolean findNextLiteral(String text, String searchText, boolean caseSensitive, int startPos) {
        String search = caseSensitive ? searchText : searchText.toLowerCase();
        String content = caseSensitive ? text : text.toLowerCase();

        int index = content.indexOf(search, startPos);
        if (index == -1) {
            // Wrap around to beginning
            index = content.indexOf(search);
        }

        if (index != -1) {
            codeArea.selectRange(index, index + searchText.length());
            codeArea.requestFocus();
            return true;
        }

        return false;
    }

    /**
     * Finds the next occurrence using regex pattern search.
     */
    private boolean findNextRegex(String text, String pattern, boolean caseSensitive, int startPos) {
        try {
            int flags = caseSensitive ? 0 : Pattern.CASE_INSENSITIVE;
            Pattern regex = Pattern.compile(pattern, flags);
            Matcher matcher = regex.matcher(text);

            // Try to find after current position
            if (matcher.find(startPos)) {
                codeArea.selectRange(matcher.start(), matcher.end());
                codeArea.requestFocus();
                return true;
            }

            // Wrap around to beginning
            matcher.reset();
            if (matcher.find()) {
                codeArea.selectRange(matcher.start(), matcher.end());
                codeArea.requestFocus();
                return true;
            }
        } catch (PatternSyntaxException e) {
            // Invalid regex - ignore
        }

        return false;
    }

    /**
     * Finds the previous occurrence of the search text.
     *
     * @param searchText    the text to search for
     * @param caseSensitive whether the search is case sensitive
     * @param useRegex      whether to treat searchText as a regular expression
     * @return true if found, false otherwise
     */
    public boolean findPrevious(String searchText, boolean caseSensitive, boolean useRegex) {
        if (searchText == null || searchText.isEmpty()) {
            return false;
        }

        String text = codeArea.getText();
        int startPos = codeArea.getCaretPosition();

        if (useRegex) {
            return findPreviousRegex(text, searchText, caseSensitive, startPos);
        } else {
            return findPreviousLiteral(text, searchText, caseSensitive, startPos);
        }
    }

    /**
     * Finds the previous occurrence using literal string search.
     */
    private boolean findPreviousLiteral(String text, String searchText, boolean caseSensitive, int startPos) {
        String search = caseSensitive ? searchText : searchText.toLowerCase();
        String content = caseSensitive ? text : text.toLowerCase();

        int searchStart = startPos - searchText.length();
        if (searchStart < 0) searchStart = 0;

        int index = content.lastIndexOf(search, searchStart);
        if (index == -1) {
            // Wrap around to end
            index = content.lastIndexOf(search);
        }

        if (index != -1) {
            codeArea.selectRange(index, index + searchText.length());
            codeArea.requestFocus();
            return true;
        }

        return false;
    }

    /**
     * Finds the previous occurrence using regex pattern search.
     */
    private boolean findPreviousRegex(String text, String pattern, boolean caseSensitive, int startPos) {
        try {
            int flags = caseSensitive ? 0 : Pattern.CASE_INSENSITIVE;
            Pattern regex = Pattern.compile(pattern, flags);
            Matcher matcher = regex.matcher(text);

            int lastMatchStart = -1;
            int lastMatchEnd = -1;

            // Find all matches before current position
            while (matcher.find() && matcher.start() < startPos) {
                lastMatchStart = matcher.start();
                lastMatchEnd = matcher.end();
            }

            if (lastMatchStart != -1) {
                codeArea.selectRange(lastMatchStart, lastMatchEnd);
                codeArea.requestFocus();
                return true;
            }

            // Wrap around to end - find the last match in the document
            matcher.reset();
            while (matcher.find()) {
                lastMatchStart = matcher.start();
                lastMatchEnd = matcher.end();
            }

            if (lastMatchStart != -1) {
                codeArea.selectRange(lastMatchStart, lastMatchEnd);
                codeArea.requestFocus();
                return true;
            }
        } catch (PatternSyntaxException e) {
            // Invalid regex - ignore
        }

        return false;
    }

    /**
     * Highlights all occurrences of the search pattern in the document.
     *
     * @param searchText    the text or pattern to search for
     * @param caseSensitive whether the search is case sensitive
     * @param useRegex      whether to treat searchText as a regular expression
     * @return the number of occurrences highlighted
     */
    public int highlightAll(String searchText, boolean caseSensitive, boolean useRegex) {
        // Clear previous highlights
        clearHighlights();

        if (searchText == null || searchText.isEmpty()) {
            return 0;
        }

        String text = codeArea.getText();
        highlightedRanges.clear();

        if (useRegex) {
            return highlightAllRegex(text, searchText, caseSensitive);
        } else {
            return highlightAllLiteral(text, searchText, caseSensitive);
        }
    }

    /**
     * Highlights all occurrences using literal string search.
     */
    private int highlightAllLiteral(String text, String searchText, boolean caseSensitive) {
        String search = caseSensitive ? searchText : searchText.toLowerCase();
        String content = caseSensitive ? text : text.toLowerCase();

        int count = 0;
        int index = 0;

        while ((index = content.indexOf(search, index)) != -1) {
            highlightedRanges.add(new int[]{index, index + searchText.length()});
            index += searchText.length();
            count++;
        }

        applyHighlights();
        return count;
    }

    /**
     * Highlights all occurrences using regex pattern search.
     */
    private int highlightAllRegex(String text, String pattern, boolean caseSensitive) {
        try {
            int flags = caseSensitive ? 0 : Pattern.CASE_INSENSITIVE;
            Pattern regex = Pattern.compile(pattern, flags);
            Matcher matcher = regex.matcher(text);

            int count = 0;
            while (matcher.find()) {
                highlightedRanges.add(new int[]{matcher.start(), matcher.end()});
                count++;
            }

            applyHighlights();
            return count;
        } catch (PatternSyntaxException e) {
            // Invalid regex - ignore
            return 0;
        }
    }

    /**
     * Applies highlight styling to all tracked ranges.
     * Merges with existing styles to preserve formatting (fonts, headings, etc.)
     * while adding the highlight background color.
     */
    private void applyHighlights() {
        if (highlightedRanges.isEmpty()) {
            return;
        }

        // Get current style spans to preserve existing formatting
        StyleSpans<Collection<String>> currentSpans = codeArea.getStyleSpans(0, codeArea.getText().length());

        // Inline style for current highlight color
        String inlineHighlightStyle = "-rtfx-background-color: " + currentHighlightColor + ";";

        // Build new style spans merging existing styles with highlights
        StyleSpansBuilder<Collection<String>> spansBuilder = new StyleSpansBuilder<>();
        int currentPos = 0;

        // Sort ranges to process in order
        List<int[]> sortedRanges = new ArrayList<>(highlightedRanges);
        sortedRanges.sort(Comparator.comparingInt(r -> r[0]));

        for (int[] range : sortedRanges) {
            int rangeStart = range[0];
            int rangeEnd = range[1];

            // Add segments before this highlight range
            while (currentPos < rangeStart && currentPos < codeArea.getText().length()) {
                int spanEnd = getSpanEndAtPosition(currentSpans, currentPos);
                int segmentEnd = Math.min(spanEnd, rangeStart);
                int length = segmentEnd - currentPos;

                if (length > 0) {
                    Collection<String> existingStyles = getStylesAtPosition(currentSpans, currentPos);
                    spansBuilder.add(existingStyles != null ? existingStyles : Collections.emptyList(), length);
                    currentPos = segmentEnd;
                } else {
                    break;
                }
            }

            // Add highlighted segment merging existing styles with highlight
            if (currentPos < rangeEnd) {
                Collection<String> existingStyles = getStylesAtPosition(currentSpans, currentPos);
                List<String> mergedStyles = new ArrayList<>();

                if (existingStyles != null && !existingStyles.isEmpty()) {
                    // Filter out any existing highlight styles and add non-highlight styles
                    existingStyles.stream()
                        .filter(style -> !isHighlightStyle(style))
                        .forEach(mergedStyles::add);
                }

                // Add the highlight style
                mergedStyles.add(inlineHighlightStyle);

                spansBuilder.add(mergedStyles, rangeEnd - rangeStart);
                currentPos = rangeEnd;
            }
        }

        // Add remaining segments after last highlight
        while (currentPos < codeArea.getText().length()) {
            int spanEnd = getSpanEndAtPosition(currentSpans, currentPos);
            int length = spanEnd - currentPos;

            if (length > 0) {
                Collection<String> existingStyles = getStylesAtPosition(currentSpans, currentPos);
                // Filter out any highlight styles from non-highlighted areas
                List<String> cleanedStyles = existingStyles != null ?
                    existingStyles.stream()
                        .filter(style -> !isHighlightStyle(style))
                        .collect(Collectors.toList())
                    : Collections.emptyList();
                spansBuilder.add(cleanedStyles, length);
                currentPos = spanEnd;
            } else {
                break;
            }
        }

        codeArea.setStyleSpans(0, spansBuilder.create());
    }

    /**
     * Gets the styles at a specific position in the style spans.
     */
    private Collection<String> getStylesAtPosition(StyleSpans<Collection<String>> spans, int position) {
        int currentPos = 0;
        for (StyleSpan<Collection<String>> span : spans) {
            int spanEnd = currentPos + span.getLength();
            if (position >= currentPos && position < spanEnd) {
                return span.getStyle();
            }
            currentPos = spanEnd;
        }
        return Collections.emptyList();
    }

    /**
     * Gets the end position of the style span at a specific position.
     */
    private int getSpanEndAtPosition(StyleSpans<Collection<String>> spans, int position) {
        int currentPos = 0;
        for (StyleSpan<Collection<String>> span : spans) {
            int spanEnd = currentPos + span.getLength();
            if (position >= currentPos && position < spanEnd) {
                return spanEnd;
            }
            currentPos = spanEnd;
        }
        return position;
    }

    /**
     * Clears all search highlights from the document.
     * Preserves other formatting (fonts, headings, etc.) by only removing
     * inline background-color styles used for search highlighting.
     */
    public void clearHighlights() {
        highlightedRanges.clear();

        // Get current style spans to preserve non-highlight styles
        StyleSpans<Collection<String>> currentSpans = codeArea.getStyleSpans(0, codeArea.getText().length());
        if (currentSpans == null || currentSpans.length() == 0) {
            return;
        }

        // Build new style spans with highlight styles removed
        StyleSpansBuilder<Collection<String>> spansBuilder = new StyleSpansBuilder<>();

        for (StyleSpan<Collection<String>> span : currentSpans) {
            Collection<String> styles = span.getStyle();
            int length = span.getLength();

            if (styles != null && !styles.isEmpty()) {
                // Filter out highlight styles (those containing -rtfx-background-color)
                List<String> filteredStyles = styles.stream()
                    .filter(style -> !isHighlightStyle(style))
                    .collect(Collectors.toList());

                if (filteredStyles.isEmpty()) {
                    spansBuilder.add(Collections.emptyList(), length);
                } else {
                    spansBuilder.add(filteredStyles, length);
                }
            } else {
                spansBuilder.add(Collections.emptyList(), length);
            }
        }

        codeArea.setStyleSpans(0, spansBuilder.create());
    }

    /**
     * Checks if a style string is a highlight style (contains -rtfx-background-color).
     */
    private boolean isHighlightStyle(String style) {
        return style != null && style.contains("-rtfx-background-color");
    }

    /**
     * Updates the highlight color and refreshes existing highlights.
     *
     * @param color hex color string (e.g., "#ffeb3b")
     */
    public void updateHighlightColor(String color) {
        if (color != null && color.matches("^#[0-9A-Fa-f]{6}$")) {
            this.currentHighlightColor = color;
            // Refresh existing highlights with new color
            if (!highlightedRanges.isEmpty()) {
                applyHighlights();
            }
        }
    }

    /**
     * Gets the current highlight color.
     *
     * @return hex color string
     */
    public String getHighlightColor() {
        return currentHighlightColor;
    }

    /**
     * Replaces the next occurrence of the search text with the replacement text.
     *
     * @param searchText    the text to search for
     * @param replacement   the replacement text
     * @param caseSensitive whether the search is case sensitive
     * @param useRegex      whether to treat searchText as a regular expression
     * @return true if replaced, false otherwise
     */
    public boolean replaceNext(String searchText, String replacement, boolean caseSensitive, boolean useRegex) {
        // First find the next occurrence
        boolean found = findNext(searchText, caseSensitive, useRegex);
        if (!found) {
            return false;
        }

        // Get the selected range (which is the found text)
        int start = codeArea.getSelection().getStart();
        int end = codeArea.getSelection().getEnd();

        // Replace with the replacement text
        codeArea.replaceText(start, end, replacement);

        // Clear highlights since text has changed
        clearHighlights();

        return true;
    }

    /**
     * Replaces all occurrences of the search text with the replacement text.
     *
     * @param searchText    the text to search for
     * @param replacement   the replacement text
     * @param caseSensitive whether the search is case sensitive
     * @param useRegex      whether to treat searchText as a regular expression
     * @return the number of replacements made
     */
    public int replaceAll(String searchText, String replacement, boolean caseSensitive, boolean useRegex) {
        if (useRegex) {
            return replaceAllRegex(searchText, replacement, caseSensitive);
        } else {
            return replaceAllLiteral(searchText, replacement, caseSensitive);
        }
    }

    /**
     * Replaces all occurrences using literal string search.
     */
    private int replaceAllLiteral(String searchText, String replacement, boolean caseSensitive) {
        String text = codeArea.getText();
        String search = caseSensitive ? searchText : searchText.toLowerCase();
        String content = caseSensitive ? text : text.toLowerCase();

        int count = 0;
        int index = 0;
        StringBuilder result = new StringBuilder();
        int lastEnd = 0;

        while ((index = content.indexOf(search, index)) != -1) {
            // Append text before match
            result.append(text, lastEnd, index);
            // Append replacement
            result.append(replacement);
            // Move past this match
            index += searchText.length();
            lastEnd = index;
            count++;
        }

        // Append remaining text
        result.append(text.substring(lastEnd));

        if (count > 0) {
            codeArea.replaceText(result.toString());
            clearHighlights();
        }

        return count;
    }

    /**
     * Replaces all occurrences using regex pattern search.
     */
    private int replaceAllRegex(String pattern, String replacement, boolean caseSensitive) {
        try {
            int flags = caseSensitive ? 0 : Pattern.CASE_INSENSITIVE;
            Pattern regex = Pattern.compile(pattern, flags);
            Matcher matcher = regex.matcher(codeArea.getText());

            String result = matcher.replaceAll(replacement);
            int count = 0;

            // Count matches
            matcher.reset();
            while (matcher.find()) {
                count++;
            }

            if (count > 0) {
                codeArea.replaceText(result);
                clearHighlights();
            }

            return count;
        } catch (PatternSyntaxException e) {
            // Invalid regex - ignore
            return 0;
        }
    }

    /**
     * Zooms in the text by increasing font size.
     */
    public void zoomIn() {
        if (zoomLevel < MAX_ZOOM) {
            zoomLevel += ZOOM_STEP;
            applyZoom();
        }
    }

    /**
     * Zooms out the text by decreasing font size.
     */
    public void zoomOut() {
        if (zoomLevel > MIN_ZOOM) {
            zoomLevel -= ZOOM_STEP;
            applyZoom();
        }
    }

    /**
     * Resets zoom to default level (100%).
     */
    public void resetZoom() {
        zoomLevel = 1.0;
        applyZoom();
    }

    /**
     * Applies the current zoom level to the code area.
     */
    private void applyZoom() {
        double fontSize = BASE_FONT_SIZE * zoomLevel;
        codeArea.setStyle(String.format(
            "-fx-font-size: %.1fpx; -fx-font-family: 'Consolas', 'Monaco', 'Courier New', monospace;",
            fontSize
        ));
    }

    /**
     * Gets the current zoom level.
     *
     * @return zoom level (1.0 = 100%)
     */
    public double getZoomLevel() {
        return zoomLevel;
    }

    /**
     * Undoes the last action.
     */
    public void undo() {
        codeArea.undo();
    }

    /**
     * Redoes the last undone action.
     */
    public void redo() {
        codeArea.redo();
    }

    /**
     * Cuts the selected text.
     */
    public void cut() {
        codeArea.cut();
    }

    /**
     * Copies the selected text.
     */
    public void copy() {
        codeArea.copy();
    }

    /**
     * Pastes text from clipboard.
     */
    public void paste() {
        codeArea.paste();
    }

    /**
     * Selects all text in the document.
     */
    public void selectAll() {
        codeArea.selectAll();
    }

    /**
     * Gets the current line number of the caret.
     *
     * @return the current line number (1-based)
     */
    public int getCurrentLine() {
        return codeArea.getCurrentParagraph() + 1;
    }

    /**
     * Gets the current column number of the caret.
     *
     * @return the current column number (1-based)
     */
    public int getCurrentColumn() {
        return codeArea.getCaretColumn() + 1;
    }

    /**
     * Gets the total number of lines in the document.
     *
     * @return the line count
     */
    public int getLineCount() {
        return codeArea.getParagraphs().size();
    }

    /**
     * Gets the total character count.
     *
     * @return the character count
     */
    public int getCharacterCount() {
        return codeArea.getText().length();
    }

    /**
     * Gets the selected text.
     *
     * @return the selected text, or empty string if none
     */
    public String getSelectedText() {
        return codeArea.getSelectedText();
    }

    /**
     * Applies basic syntax highlighting based on file extension.
     */
    private void applySyntaxHighlighting() {
        if (file == null) return;

        String filename = file.getName().toLowerCase();

        // Simple keyword highlighting for Java files
        if (filename.endsWith(".java")) {
            applyJavaHighlighting();
        }
        // Could add more languages here
    }

    /**
     * Applies basic Java syntax highlighting.
     */
    private void applyJavaHighlighting() {
        // This is a simplified example - in production, use a proper parser
        String text = codeArea.getText();

        // Pattern for Java keywords (simplified)
        Pattern keywordPattern = Pattern.compile(
            "\\b(abstract|assert|boolean|break|byte|case|catch|char|class|const|continue|" +
            "default|do|double|else|enum|extends|final|finally|float|for|goto|if|implements|" +
            "import|instanceof|int|interface|long|native|new|package|private|protected|public|" +
            "return|short|static|strictfp|super|switch|synchronized|this|throw|throws|transient|" +
            "try|void|volatile|while|true|false|null)\\b"
        );

        // Note: Full syntax highlighting would require more sophisticated handling
        // This is a placeholder for future enhancement
    }

    /**
     * Shows an error dialog.
     *
     * @param title   the dialog title
     * @param message the error message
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
}
