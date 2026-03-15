package com.mytexteditor.ui;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.scene.control.Tab;
import javafx.scene.layout.BorderPane;
import org.fxmisc.flowless.VirtualizedScrollPane;
import org.fxmisc.richtext.CodeArea;
import org.fxmisc.richtext.LineNumberFactory;
import org.fxmisc.richtext.model.StyleSpans;
import org.fxmisc.richtext.model.StyleSpansBuilder;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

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
     * Style class for search highlights
     */
    private static final String HIGHLIGHT_STYLE_CLASS = "search-highlight";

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

        // Set up the tab content
        BorderPane content = new BorderPane();
        content.setCenter(scrollPane);
        setContent(content);

        // Set up modification tracking
        setupModificationTracking();

        // Update the title
        updateTitle();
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
     * Sets up modification tracking for the document.
     */
    private void setupModificationTracking() {
        // Track text changes
        codeArea.textProperty().addListener((obs, oldText, newText) -> {
            setModified(true);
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
        setText(title);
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
     */
    private void applyHighlights() {
        if (highlightedRanges.isEmpty()) {
            return;
        }

        // Build style spans
        StyleSpansBuilder<Collection<String>> spansBuilder = new StyleSpansBuilder<>();
        int lastEnd = 0;

        for (int[] range : highlightedRanges) {
            int start = range[0];
            int end = range[1];

            // Add non-highlighted segment before this range
            if (start > lastEnd) {
                spansBuilder.add(Collections.emptyList(), start - lastEnd);
            }

            // Add highlighted segment
            spansBuilder.add(Collections.singletonList(HIGHLIGHT_STYLE_CLASS), end - start);
            lastEnd = end;
        }

        // Add remaining non-highlighted segment
        String text = codeArea.getText();
        if (lastEnd < text.length()) {
            spansBuilder.add(Collections.emptyList(), text.length() - lastEnd);
        }

        codeArea.setStyleSpans(0, spansBuilder.create());
    }

    /**
     * Clears all search highlights from the document.
     */
    public void clearHighlights() {
        highlightedRanges.clear();
        codeArea.clearStyle(0, codeArea.getText().length());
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
