package com.mytexteditor.config;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

/**
 * Settings manages application configuration and preferences.
 *
 * <p>This class provides:</p>
 * <ul>
 *   <li>Auto-save configuration</li>
 *   <li>Theme preferences</li>
 *   <li>Editor preferences</li>
 * </ul>
 *
 * <p>Settings are persisted to a properties file in the user's home directory.</p>
 *
 * @see com.mytexteditor.ui.SettingsDialog
 */
public class Settings {

    /**
     * Default auto-save interval in milliseconds (30 seconds)
     */
    public static final int DEFAULT_AUTO_SAVE_INTERVAL = 30000;

    /**
     * Minimum auto-save interval in milliseconds (5 seconds)
     */
    public static final int MIN_AUTO_SAVE_INTERVAL = 5000;

    /**
     * Maximum auto-save interval in milliseconds (5 minutes)
     */
    public static final int MAX_AUTO_SAVE_INTERVAL = 300000;

    /**
     * Default search highlight color (yellow)
     */
    public static final String DEFAULT_HIGHLIGHT_COLOR = "#ffeb3b";

    private final BooleanProperty autoSaveEnabled = new SimpleBooleanProperty(false);
    private final IntegerProperty autoSaveInterval = new SimpleIntegerProperty(DEFAULT_AUTO_SAVE_INTERVAL);
    private final BooleanProperty darkTheme = new SimpleBooleanProperty(false);
    private final StringProperty highlightColor = new SimpleStringProperty(DEFAULT_HIGHLIGHT_COLOR);

    private final Properties properties;
    private Path configPath;

    private static Settings instance;

    /**
     * Gets the singleton Settings instance.
     *
     * @return the Settings instance
     */
    public static synchronized Settings getInstance() {
        if (instance == null) {
            instance = new Settings();
        }
        return instance;
    }

    /**
     * Resets the singleton instance. Used for testing.
     */
    public static synchronized void resetInstance() {
        instance = null;
    }

    /**
     * Private constructor for singleton pattern.
     */
    private Settings() {
        properties = new Properties();
        String userHome = System.getProperty("user.home");
        configPath = Paths.get(userHome, ".mytexteditor", "settings.properties");
        load();
    }

    /**
     * Constructor with custom config path for testing.
     *
     * @param customConfigPath the custom config path
     */
    private Settings(Path customConfigPath) {
        properties = new Properties();
        this.configPath = customConfigPath;
    }

    /**
     * Loads settings from the configuration file.
     */
    public void load() {
        if (!Files.exists(configPath)) {
            return;
        }

        try (InputStream is = Files.newInputStream(configPath)) {
            properties.load(is);

            // Load auto-save enabled
            String autoSave = properties.getProperty("autoSave.enabled", "false");
            autoSaveEnabled.set(Boolean.parseBoolean(autoSave));

            // Load auto-save interval
            String interval = properties.getProperty("autoSave.interval", String.valueOf(DEFAULT_AUTO_SAVE_INTERVAL));
            try {
                int value = Integer.parseInt(interval);
                autoSaveInterval.set(clampInterval(value));
            } catch (NumberFormatException e) {
                autoSaveInterval.set(DEFAULT_AUTO_SAVE_INTERVAL);
            }

            // Load theme preference
            String theme = properties.getProperty("theme.dark", "false");
            darkTheme.set(Boolean.parseBoolean(theme));

            // Load highlight color
            String hlColor = properties.getProperty("editor.highlightColor", DEFAULT_HIGHLIGHT_COLOR);
            highlightColor.set(isValidColor(hlColor) ? hlColor : DEFAULT_HIGHLIGHT_COLOR);

        } catch (IOException e) {
            System.err.println("Failed to load settings: " + e.getMessage());
        }
    }

    /**
     * Validates a hex color string.
     *
     * @param color the color string to validate
     * @return true if valid hex color
     */
    private boolean isValidColor(String color) {
        if (color == null || color.isEmpty()) {
            return false;
        }
        return color.matches("^#[0-9A-Fa-f]{6}$");
    }

    /**
     * Saves settings to the configuration file.
     */
    public void save() {
        saveToPath(configPath);
    }

    /**
     * Saves settings to a specific path.
     *
     * @param path the path to save to
     */
    public void saveToPath(Path path) {
        try {
            // Create directory if it doesn't exist
            if (path.getParent() != null) {
                Files.createDirectories(path.getParent());
            }

            // Update properties
            properties.setProperty("autoSave.enabled", String.valueOf(autoSaveEnabled.get()));
            properties.setProperty("autoSave.interval", String.valueOf(autoSaveInterval.get()));
            properties.setProperty("theme.dark", String.valueOf(darkTheme.get()));
            properties.setProperty("editor.highlightColor", highlightColor.get());

            // Write to file
            try (OutputStream os = Files.newOutputStream(path)) {
                properties.store(os, "MyText Editor Settings");
            }
        } catch (IOException e) {
            System.err.println("Failed to save settings: " + e.getMessage());
        }
    }

    /**
     * Loads settings from a specific path.
     *
     * @param path the path to load from
     */
    public void loadFromPath(Path path) {
        if (!Files.exists(path)) {
            return;
        }

        try (InputStream is = Files.newInputStream(path)) {
            properties.load(is);

            // Load auto-save enabled
            String autoSave = properties.getProperty("autoSave.enabled", "false");
            autoSaveEnabled.set(Boolean.parseBoolean(autoSave));

            // Load auto-save interval
            String interval = properties.getProperty("autoSave.interval", String.valueOf(DEFAULT_AUTO_SAVE_INTERVAL));
            try {
                int value = Integer.parseInt(interval);
                autoSaveInterval.set(clampInterval(value));
            } catch (NumberFormatException e) {
                autoSaveInterval.set(DEFAULT_AUTO_SAVE_INTERVAL);
            }

            // Load theme preference
            String theme = properties.getProperty("theme.dark", "false");
            darkTheme.set(Boolean.parseBoolean(theme));

            // Load highlight color
            String hlColor = properties.getProperty("editor.highlightColor", DEFAULT_HIGHLIGHT_COLOR);
            highlightColor.set(isValidColor(hlColor) ? hlColor : DEFAULT_HIGHLIGHT_COLOR);

        } catch (IOException e) {
            System.err.println("Failed to load settings: " + e.getMessage());
        }
    }

    /**
     * Clamps the interval to valid range.
     *
     * @param interval the interval to clamp
     * @return clamped interval
     */
    private int clampInterval(int interval) {
        return Math.max(MIN_AUTO_SAVE_INTERVAL, Math.min(MAX_AUTO_SAVE_INTERVAL, interval));
    }

    // Auto-save enabled property
    public boolean isAutoSaveEnabled() {
        return autoSaveEnabled.get();
    }

    public void setAutoSaveEnabled(boolean enabled) {
        autoSaveEnabled.set(enabled);
    }

    public BooleanProperty autoSaveEnabledProperty() {
        return autoSaveEnabled;
    }

    // Auto-save interval property
    public int getAutoSaveInterval() {
        return autoSaveInterval.get();
    }

    public void setAutoSaveInterval(int interval) {
        autoSaveInterval.set(clampInterval(interval));
    }

    public IntegerProperty autoSaveIntervalProperty() {
        return autoSaveInterval;
    }

    // Dark theme property
    public boolean isDarkTheme() {
        return darkTheme.get();
    }

    public void setDarkTheme(boolean dark) {
        darkTheme.set(dark);
    }

    public BooleanProperty darkThemeProperty() {
        return darkTheme;
    }

    /**
     * Gets the auto-save interval in a human-readable format.
     *
     * @return formatted interval string
     */
    public String getAutoSaveIntervalDisplay() {
        int ms = getAutoSaveInterval();
        if (ms < 60000) {
            return (ms / 1000) + " seconds";
        } else {
            return (ms / 60000) + " minutes";
        }
    }

    // Highlight color property
    public String getHighlightColor() {
        return highlightColor.get();
    }

    public void setHighlightColor(String color) {
        if (isValidColor(color)) {
            highlightColor.set(color);
        }
    }

    public StringProperty highlightColorProperty() {
        return highlightColor;
    }
}
