package com.mytexteditor.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the {@link Settings} class.
 *
 * <p>This test class verifies:</p>
 * <ul>
 *   <li>Singleton pattern implementation</li>
 *   <li>Default values</li>
 *   <li>Property getters and setters</li>
 *   <li>Interval clamping</li>
 *   <li>Persistence (save and load)</li>
 *   <li>Display formatting</li>
 * </ul>
 *
 * @author MyText Editor Team
 * @version 1.0.0
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class SettingsTest {

    @TempDir
    Path tempDir;

    private Path configFile;

    /**
     * Sets up the test environment before each test.
     * Creates a temporary config file path.
     */
    @BeforeEach
    void setUp() {
        configFile = tempDir.resolve("settings.properties");
    }

    /**
     * Cleans up after each test by resetting the Settings singleton.
     */
    @AfterEach
    void tearDown() {
        // Reset singleton instance for clean state between tests
        Settings.resetInstance();
    }

    // ==================== Singleton Pattern Tests ====================

    /**
     * Tests that Settings follows the singleton pattern.
     * Multiple calls to getInstance() should return the same object.
     */
    @Test
    @DisplayName("Should return same instance (singleton pattern)")
    void testSingletonPattern() {
        Settings instance1 = Settings.getInstance();
        Settings instance2 = Settings.getInstance();

        assertSame(instance1, instance2, "getInstance() should return the same object");
    }

    // ==================== Default Value Tests ====================

    /**
     * Tests that auto-save is disabled by default.
     */
    @Test
    @DisplayName("Should have auto-save disabled by default")
    void testDefaultAutoSaveEnabled() {
        Settings settings = Settings.getInstance();

        assertFalse(settings.isAutoSaveEnabled(), "Auto-save should be disabled by default");
    }

    /**
     * Tests that default auto-save interval is 30 seconds.
     */
    @Test
    @DisplayName("Should have default auto-save interval of 30 seconds")
    void testDefaultAutoSaveInterval() {
        Settings settings = Settings.getInstance();

        assertEquals(Settings.DEFAULT_AUTO_SAVE_INTERVAL, settings.getAutoSaveInterval(),
                "Default interval should be 30000ms (30 seconds)");
    }

    /**
     * Tests that dark theme is disabled by default.
     */
    @Test
    @DisplayName("Should have dark theme disabled by default")
    void testDefaultDarkTheme() {
        Settings settings = Settings.getInstance();

        assertFalse(settings.isDarkTheme(), "Dark theme should be disabled by default");
    }

    // ==================== Property Tests ====================

    /**
     * Tests setting and getting auto-save enabled property.
     */
    @Test
    @DisplayName("Should set and get auto-save enabled property")
    void testAutoSaveEnabledProperty() {
        Settings settings = Settings.getInstance();

        // Test setting to true
        settings.setAutoSaveEnabled(true);
        assertTrue(settings.isAutoSaveEnabled(), "Auto-save should be enabled after setting");

        // Test setting to false
        settings.setAutoSaveEnabled(false);
        assertFalse(settings.isAutoSaveEnabled(), "Auto-save should be disabled after setting");
    }

    /**
     * Tests the auto-save enabled property binding.
     */
    @Test
    @DisplayName("Should support property binding for auto-save enabled")
    void testAutoSaveEnabledBinding() {
        Settings settings = Settings.getInstance();

        final boolean[] propertyChanged = {false};
        settings.autoSaveEnabledProperty().addListener((obs, oldVal, newVal) -> {
            propertyChanged[0] = true;
        });

        settings.setAutoSaveEnabled(true);

        assertTrue(propertyChanged[0], "Property change listener should be called");
    }

    /**
     * Tests setting and getting dark theme property.
     */
    @Test
    @DisplayName("Should set and get dark theme property")
    void testDarkThemeProperty() {
        Settings settings = Settings.getInstance();

        settings.setDarkTheme(true);
        assertTrue(settings.isDarkTheme(), "Dark theme should be enabled after setting");

        settings.setDarkTheme(false);
        assertFalse(settings.isDarkTheme(), "Dark theme should be disabled after setting");
    }

    /**
     * Tests the dark theme property binding.
     */
    @Test
    @DisplayName("Should support property binding for dark theme")
    void testDarkThemeBinding() {
        Settings settings = Settings.getInstance();

        final boolean[] propertyChanged = {false};
        settings.darkThemeProperty().addListener((obs, oldVal, newVal) -> {
            propertyChanged[0] = true;
        });

        settings.setDarkTheme(true);

        assertTrue(propertyChanged[0], "Property change listener should be called");
    }

    // ==================== Interval Clamping Tests ====================

    /**
     * Tests that interval values below minimum are clamped.
     */
    @Test
    @DisplayName("Should clamp interval to minimum value")
    void testIntervalClampingMinimum() {
        Settings settings = Settings.getInstance();

        settings.setAutoSaveInterval(Settings.MIN_AUTO_SAVE_INTERVAL - 1000);

        assertEquals(Settings.MIN_AUTO_SAVE_INTERVAL, settings.getAutoSaveInterval(),
                "Interval should be clamped to minimum");
    }

    /**
     * Tests that interval values above maximum are clamped.
     */
    @Test
    @DisplayName("Should clamp interval to maximum value")
    void testIntervalClampingMaximum() {
        Settings settings = Settings.getInstance();

        settings.setAutoSaveInterval(Settings.MAX_AUTO_SAVE_INTERVAL + 1000);

        assertEquals(Settings.MAX_AUTO_SAVE_INTERVAL, settings.getAutoSaveInterval(),
                "Interval should be clamped to maximum");
    }

    /**
     * Tests that valid interval values are accepted.
     */
    @Test
    @DisplayName("Should accept valid interval values")
    void testValidIntervalValues() {
        Settings settings = Settings.getInstance();

        int validInterval = 60000; // 1 minute
        settings.setAutoSaveInterval(validInterval);

        assertEquals(validInterval, settings.getAutoSaveInterval(),
                "Valid interval should be accepted");
    }

    /**
     * Tests the auto-save interval property binding.
     */
    @Test
    @DisplayName("Should support property binding for auto-save interval")
    void testAutoSaveIntervalBinding() {
        Settings settings = Settings.getInstance();

        final boolean[] propertyChanged = {false};
        settings.autoSaveIntervalProperty().addListener((obs, oldVal, newVal) -> {
            propertyChanged[0] = true;
        });

        settings.setAutoSaveInterval(45000);

        assertTrue(propertyChanged[0], "Property change listener should be called");
    }

    // ==================== Display Format Tests ====================

    /**
     * Tests display format for intervals less than 1 minute.
     */
    @Test
    @DisplayName("Should format interval in seconds when less than 1 minute")
    void testIntervalDisplayInSeconds() {
        Settings settings = Settings.getInstance();
        settings.setAutoSaveInterval(30000); // 30 seconds

        String display = settings.getAutoSaveIntervalDisplay();

        assertEquals("30 seconds", display, "Should display in seconds");
    }

    /**
     * Tests display format for intervals greater than or equal to 1 minute.
     */
    @Test
    @DisplayName("Should format interval in minutes when 1 minute or more")
    void testIntervalDisplayInMinutes() {
        Settings settings = Settings.getInstance();
        settings.setAutoSaveInterval(120000); // 2 minutes

        String display = settings.getAutoSaveIntervalDisplay();

        assertEquals("2 minutes", display, "Should display in minutes");
    }

    // ==================== Persistence Tests ====================

    /**
     * Tests saving settings to a file.
     */
    @Test
    @DisplayName("Should save settings to file")
    void testSaveSettings() throws IOException {
        Settings settings = Settings.getInstance();

        // Configure settings
        settings.setAutoSaveEnabled(true);
        settings.setAutoSaveInterval(45000);
        settings.setDarkTheme(true);

        // Save to temp file
        settings.saveToPath(configFile);

        // Verify file exists
        assertTrue(Files.exists(configFile), "Config file should be created");

        // Verify content
        Properties props = new Properties();
        props.load(Files.newInputStream(configFile));

        assertEquals("true", props.getProperty("autoSave.enabled"), "Auto-save enabled should be saved");
        assertEquals("45000", props.getProperty("autoSave.interval"), "Interval should be saved");
        assertEquals("true", props.getProperty("theme.dark"), "Dark theme should be saved");
    }

    /**
     * Tests loading settings from a file.
     */
    @Test
    @DisplayName("Should load settings from file")
    void testLoadSettings() throws IOException {
        // Create a properties file
        Properties props = new Properties();
        props.setProperty("autoSave.enabled", "true");
        props.setProperty("autoSave.interval", "60000");
        props.setProperty("theme.dark", "true");

        try (var out = Files.newOutputStream(configFile)) {
            props.store(out, "Test Settings");
        }

        // Load settings
        Settings settings = Settings.getInstance();
        settings.loadFromPath(configFile);

        // Verify loaded values
        assertTrue(settings.isAutoSaveEnabled(), "Auto-save enabled should be loaded");
        assertEquals(60000, settings.getAutoSaveInterval(), "Interval should be loaded");
        assertTrue(settings.isDarkTheme(), "Dark theme should be loaded");
    }

    /**
     * Tests loading settings when file doesn't exist.
     * Should use default values without error.
     */
    @Test
    @DisplayName("Should use defaults when config file doesn't exist")
    void testLoadSettingsFileNotExists() {
        Settings settings = Settings.getInstance();

        // Load from non-existent file
        settings.loadFromPath(tempDir.resolve("nonexistent.properties"));

        // Should have default values
        assertFalse(settings.isAutoSaveEnabled(), "Should have default auto-save enabled value");
        assertEquals(Settings.DEFAULT_AUTO_SAVE_INTERVAL, settings.getAutoSaveInterval(),
                "Should have default interval");
        assertFalse(settings.isDarkTheme(), "Should have default dark theme value");
    }

    /**
     * Tests that invalid interval values in file are handled gracefully.
     */
    @Test
    @DisplayName("Should handle invalid interval values in config file")
    void testLoadInvalidInterval() throws IOException {
        // Create a properties file with invalid interval
        Properties props = new Properties();
        props.setProperty("autoSave.enabled", "true");
        props.setProperty("autoSave.interval", "not_a_number");

        try (var out = Files.newOutputStream(configFile)) {
            props.store(out, "Test Settings");
        }

        // Load settings - should not throw exception
        Settings settings = Settings.getInstance();
        settings.loadFromPath(configFile);

        // Should fall back to default
        assertEquals(Settings.DEFAULT_AUTO_SAVE_INTERVAL, settings.getAutoSaveInterval(),
                "Should use default interval for invalid value");
    }

    /**
     * Tests saving and loading round-trip.
     */
    @Test
    @DisplayName("Should preserve settings through save and load cycle")
    void testSaveLoadRoundTrip() throws IOException {
        Settings settings = Settings.getInstance();

        // Set custom values
        settings.setAutoSaveEnabled(true);
        settings.setAutoSaveInterval(90000); // 1.5 minutes
        settings.setDarkTheme(true);

        // Save
        settings.saveToPath(configFile);

        // Reset to defaults
        settings.setAutoSaveEnabled(false);
        settings.setAutoSaveInterval(Settings.DEFAULT_AUTO_SAVE_INTERVAL);
        settings.setDarkTheme(false);

        // Load
        settings.loadFromPath(configFile);

        // Verify values are restored
        assertTrue(settings.isAutoSaveEnabled(), "Auto-save should be restored");
        assertEquals(90000, settings.getAutoSaveInterval(), "Interval should be restored");
        assertTrue(settings.isDarkTheme(), "Dark theme should be restored");
    }
}
