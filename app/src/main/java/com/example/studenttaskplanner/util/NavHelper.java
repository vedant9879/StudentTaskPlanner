package com.example.studenttaskplanner.util;

import android.app.Activity;
import android.content.Intent;

import com.example.studenttaskplanner.AboutActivity;
import com.example.studenttaskplanner.MainActivity;
import com.example.studenttaskplanner.R;
import com.example.studenttaskplanner.SettingsActivity;
import com.example.studenttaskplanner.TaskListActivity;
import com.google.android.material.bottomnavigation.BottomNavigationView;

/**
 * Shared BottomNavigationView wiring across the primary screens to avoid
 * duplicate navigation code and prevent stacking duplicate activity instances.
 */
public final class NavHelper {

    private NavHelper() {
    }

    public static void setupBottomNav(Activity activity, BottomNavigationView bottomNav, int activeMenuId) {
        bottomNav.setSelectedItemId(activeMenuId);
        bottomNav.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == activeMenuId) {
                return true;
            }
            Class<?> target = null;
            if (itemId == R.id.nav_home) {
                target = MainActivity.class;
            } else if (itemId == R.id.nav_tasks) {
                target = TaskListActivity.class;
            } else if (itemId == R.id.nav_settings) {
                target = SettingsActivity.class;
            } else if (itemId == R.id.nav_about) {
                target = AboutActivity.class;
            }
            if (target == null) {
                return false;
            }
            Intent intent = new Intent(activity, target);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            activity.startActivity(intent);
            activity.overridePendingTransition(0, 0);
            if (!(activity instanceof MainActivity) && target != MainActivity.class) {
                activity.finish();
            }
            return true;
        });
    }
}
