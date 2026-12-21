package com.example.studenttaskplanner.util;

import androidx.appcompat.app.AppCompatDelegate;

import com.example.studenttaskplanner.data.TaskStorageManager;

/**
 * Applies persisted Light / Dark / System theme mode consistently across activities.
 */
public final class ThemeHelper {

    public static final String THEME_SYSTEM = "SYSTEM";
    public static final String THEME_LIGHT = "LIGHT";
    public static final String THEME_DARK = "DARK";

    private ThemeHelper() {
    }

    public static void applySavedTheme(TaskStorageManager storage) {
        applyTheme(storage.getThemeMode());
    }

    public static void applyTheme(String mode) {
        int nightMode;
        if (THEME_LIGHT.equals(mode)) {
            nightMode = AppCompatDelegate.MODE_NIGHT_NO;
        } else if (THEME_DARK.equals(mode)) {
            nightMode = AppCompatDelegate.MODE_NIGHT_YES;
        } else {
            nightMode = AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM;
        }
        AppCompatDelegate.setDefaultNightMode(nightMode);
    }
}
