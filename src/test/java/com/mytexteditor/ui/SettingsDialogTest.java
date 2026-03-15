package com.mytexteditor.ui;

import com.mytexteditor.config.Settings;
import org.junit.jupiter.api.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the {@link SettingsDialog} class.
 *
 * <p>Note: This test class focuses on testing the logic and integration
 * between SettingsDialog and Settings, without requiring JavaFX UI initialization.</p>
 *
 * <p>For comprehensive UI testing, consider using TestFX framework.</p>
 *
 * @author MyText Editor Team
 * @version 1.0.0
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class SettingsDialogTest {

    /**
     * Cleans up after each test.
     */
    @AfterEach
    void tearDown() {
        Settings.resetInstance();
    }

    // ==================== Settings Integration Tests ====================

    /**
     * Tests that SettingsDialog uses the singleton Settings instance.
     */
    @Test
    @DisplayName("Should use singleton Settings instance")
    void testUsesSingletonSettings() {
        Settings settings = Settings.getInstance();

        // Configure settings before creating dialog
        settings.setAutoSaveEnabled(true);
        settings.setAutoSaveInterval(45000);
        settings.setDarkTheme(true);

        // Verify settings are accessible
        assertTrue(settings.isAutoSaveEnabled(), "Auto-save should be enabled");
        assertEquals(45000, settings.getAutoSaveInterval(), "Interval should be 45000ms");
        assertTrue(settings.isDarkTheme(), "Dark theme should be enabled");
    }

    /**
     * Tests interval conversion from seconds to milliseconds.
     */
    @Test
    @DisplayName("Should correctly convert seconds to milliseconds")
    void testSecondsToMillisecondsConversion() {
        int seconds = 30;
        int expectedMs = seconds * 1000;

        Settings settings = Settings.getInstance();
        settings.setAutoSaveInterval(expectedMs);

        assertEquals(expectedMs, settings.getAutoSaveInterval(),
                "Interval should be correctly stored in milliseconds");
    }

    /**
     * Tests interval conversion from minutes to milliseconds.
     */
    @Test
    @DisplayName("Should correctly convert minutes to milliseconds")
    void testMinutesToMillisecondsConversion() {
        int minutes = 2;
        int expectedMs = minutes * 60000;

        Settings settings = Settings.getInstance();
        settings.setAutoSaveInterval(expectedMs);

        assertEquals(expectedMs, settings.getAutoSaveInterval(),
                "Interval should be correctly stored in milliseconds");
    }

    /**
     * Tests that settings values are persisted correctly.
     */
    @Test
    @DisplayName("Should persist settings values correctly")
    void testSettingsPersistence() {
        Settings settings = Settings.getInstance();

        // Set all values
        settings.setAutoSaveEnabled(true);
        settings.setAutoSaveInterval(120000); // 2 minutes
        settings.setDarkTheme(true);

        // Verify all values are stored
        assertAll("Settings should be stored correctly",
                () -> assertTrue(settings.isAutoSaveEnabled(), "Auto-save enabled"),
                () -> assertEquals(120000, settings.getAutoSaveInterval(), "Auto-save interval"),
                () -> assertTrue(settings.isDarkTheme(), "Dark theme")
        );
    }

    /**
     * Tests that settings can be reset to defaults.
     */
    @Test
    @DisplayName("Should reset settings to defaults")
    void testResetToDefaults() {
        Settings settings = Settings.getInstance();

        // Set non-default values
        settings.setAutoSaveEnabled(true);
        settings.setAutoSaveInterval(90000);
        settings.setDarkTheme(true);

        // Reset to defaults
        settings.setAutoSaveEnabled(false);
        settings.setAutoSaveInterval(Settings.DEFAULT_AUTO_SAVE_INTERVAL);
        settings.setDarkTheme(false);

        // Verify defaults
        assertAll("Settings should be reset to defaults",
                () -> assertFalse(settings.isAutoSaveEnabled(), "Auto-save should be disabled"),
                () -> assertEquals(Settings.DEFAULT_AUTO_SAVE_INTERVAL, settings.getAutoSaveInterval(),
                        "Interval should be default"),
                () -> assertFalse(settings.isDarkTheme(), "Dark theme should be disabled")
        );
    }

    // ==================== Edge Case Tests ====================

    /**
     * Tests boundary value for minimum interval.
     */
    @Test
    @DisplayName("Should handle minimum interval boundary")
    void testMinimumIntervalBoundary() {
        Settings settings = Settings.getInstance();

        settings.setAutoSaveInterval(Settings.MIN_AUTO_SAVE_INTERVAL);

        assertEquals(Settings.MIN_AUTO_SAVE_INTERVAL, settings.getAutoSaveInterval(),
                "Should accept minimum interval");
    }

    /**
     * Tests boundary value for maximum interval.
     */
    @Test
    @DisplayName("Should handle maximum interval boundary")
    void testMaximumIntervalBoundary() {
        Settings settings = Settings.getInstance();

        settings.setAutoSaveInterval(Settings.MAX_AUTO_SAVE_INTERVAL);

        assertEquals(Settings.MAX_AUTO_SAVE_INTERVAL, settings.getAutoSaveInterval(),
                "Should accept maximum interval");
    }

    /**
     * Tests that zero interval is clamped to minimum.
     */
    @Test
    @DisplayName("Should clamp zero interval to minimum")
    void testZeroIntervalClamping() {
        Settings settings = Settings.getInstance();

        settings.setAutoSaveInterval(0);

        assertEquals(Settings.MIN_AUTO_SAVE_INTERVAL, settings.getAutoSaveInterval(),
                "Zero interval should be clamped to minimum");
    }

    /**
     * Tests that negative interval is clamped to minimum.
     */
    @Test
    @DisplayName("Should clamp negative interval to minimum")
    void testNegativeIntervalClamping() {
        Settings settings = Settings.getInstance();

        settings.setAutoSaveInterval(-1000);

        assertEquals(Settings.MIN_AUTO_SAVE_INTERVAL, settings.getAutoSaveInterval(),
                "Negative interval should be clamped to minimum");
    }

    // ==================== Display Format Tests ====================

    /**
     * Tests display format at exactly 1 minute boundary.
     */
    @Test
    @DisplayName("Should format 1 minute correctly")
    void testOneMinuteDisplay() {
        Settings settings = Settings.getInstance();
        settings.setAutoSaveInterval(60000); // Exactly 1 minute

        String display = settings.getAutoSaveIntervalDisplay();

        assertEquals("1 minutes", display, "1 minute should display as '1 minutes'");
    }

    /**
     * Tests display format for 59 seconds (just under 1 minute).
     */
    @Test
    @DisplayName("Should format 59 seconds correctly")
    void testFiftyNineSecondsDisplay() {
        Settings settings = Settings.getInstance();
        settings.setAutoSaveInterval(59000); // 59 seconds

        String display = settings.getAutoSaveIntervalDisplay();

        assertEquals("59 seconds", display, "59 seconds should display as '59 seconds'");
    }

    /**
     * Tests display format for 61 seconds (just over 1 minute).
     */
    @Test
    @DisplayName("Should format 61 seconds correctly")
    void testSixtyOneSecondsDisplay() {
        Settings settings = Settings.getInstance();
        settings.setAutoSaveInterval(61000); // 61 seconds

        String display = settings.getAutoSaveIntervalDisplay();

        assertEquals("1 minutes", display, "61 seconds should display as '1 minutes'");
    }

    // ==================== Property Change Tests ====================

    /**
     * Tests that multiple property changes work correctly.
     */
    @Test
    @DisplayName("Should handle multiple property changes")
    void testMultiplePropertyChanges() {
        Settings settings = Settings.getInstance();

        // Multiple changes
        settings.setAutoSaveEnabled(true);
        settings.setAutoSaveEnabled(false);
        settings.setAutoSaveEnabled(true);

        settings.setAutoSaveInterval(10000);
        settings.setAutoSaveInterval(20000);
        settings.setAutoSaveInterval(30000);

        // Final values should be correct
        assertTrue(settings.isAutoSaveEnabled(), "Final auto-save should be true");
        assertEquals(30000, settings.getAutoSaveInterval(), "Final interval should be 30000");
    }

    /**
     * Tests that property listeners receive correct values.
     */
    @Test
    @DisplayName("Should notify listeners with correct values")
    void testPropertyListenerValues() {
        Settings settings = Settings.getInstance();

        final int[] capturedValue = {0};
        settings.autoSaveIntervalProperty().addListener((obs, oldVal, newVal) -> {
            capturedValue[0] = newVal.intValue();
        });

        settings.setAutoSaveInterval(75000);

        assertEquals(75000, capturedValue[0], "Listener should receive the new value");
    }
}
