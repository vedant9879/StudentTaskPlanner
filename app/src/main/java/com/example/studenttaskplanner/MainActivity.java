package com.example.studenttaskplanner;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studenttaskplanner.adapter.TaskAdapter;
import com.example.studenttaskplanner.data.TaskStorageManager;
import com.example.studenttaskplanner.model.Task;
import com.example.studenttaskplanner.util.DateUtils;
import com.example.studenttaskplanner.util.NavHelper;
import com.example.studenttaskplanner.util.ThemeHelper;
import com.example.studenttaskplanner.util.UiUtils;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.List;

/**
 * Screen 1: Home Dashboard showing greeting, study progress summary,
 * overdue alert banner, quick actions, and upcoming tasks preview.
 */
public class MainActivity extends AppCompatActivity implements TaskAdapter.OnTaskInteractionListener {

    private static final int MAX_HOME_PREVIEW_TASKS = 4;

    private TaskStorageManager storage;
    private TaskAdapter adapter;

    private View rootView;
    private TextView tvTodayDate;
    private TextView tvGreeting;
    private TextView tvProgressPercent;
    private TextView tvProgressSubtitle;
    private LinearProgressIndicator progressOverall;
    private TextView tvStatTotal;
    private TextView tvStatPending;
    private TextView tvStatCompleted;
    private LinearLayout layoutOverdueBanner;
    private TextView tvOverdueBanner;
    private RecyclerView rvHomeTasks;
    private MaterialCardView cardHomeEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        storage = new TaskStorageManager(this);
        ThemeHelper.applySavedTheme(storage);
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        rootView = findViewById(R.id.main);
        UiUtils.applySystemBarInsets(rootView);

        bindViews();
        setupStatCardStyling();
        setupRecyclerView();
        setupActions();
        refreshDashboard();
    }

    @Override
    protected void onResume() {
        super.onResume();
        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        bottomNav.setSelectedItemId(R.id.nav_home);
        refreshDashboard();
    }

    private void bindViews() {
        tvTodayDate = findViewById(R.id.tvTodayDate);
        tvGreeting = findViewById(R.id.tvGreeting);
        tvProgressPercent = findViewById(R.id.tvProgressPercent);
        tvProgressSubtitle = findViewById(R.id.tvProgressSubtitle);
        progressOverall = findViewById(R.id.progressOverall);
        tvStatTotal = findViewById(R.id.tvStatTotal);
        tvStatPending = findViewById(R.id.tvStatPending);
        tvStatCompleted = findViewById(R.id.tvStatCompleted);
        layoutOverdueBanner = findViewById(R.id.layoutOverdueBanner);
        tvOverdueBanner = findViewById(R.id.tvOverdueBanner);
        rvHomeTasks = findViewById(R.id.rvHomeTasks);
        cardHomeEmpty = findViewById(R.id.cardHomeEmpty);
    }

    private void setupStatCardStyling() {
        View statTotal = findViewById(R.id.statCardTotal);
        View statPending = findViewById(R.id.statCardPending);
        View statCompleted = findViewById(R.id.statCardCompleted);

        UiUtils.applyRoundedTint(statTotal, ContextCompat.getColor(this, R.color.primary_container), 12f);
        UiUtils.applyRoundedTint(statPending, ContextCompat.getColor(this, R.color.tertiary_container), 12f);
        UiUtils.applyRoundedTint(statCompleted, ContextCompat.getColor(this, R.color.secondary_container), 12f);
        UiUtils.applyRoundedTint(layoutOverdueBanner, ContextCompat.getColor(this, R.color.error_container), 12f);
    }

    private void setupRecyclerView() {
        adapter = new TaskAdapter(this);
        rvHomeTasks.setLayoutManager(new LinearLayoutManager(this));
        rvHomeTasks.setAdapter(adapter);
    }

    private void setupActions() {
        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        NavHelper.setupBottomNav(this, bottomNav, R.id.nav_home);

        FloatingActionButton fabAdd = findViewById(R.id.fabAddTask);
        MaterialButton btnQuickAdd = findViewById(R.id.btnQuickAdd);
        MaterialButton btnQuickViewAll = findViewById(R.id.btnQuickViewAll);
        TextView btnSeeAll = findViewById(R.id.btnSeeAllTasks);

        View.OnClickListener openAddListener = v -> startActivity(new Intent(this, AddTaskActivity.class));
        fabAdd.setOnClickListener(openAddListener);
        btnQuickAdd.setOnClickListener(openAddListener);

        btnQuickViewAll.setOnClickListener(v -> openTaskListWithFilter(TaskListActivity.FILTER_ALL));
        btnSeeAll.setOnClickListener(v -> openTaskListWithFilter(TaskListActivity.FILTER_ALL));
        findViewById(R.id.statCardTotal).setOnClickListener(v -> openTaskListWithFilter(TaskListActivity.FILTER_ALL));
        findViewById(R.id.statCardPending).setOnClickListener(v -> openTaskListWithFilter(TaskListActivity.FILTER_PENDING));
        findViewById(R.id.statCardCompleted).setOnClickListener(v -> openTaskListWithFilter(TaskListActivity.FILTER_COMPLETED));
        layoutOverdueBanner.setOnClickListener(v -> openTaskListWithFilter(TaskListActivity.FILTER_OVERDUE));

        // Empty state buttons
        TextView tvEmptyTitle = cardHomeEmpty.findViewById(R.id.tvEmptyTitle);
        TextView tvEmptySubtitle = cardHomeEmpty.findViewById(R.id.tvEmptySubtitle);
        MaterialButton btnEmptyPrimary = cardHomeEmpty.findViewById(R.id.btnEmptyPrimary);
        MaterialButton btnEmptySecondary = cardHomeEmpty.findViewById(R.id.btnEmptySecondary);

        tvEmptyTitle.setText(R.string.empty_home_title);
        tvEmptySubtitle.setText(R.string.empty_home_subtitle);
        btnEmptyPrimary.setText(R.string.action_add_first_task);
        btnEmptyPrimary.setOnClickListener(openAddListener);

        btnEmptySecondary.setVisibility(View.VISIBLE);
        btnEmptySecondary.setOnClickListener(v -> {
            int added = storage.loadSampleTasks();
            refreshDashboard();
            Snackbar.make(rootView, getString(R.string.msg_samples_loaded, added), Snackbar.LENGTH_SHORT).show();
        });
    }

    private void openTaskListWithFilter(String filter) {
        Intent intent = new Intent(this, TaskListActivity.class);
        intent.putExtra(TaskListActivity.EXTRA_INITIAL_FILTER, filter);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
        overridePendingTransition(0, 0);
    }

    private void refreshDashboard() {
        tvTodayDate.setText(DateUtils.toHeaderDate());
        tvGreeting.setText(getString(R.string.home_greeting_format,
                DateUtils.getCurrentGreeting(), storage.getStudentName()));

        List<Task> allTasks = storage.getAllTasks();
        int total = allTasks.size();
        int completed = 0;
        int overdue = 0;

        for (Task task : allTasks) {
            if (task.isCompleted()) {
                completed++;
            } else if (DateUtils.isOverdue(task.getDueDate(), false)) {
                overdue++;
            }
        }
        int pending = total - completed;
        int percent = total == 0 ? 0 : Math.round((completed * 100f) / total);

        tvStatTotal.setText(String.valueOf(total));
        tvStatPending.setText(String.valueOf(pending));
        tvStatCompleted.setText(String.valueOf(completed));
        tvProgressPercent.setText(percent + "%");
        progressOverall.setProgressCompat(percent, true);

        if (total == 0) {
            tvProgressSubtitle.setText(R.string.home_progress_empty);
        } else {
            tvProgressSubtitle.setText(getString(R.string.home_progress_subtitle, completed, total));
        }

        if (overdue > 0) {
            layoutOverdueBanner.setVisibility(View.VISIBLE);
            tvOverdueBanner.setText(overdue == 1
                    ? getString(R.string.overdue_banner_singular)
                    : getString(R.string.overdue_banner_plural, overdue));
        } else {
            layoutOverdueBanner.setVisibility(View.GONE);
        }

        // Build preview list
        List<Task> previewCandidates = new ArrayList<>();
        boolean showCompleted = storage.isShowCompletedOnHome();
        for (Task task : allTasks) {
            if (showCompleted || !task.isCompleted()) {
                previewCandidates.add(task);
            }
        }
        TaskStorageManager.sortTasks(previewCandidates, TaskStorageManager.SORT_DUE_DATE);
        if (previewCandidates.size() > MAX_HOME_PREVIEW_TASKS) {
            previewCandidates = new ArrayList<>(previewCandidates.subList(0, MAX_HOME_PREVIEW_TASKS));
        }

        if (previewCandidates.isEmpty()) {
            rvHomeTasks.setVisibility(View.GONE);
            cardHomeEmpty.setVisibility(View.VISIBLE);
        } else {
            rvHomeTasks.setVisibility(View.VISIBLE);
            cardHomeEmpty.setVisibility(View.GONE);
            adapter.submitTasks(previewCandidates);
        }
    }

    @Override
    public void onToggleComplete(Task task) {
        Task updated = storage.toggleTaskCompletion(task.getId());
        if (updated != null) {
            refreshDashboard();
            int msg = updated.isCompleted() ? R.string.msg_task_completed : R.string.msg_task_pending;
            Snackbar.make(rootView, msg, Snackbar.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onEditTask(Task task) {
        Intent intent = new Intent(this, AddTaskActivity.class);
        intent.putExtra(AddTaskActivity.EXTRA_TASK_ID, task.getId());
        startActivity(intent);
    }

    @Override
    public void onDeleteTask(Task task) {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.dialog_delete_title)
                .setMessage(getString(R.string.dialog_delete_message, task.getTitle()))
                .setNegativeButton(R.string.action_cancel, null)
                .setPositiveButton(R.string.action_delete, (dialog, which) -> {
                    Task backup = task.copy();
                    storage.deleteTask(task.getId());
                    refreshDashboard();
                    Snackbar.make(rootView, R.string.msg_task_deleted, Snackbar.LENGTH_LONG)
                            .setAction(R.string.action_undo, v -> {
                                storage.addTask(backup);
                                refreshDashboard();
                                Snackbar.make(rootView, R.string.msg_task_restored, Snackbar.LENGTH_SHORT).show();
                            })
                            .show();
                })
                .show();
    }
}
