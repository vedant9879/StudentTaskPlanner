package com.example.studenttaskplanner;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.example.studenttaskplanner.data.TaskStorageManager;
import com.example.studenttaskplanner.model.Task;
import com.example.studenttaskplanner.util.NavHelper;
import com.example.studenttaskplanner.util.ThemeHelper;
import com.example.studenttaskplanner.util.UiUtils;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.snackbar.Snackbar;

import java.util.List;

/**
 * Screen 4: Settings Screen allowing personalization, Light/Dark theme switching,
 * default priority & sort order, storage metrics, sample data loading, and clearing data.
 */
public class SettingsActivity extends AppCompatActivity {

    private TaskStorageManager storage;
    private View rootView;

    private TextView tvStudentNameValue;
    private TextView tvThemeValue;
    private TextView tvDefaultPriorityValue;
    private TextView tvDefaultSortValue;
    private MaterialSwitch switchShowCompletedHome;
    private TextView tvStorageSummary;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        storage = new TaskStorageManager(this);
        ThemeHelper.applySavedTheme(storage);
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_settings);

        rootView = findViewById(R.id.rootSettings);
        UiUtils.applySystemBarInsets(rootView);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        UiUtils.setupToolbarBack(this, toolbar);

        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        NavHelper.setupBottomNav(this, bottomNav, R.id.nav_settings);

        bindViews();
        setupListeners();
        refreshValues();
    }

    @Override
    protected void onResume() {
        super.onResume();
        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        bottomNav.setSelectedItemId(R.id.nav_settings);
        refreshValues();
    }

    private void bindViews() {
        tvStudentNameValue = findViewById(R.id.tvStudentNameValue);
        tvThemeValue = findViewById(R.id.tvThemeValue);
        tvDefaultPriorityValue = findViewById(R.id.tvDefaultPriorityValue);
        tvDefaultSortValue = findViewById(R.id.tvDefaultSortValue);
        switchShowCompletedHome = findViewById(R.id.switchShowCompletedHome);
        tvStorageSummary = findViewById(R.id.tvStorageSummary);
    }

    private void setupListeners() {
        findViewById(R.id.rowStudentName).setOnClickListener(v -> showNameDialog());
        findViewById(R.id.rowTheme).setOnClickListener(v -> showThemeDialog());
        findViewById(R.id.rowDefaultPriority).setOnClickListener(v -> showPriorityDialog());
        findViewById(R.id.rowDefaultSort).setOnClickListener(v -> showSortDialog());

        switchShowCompletedHome.setOnCheckedChangeListener((buttonView, isChecked) ->
                storage.setShowCompletedOnHome(isChecked));

        findViewById(R.id.rowLoadSamples).setOnClickListener(v -> {
            int added = storage.loadSampleTasks();
            refreshValues();
            Snackbar.make(rootView, getString(R.string.msg_samples_loaded, added), Snackbar.LENGTH_SHORT).show();
        });

        findViewById(R.id.rowClearCompleted).setOnClickListener(v -> confirmClearCompleted());
        findViewById(R.id.rowClearAll).setOnClickListener(v -> confirmClearAll());
        findViewById(R.id.rowOpenAbout).setOnClickListener(v -> {
            Intent intent = new Intent(this, AboutActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
        });
    }

    private void refreshValues() {
        tvStudentNameValue.setText(storage.getStudentName());
        tvThemeValue.setText(getThemeLabel(storage.getThemeMode()));
        tvDefaultPriorityValue.setText(getPriorityLabel(storage.getDefaultPriority()));
        tvDefaultSortValue.setText(getSortLabel(storage.getDefaultSort()));
        switchShowCompletedHome.setChecked(storage.isShowCompletedOnHome());
        tvStorageSummary.setText(storage.getStorageSummary());
    }

    private void showNameDialog() {
        EditText input = new EditText(this);
        input.setHint(R.string.hint_your_name);
        input.setText(storage.getStudentName());
        input.setSingleLine(true);
        input.setSelection(input.getText().length());

        FrameLayout container = new FrameLayout(this);
        int padPx = Math.round(20 * getResources().getDisplayMetrics().density);
        container.setPadding(padPx, padPx / 2, padPx, 0);
        container.addView(input);

        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.dialog_name_title)
                .setView(container)
                .setNegativeButton(R.string.action_cancel, null)
                .setPositiveButton(R.string.action_save, (dialog, which) -> {
                    String entered = input.getText() == null ? "" : input.getText().toString().trim();
                    if (entered.isEmpty()) {
                        Snackbar.make(rootView, R.string.error_name_empty, Snackbar.LENGTH_SHORT).show();
                        return;
                    }
                    storage.setStudentName(entered);
                    refreshValues();
                    Snackbar.make(rootView, R.string.msg_name_saved, Snackbar.LENGTH_SHORT).show();
                })
                .show();
    }

    private void showThemeDialog() {
        String[] labels = new String[]{
                getString(R.string.theme_system),
                getString(R.string.theme_light),
                getString(R.string.theme_dark)
        };
        String[] modes = new String[]{
                ThemeHelper.THEME_SYSTEM,
                ThemeHelper.THEME_LIGHT,
                ThemeHelper.THEME_DARK
        };
        String current = storage.getThemeMode();
        int checked = 0;
        for (int i = 0; i < modes.length; i++) {
            if (modes[i].equals(current)) {
                checked = i;
                break;
            }
        }
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.pref_theme)
                .setSingleChoiceItems(labels, checked, (dialog, which) -> {
                    String selected = modes[which];
                    storage.setThemeMode(selected);
                    dialog.dismiss();
                    ThemeHelper.applyTheme(selected);
                    refreshValues();
                })
                .setNegativeButton(R.string.action_cancel, null)
                .show();
    }

    private void showPriorityDialog() {
        String[] labels = new String[]{
                getString(R.string.priority_low),
                getString(R.string.priority_medium),
                getString(R.string.priority_high)
        };
        String[] values = new String[]{
                Task.PRIORITY_LOW,
                Task.PRIORITY_MEDIUM,
                Task.PRIORITY_HIGH
        };
        String current = storage.getDefaultPriority();
        int checked = 1;
        for (int i = 0; i < values.length; i++) {
            if (values[i].equals(current)) {
                checked = i;
                break;
            }
        }
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.pref_default_priority)
                .setSingleChoiceItems(labels, checked, (dialog, which) -> {
                    storage.setDefaultPriority(values[which]);
                    refreshValues();
                    dialog.dismiss();
                })
                .setNegativeButton(R.string.action_cancel, null)
                .show();
    }

    private void showSortDialog() {
        String[] labels = new String[]{
                getString(R.string.sort_due_date),
                getString(R.string.sort_priority),
                getString(R.string.sort_name),
                getString(R.string.sort_recent)
        };
        String[] values = new String[]{
                TaskStorageManager.SORT_DUE_DATE,
                TaskStorageManager.SORT_PRIORITY,
                TaskStorageManager.SORT_TITLE,
                TaskStorageManager.SORT_RECENT
        };
        String current = storage.getDefaultSort();
        int checked = 0;
        for (int i = 0; i < values.length; i++) {
            if (values[i].equals(current)) {
                checked = i;
                break;
            }
        }
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.pref_default_sort)
                .setSingleChoiceItems(labels, checked, (dialog, which) -> {
                    storage.setDefaultSort(values[which]);
                    refreshValues();
                    dialog.dismiss();
                })
                .setNegativeButton(R.string.action_cancel, null)
                .show();
    }

    private void confirmClearCompleted() {
        List<Task> tasks = storage.getAllTasks();
        int completedCount = 0;
        for (Task t : tasks) {
            if (t.isCompleted()) completedCount++;
        }
        if (completedCount == 0) {
            Snackbar.make(rootView, R.string.msg_no_completed_to_clear, Snackbar.LENGTH_SHORT).show();
            return;
        }
        final int count = completedCount;
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.dialog_clear_completed_title)
                .setMessage(getString(R.string.dialog_clear_completed_msg, count))
                .setNegativeButton(R.string.action_cancel, null)
                .setPositiveButton(R.string.action_delete, (dialog, which) -> {
                    int cleared = storage.clearCompletedTasks();
                    refreshValues();
                    Snackbar.make(rootView, getString(R.string.msg_completed_cleared, cleared), Snackbar.LENGTH_SHORT).show();
                })
                .show();
    }

    private void confirmClearAll() {
        int total = storage.getAllTasks().size();
        if (total == 0) {
            Snackbar.make(rootView, R.string.msg_no_tasks_to_clear, Snackbar.LENGTH_SHORT).show();
            return;
        }
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.dialog_clear_all_title)
                .setMessage(getString(R.string.dialog_clear_all_msg, total))
                .setNegativeButton(R.string.action_cancel, null)
                .setPositiveButton(R.string.action_delete, (dialog, which) -> {
                    storage.clearAllTasks();
                    refreshValues();
                    Snackbar.make(rootView, R.string.msg_all_cleared, Snackbar.LENGTH_SHORT).show();
                })
                .show();
    }

    private String getThemeLabel(String mode) {
        if (ThemeHelper.THEME_LIGHT.equals(mode)) return getString(R.string.theme_light);
        if (ThemeHelper.THEME_DARK.equals(mode)) return getString(R.string.theme_dark);
        return getString(R.string.theme_system);
    }

    private String getPriorityLabel(String priority) {
        if (Task.PRIORITY_HIGH.equals(priority)) return getString(R.string.priority_high);
        if (Task.PRIORITY_LOW.equals(priority)) return getString(R.string.priority_low);
        return getString(R.string.priority_medium);
    }

    private String getSortLabel(String mode) {
        if (TaskStorageManager.SORT_PRIORITY.equals(mode)) return getString(R.string.sort_priority);
        if (TaskStorageManager.SORT_TITLE.equals(mode)) return getString(R.string.sort_name);
        if (TaskStorageManager.SORT_RECENT.equals(mode)) return getString(R.string.sort_recent);
        return getString(R.string.sort_due_date);
    }
}
