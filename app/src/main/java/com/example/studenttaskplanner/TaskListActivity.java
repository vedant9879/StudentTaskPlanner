package com.example.studenttaskplanner;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studenttaskplanner.adapter.TaskAdapter;
import com.example.studenttaskplanner.data.TaskStorageManager;
import com.example.studenttaskplanner.model.Task;
import com.example.studenttaskplanner.util.DateUtils;
import com.example.studenttaskplanner.util.NavHelper;
import com.example.studenttaskplanner.util.ThemeHelper;
import com.example.studenttaskplanner.util.UiUtils;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Screen 3: Full Task List Screen with real-time search, status/priority filter chips,
 * sorting options, edit/complete/delete with Undo Snackbar, and empty states.
 */
public class TaskListActivity extends AppCompatActivity implements TaskAdapter.OnTaskInteractionListener {

    public static final String EXTRA_INITIAL_FILTER = "extra_initial_filter";
    public static final String FILTER_ALL = "ALL";
    public static final String FILTER_PENDING = "PENDING";
    public static final String FILTER_COMPLETED = "COMPLETED";
    public static final String FILTER_OVERDUE = "OVERDUE";
    public static final String FILTER_HIGH = "HIGH";

    private static final String STATE_FILTER = "state_filter";
    private static final String STATE_SORT = "state_sort";
    private static final String STATE_QUERY = "state_query";

    private TaskStorageManager storage;
    private TaskAdapter adapter;

    private View rootView;
    private MaterialToolbar toolbar;
    private EditText etSearch;
    private ImageButton btnClearSearch;
    private ChipGroup chipGroupFilters;
    private Chip chipFilterAll, chipFilterPending, chipFilterCompleted, chipFilterOverdue, chipFilterHigh;
    private TextView tvListSummary;
    private RecyclerView rvTasks;
    private ScrollView scrollEmptyState;
    private TextView tvEmptyTitle;
    private TextView tvEmptySubtitle;
    private MaterialButton btnEmptyPrimary;
    private MaterialButton btnEmptySecondary;

    private String currentFilter = FILTER_ALL;
    private String currentSort;
    private String searchQuery = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        storage = new TaskStorageManager(this);
        ThemeHelper.applySavedTheme(storage);
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_task_list);

        rootView = findViewById(R.id.rootTaskList);
        UiUtils.applySystemBarInsets(rootView);

        currentSort = storage.getDefaultSort();
        if (savedInstanceState != null) {
            currentFilter = savedInstanceState.getString(STATE_FILTER, FILTER_ALL);
            currentSort = savedInstanceState.getString(STATE_SORT, currentSort);
            searchQuery = savedInstanceState.getString(STATE_QUERY, "");
        } else {
            String initialFilter = getIntent().getStringExtra(EXTRA_INITIAL_FILTER);
            if (initialFilter != null) {
                currentFilter = initialFilter;
            }
        }

        bindViews();
        setupToolbar();
        setupRecyclerView();
        setupSearchAndFilters();
        setupNavigationAndActions();
        applyFilterChipSelection(currentFilter);
        etSearch.setText(searchQuery);
        refreshList();
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        String filter = intent.getStringExtra(EXTRA_INITIAL_FILTER);
        if (filter != null) {
            currentFilter = filter;
            applyFilterChipSelection(currentFilter);
            refreshList();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        bottomNav.setSelectedItemId(R.id.nav_tasks);
        refreshList();
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(STATE_FILTER, currentFilter);
        outState.putString(STATE_SORT, currentSort);
        outState.putString(STATE_QUERY, searchQuery);
    }

    private void bindViews() {
        toolbar = findViewById(R.id.toolbar);
        etSearch = findViewById(R.id.etSearch);
        btnClearSearch = findViewById(R.id.btnClearSearch);
        chipGroupFilters = findViewById(R.id.chipGroupFilters);
        chipFilterAll = findViewById(R.id.chipFilterAll);
        chipFilterPending = findViewById(R.id.chipFilterPending);
        chipFilterCompleted = findViewById(R.id.chipFilterCompleted);
        chipFilterOverdue = findViewById(R.id.chipFilterOverdue);
        chipFilterHigh = findViewById(R.id.chipFilterHigh);
        tvListSummary = findViewById(R.id.tvListSummary);
        rvTasks = findViewById(R.id.rvTasks);
        scrollEmptyState = findViewById(R.id.scrollEmptyState);
        tvEmptyTitle = scrollEmptyState.findViewById(R.id.tvEmptyTitle);
        tvEmptySubtitle = scrollEmptyState.findViewById(R.id.tvEmptySubtitle);
        btnEmptyPrimary = scrollEmptyState.findViewById(R.id.btnEmptyPrimary);
        btnEmptySecondary = scrollEmptyState.findViewById(R.id.btnEmptySecondary);
    }

    private void setupToolbar() {
        UiUtils.setupToolbarBack(this, toolbar);
        toolbar.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.action_sort) {
                showSortDialog();
                return true;
            }
            return false;
        });
    }

    private void setupRecyclerView() {
        adapter = new TaskAdapter(this);
        rvTasks.setLayoutManager(new LinearLayoutManager(this));
        rvTasks.setAdapter(adapter);
    }

    private void setupSearchAndFilters() {
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchQuery = s == null ? "" : s.toString().trim();
                btnClearSearch.setVisibility(searchQuery.isEmpty() ? View.GONE : View.VISIBLE);
                refreshList();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        btnClearSearch.setOnClickListener(v -> etSearch.setText(""));

        chipGroupFilters.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) {
                return;
            }
            int id = checkedIds.get(0);
            if (id == R.id.chipFilterPending) {
                currentFilter = FILTER_PENDING;
            } else if (id == R.id.chipFilterCompleted) {
                currentFilter = FILTER_COMPLETED;
            } else if (id == R.id.chipFilterOverdue) {
                currentFilter = FILTER_OVERDUE;
            } else if (id == R.id.chipFilterHigh) {
                currentFilter = FILTER_HIGH;
            } else {
                currentFilter = FILTER_ALL;
            }
            refreshList();
        });
    }

    private void setupNavigationAndActions() {
        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        NavHelper.setupBottomNav(this, bottomNav, R.id.nav_tasks);

        FloatingActionButton fab = findViewById(R.id.fabAddTask);
        View.OnClickListener openAdd = v -> startActivity(new Intent(this, AddTaskActivity.class));
        fab.setOnClickListener(openAdd);
        btnEmptyPrimary.setOnClickListener(openAdd);
        btnEmptySecondary.setOnClickListener(v -> {
            int added = storage.loadSampleTasks();
            refreshList();
            Snackbar.make(rootView, getString(R.string.msg_samples_loaded, added), Snackbar.LENGTH_SHORT).show();
        });
    }

    private void applyFilterChipSelection(String filter) {
        if (FILTER_PENDING.equals(filter)) {
            chipGroupFilters.check(R.id.chipFilterPending);
        } else if (FILTER_COMPLETED.equals(filter)) {
            chipGroupFilters.check(R.id.chipFilterCompleted);
        } else if (FILTER_OVERDUE.equals(filter)) {
            chipGroupFilters.check(R.id.chipFilterOverdue);
        } else if (FILTER_HIGH.equals(filter)) {
            chipGroupFilters.check(R.id.chipFilterHigh);
        } else {
            chipGroupFilters.check(R.id.chipFilterAll);
        }
    }

    private void showSortDialog() {
        String[] labels = new String[]{
                getString(R.string.sort_due_date),
                getString(R.string.sort_priority),
                getString(R.string.sort_name),
                getString(R.string.sort_recent)
        };
        String[] modes = new String[]{
                TaskStorageManager.SORT_DUE_DATE,
                TaskStorageManager.SORT_PRIORITY,
                TaskStorageManager.SORT_TITLE,
                TaskStorageManager.SORT_RECENT
        };
        int checkedIndex = 0;
        for (int i = 0; i < modes.length; i++) {
            if (modes[i].equals(currentSort)) {
                checkedIndex = i;
                break;
            }
        }
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.sort_title)
                .setSingleChoiceItems(labels, checkedIndex, (dialog, which) -> {
                    currentSort = modes[which];
                    refreshList();
                    dialog.dismiss();
                })
                .setNegativeButton(R.string.action_cancel, null)
                .show();
    }

    private void refreshList() {
        List<Task> allTasks = storage.getAllTasks();

        int countAll = allTasks.size();
        int countPending = 0;
        int countCompleted = 0;
        int countOverdue = 0;
        int countHigh = 0;

        for (Task task : allTasks) {
            if (task.isCompleted()) {
                countCompleted++;
            } else {
                countPending++;
                if (DateUtils.isOverdue(task.getDueDate(), false)) {
                    countOverdue++;
                }
            }
            if (Task.PRIORITY_HIGH.equals(task.getPriority())) {
                countHigh++;
            }
        }

        chipFilterAll.setText(getString(R.string.filter_all) + " (" + countAll + ")");
        chipFilterPending.setText(getString(R.string.filter_pending) + " (" + countPending + ")");
        chipFilterCompleted.setText(getString(R.string.filter_completed) + " (" + countCompleted + ")");
        chipFilterOverdue.setText(getString(R.string.filter_overdue) + " (" + countOverdue + ")");
        chipFilterHigh.setText(getString(R.string.filter_high) + " (" + countHigh + ")");

        String queryLower = searchQuery.toLowerCase(Locale.getDefault());
        List<Task> filtered = new ArrayList<>();
        for (Task task : allTasks) {
            if (!matchesFilter(task, currentFilter)) {
                continue;
            }
            if (!queryLower.isEmpty()) {
                boolean matchesTitle = task.getTitle().toLowerCase(Locale.getDefault()).contains(queryLower);
                boolean matchesDesc = task.getDescription().toLowerCase(Locale.getDefault()).contains(queryLower);
                boolean matchesSubject = task.getSubject().toLowerCase(Locale.getDefault()).contains(queryLower);
                if (!matchesTitle && !matchesDesc && !matchesSubject) {
                    continue;
                }
            }
            filtered.add(task);
        }

        TaskStorageManager.sortTasks(filtered, currentSort);

        String sortName = getSortLabel(currentSort);
        String noun = filtered.size() == 1 ? "task" : "tasks";
        tvListSummary.setText("Showing " + filtered.size() + " " + noun + " • Sorted by " + sortName);

        if (filtered.isEmpty()) {
            rvTasks.setVisibility(View.GONE);
            scrollEmptyState.setVisibility(View.VISIBLE);
            if (allTasks.isEmpty()) {
                tvEmptyTitle.setText(R.string.empty_list_title);
                tvEmptySubtitle.setText(R.string.empty_list_subtitle);
                btnEmptyPrimary.setText(R.string.action_add_first_task);
                btnEmptySecondary.setVisibility(View.VISIBLE);
            } else {
                tvEmptyTitle.setText(R.string.empty_filter_title);
                tvEmptySubtitle.setText(R.string.empty_filter_subtitle);
                btnEmptyPrimary.setText(R.string.quick_add_task);
                btnEmptySecondary.setVisibility(View.GONE);
            }
        } else {
            rvTasks.setVisibility(View.VISIBLE);
            scrollEmptyState.setVisibility(View.GONE);
            adapter.submitTasks(filtered);
        }
    }

    private boolean matchesFilter(Task task, String filter) {
        if (FILTER_PENDING.equals(filter)) {
            return !task.isCompleted();
        }
        if (FILTER_COMPLETED.equals(filter)) {
            return task.isCompleted();
        }
        if (FILTER_OVERDUE.equals(filter)) {
            return DateUtils.isOverdue(task.getDueDate(), task.isCompleted());
        }
        if (FILTER_HIGH.equals(filter)) {
            return Task.PRIORITY_HIGH.equals(task.getPriority());
        }
        return true;
    }

    private String getSortLabel(String mode) {
        if (TaskStorageManager.SORT_PRIORITY.equals(mode)) {
            return "priority";
        }
        if (TaskStorageManager.SORT_TITLE.equals(mode)) {
            return "title";
        }
        if (TaskStorageManager.SORT_RECENT.equals(mode)) {
            return "recently created";
        }
        return "due date";
    }

    @Override
    public void onToggleComplete(Task task) {
        Task updated = storage.toggleTaskCompletion(task.getId());
        if (updated != null) {
            refreshList();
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
                    refreshList();
                    Snackbar.make(rootView, R.string.msg_task_deleted, Snackbar.LENGTH_LONG)
                            .setAction(R.string.action_undo, v -> {
                                storage.addTask(backup);
                                refreshList();
                                Snackbar.make(rootView, R.string.msg_task_restored, Snackbar.LENGTH_SHORT).show();
                            })
                            .show();
                })
                .show();
    }
}
