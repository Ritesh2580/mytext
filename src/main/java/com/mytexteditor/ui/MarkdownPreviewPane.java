package com.mytexteditor.ui;

import javafx.scene.control.SplitPane;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;
import org.fxmisc.richtext.CodeArea;

/**
 * MarkdownPreviewPane provides a split-view editor and preview for Markdown files.
 *
 * <p>The pane contains:</p>
 * <ul>
 *   <li>Left: CodeArea editor for markdown source</li>
 *   <li>Right: WebView preview of rendered markdown</li>
 * </ul>
 *
 * <p>Features:</p>
 * <ul>
 *   <li>Live preview updates as you type</li>
 *   <li>Basic markdown rendering (headers, bold, italic, lists, code, links)</li>
 *   <li>Adjustable split ratio</li>
 * </ul>
 */
public class MarkdownPreviewPane extends SplitPane {

    private final CodeArea codeArea;
    private final WebView webView;
    private final WebEngine webEngine;
    private boolean previewEnabled = false;

    /**
     * Constructs a markdown preview pane wrapping an existing CodeArea.
     *
     * @param codeArea the code area to use for editing
     */
    public MarkdownPreviewPane(CodeArea codeArea) {
        this.codeArea = codeArea;
        this.webView = new WebView();
        this.webEngine = webView.getEngine();

        // Initial preview content
        webEngine.loadContent("<html><body><p><em>Markdown preview will appear here</em></p></body></html>");

        // Set up live preview updates
        codeArea.textProperty().addListener((obs, oldText, newText) -> {
            if (previewEnabled) {
                updatePreview(newText);
            }
        });

        // Add code area to split pane (will be managed by parent)
        getItems().add(webView);
        setDividerPositions(0.5);
    }

    /**
     * Enables or disables the markdown preview.
     *
     * @param enabled true to enable preview, false to disable
     */
    public void setPreviewEnabled(boolean enabled) {
        this.previewEnabled = enabled;
        if (enabled) {
            updatePreview(codeArea.getText());
        }
    }

    /**
     * Checks if preview is enabled.
     */
    public boolean isPreviewEnabled() {
        return previewEnabled;
    }

    /**
     * Updates the preview with rendered markdown.
     *
     * @param markdown the markdown source text
     */
    public void updatePreview(String markdown) {
        String html = renderMarkdown(markdown);
        webEngine.loadContent(html);
    }

    /**
     * Renders markdown text to HTML.
     * Supports basic markdown: headers, bold, italic, lists, code blocks, links.
     *
     * @param markdown the markdown source
     * @return rendered HTML
     */
    private String renderMarkdown(String markdown) {
        if (markdown == null) markdown = "";

        StringBuilder html = new StringBuilder();
        html.append("<!DOCTYPE html>\n");
        html.append("<html><head>\n");
        html.append("<style>\n");
        html.append("body { font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif; ");
        html.append("font-size: 14px; line-height: 1.6; padding: 20px; margin: 0; }\n");
        html.append("h1, h2, h3, h4, h5, h6 { margin-top: 24px; margin-bottom: 16px; font-weight: 600; }\n");
        html.append("h1 { font-size: 2em; border-bottom: 1px solid #eee; padding-bottom: 0.3em; }\n");
        html.append("h2 { font-size: 1.5em; border-bottom: 1px solid #eee; padding-bottom: 0.3em; }\n");
        html.append("h3 { font-size: 1.25em; }\n");
        html.append("code { background-color: #f6f8fa; padding: 0.2em 0.4em; border-radius: 3px; ");
        html.append("font-family: 'SFMono-Regular', Consolas, monospace; font-size: 85%; }\n");
        html.append("pre { background-color: #f6f8fa; padding: 16px; border-radius: 6px; overflow-x: auto; }\n");
        html.append("pre code { background: none; padding: 0; }\n");
        html.append("blockquote { border-left: 4px solid #dfe2e5; margin: 0; padding: 0 16px; color: #6a737d; }\n");
        html.append("ul, ol { padding-left: 2em; }\n");
        html.append("li { margin: 0.25em 0; }\n");
        html.append("a { color: #0366d6; text-decoration: none; }\n");
        html.append("a:hover { text-decoration: underline; }\n");
        html.append("hr { border: 0; border-top: 1px solid #e1e4e8; margin: 24px 0; }\n");
        html.append("strong { font-weight: 600; }\n");
        html.append("em { font-style: italic; }\n");
        html.append("</style>\n");
        html.append("</head><body>\n");

        html.append(renderMarkdownContent(markdown));

        html.append("</body></html>");
        return html.toString();
    }

    /**
     * Renders markdown content to HTML body.
     */
    private String renderMarkdownContent(String markdown) {
        StringBuilder html = new StringBuilder();
        String[] lines = markdown.split("\n", -1);
        boolean inCodeBlock = false;
        boolean inList = false;
        StringBuilder codeBlock = new StringBuilder();

        for (int i = 0; i < lines.length; i++) {
            String line = lines[i];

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

            // Horizontal rules
            if (line.matches("^[-*_]{3,}\\s*$")) {
                if (inList) { html.append("</").append(line.matches("^\\s*\\d") ? "ol" : "ul").append(">\n"); inList = false; }
                html.append("<hr>\n");
                continue;
            }

            // Headers
            if (line.matches("^#{1,6}\\s+.*")) {
                if (inList) { html.append("</").append(inList ? "ul" : "ol").append(">\n"); inList = false; }
                int level = 0;
                while (level < line.length() && line.charAt(level) == '#') level++;
                String text = line.substring(level).trim();
                html.append("<h").append(level).append(">");
                html.append(renderInline(text));
                html.append("</h").append(level).append(">\n");
                continue;
            }

            // Unordered lists
            if (line.matches("^\\s*[-*+]\\s+.*")) {
                if (!inList) { html.append("<ul>\n"); inList = true; }
                String text = line.replaceFirst("^\\s*[-*+]\\s+", "");
                html.append("<li>").append(renderInline(text)).append("</li>\n");
                continue;
            }

            // Ordered lists
            if (line.matches("^\\s*\\d+\\.\\s+.*")) {
                if (!inList) { html.append("<ol>\n"); inList = true; }
                String text = line.replaceFirst("^\\s*\\d+\\.\\s+", "");
                html.append("<li>").append(renderInline(text)).append("</li>\n");
                continue;
            }

            // End of list
            if (inList && line.trim().isEmpty()) {
                html.append("</ul>\n");
                inList = false;
                continue;
            }

            // Blockquotes
            if (line.startsWith(">")) {
                if (inList) { html.append("</").append(inList ? "ul" : "ol").append(">\n"); inList = false; }
                String text = line.substring(1).trim();
                html.append("<blockquote>").append(renderInline(text)).append("</blockquote>\n");
                continue;
            }

            // Empty lines
            if (line.trim().isEmpty()) {
                if (inList) { html.append("</").append(inList ? "ul" : "ol").append(">\n"); inList = false; }
                html.append("<br>\n");
                continue;
            }

            // Regular paragraph
            if (inList) { html.append("</").append(inList ? "ul" : "ol").append(">\n"); inList = false; }
            html.append("<p>").append(renderInline(line)).append("</p>\n");
        }

        if (inList) {
            html.append("</").append(inList ? "ul" : "ol").append(">\n");
        }

        if (inCodeBlock && codeBlock.length() > 0) {
            html.append("<pre><code>").append(escapeHtml(codeBlock.toString()));
            html.append("</code></pre>\n");
        }

        return html.toString();
    }

    /**
     * Renders inline markdown (bold, italic, code, links).
     */
    private String renderInline(String text) {
        // Escape HTML first
        text = escapeHtml(text);

        // Inline code
        text = text.replaceAll("`([^`]+)`", "<code>$1</code>");

        // Bold (must come before italic)
        text = text.replaceAll("\\*\\*\\*([^*]+)\\*\\*\\*", "<strong><em>$1</em></strong>");
        text = text.replaceAll("___([^_]+)___", "<strong><em>$1</em></strong>");
        text = text.replaceAll("\\*\\*([^*]+)\\*\\*", "<strong>$1</strong>");
        text = text.replaceAll("__([^_]+)__", "<strong>$1</strong>");

        // Italic
        text = text.replaceAll("\\*([^*]+)\\*", "<em>$1</em>");
        text = text.replaceAll("_([^_]+)_", "<em>$1</em>");

        // Strikethrough
        text = text.replaceAll("~~([^~]+)~~", "<del>$1</del>");

        // Links [text](url)
        text = text.replaceAll("\\[([^\\]]+)\\]\\(([^)]+)\\)", "<a href=\"$2\">$1</a>");

        // Images ![alt](url)
        text = text.replaceAll("!\\[([^\\]]*)\\]\\(([^)]+)\\)", "<img src=\"$2\" alt=\"$1\">");

        // Auto links
        text = text.replaceAll("(https?://[^\\s<]+)", "<a href=\"$1\">$1</a>");

        return text;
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
}
