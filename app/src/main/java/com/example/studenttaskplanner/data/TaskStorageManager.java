package com.example.studenttaskplanner.data;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.studenttaskplanner.model.Task;
import com.example.studenttaskplanner.util.DateUtils;
import com.example.studenttaskplanner.util.ThemeHelper;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Offline persistence manager built strictly on Android SharedPreferences.
 * Stores tasks as a JSON array and user settings as primitive preference keys.
 */
public class TaskStorageManager {

    public static final String PREFS_NAME = "student_task_planner_prefs";
    private static final String KEY_TASKS_JSON = "tasks_json";
    private static final String KEY_STUDENT_NAME = "student_name";
    private static final String KEY_THEME_MODE = "theme_mode";
    private static final String KEY_DEFAULT_PRIORITY = "default_priority";
    private static final String KEY_DEFAULT_SORT = "default_sort";
    private static final String KEY_SHOW_COMPLETED_HOME = "show_completed_home";

    public static final String SORT_DUE_DATE = "DUE_DATE";
    public static final String SORT_PRIORITY = "PRIORITY";
    public static final String SORT_TITLE = "TITLE";
    public static final String SORT_RECENT = "RECENT";

    private final SharedPreferences prefs;

    public TaskStorageManager(Context context) {
        this.prefs = context.getApplicationContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    // ------------------------------------------------------------------------
    // CRUD Operations
    // ------------------------------------------------------------------------

    public List<Task> getAllTasks() {
        List<Task> tasks = new ArrayList<>();
        String raw = prefs.getString(KEY_TASKS_JSON, "[]");
        if (raw == null || raw.trim().isEmpty()) {
            return tasks;
        }
        try {
            JSONArray array = new JSONArray(raw);
            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.optJSONObject(i);
                Task task = Task.fromJson(obj);
                if (task != null) {
                    tasks.add(task);
                }
            }
        } catch (JSONException ignored) {
            // Corrupt JSON should never crash the app; return safe empty list
        }
        return tasks;
    }

    public Task getTaskById(String taskId) {
        if (taskId == null || taskId.isEmpty()) {
            return null;
        }
        for (Task task : getAllTasks()) {
            if (taskId.equals(task.getId())) {
                return task.copy();
            }
        }
        return null;
    }

    public void addTask(Task task) {
        if (task == null) {
            return;
        }
        List<Task> tasks = getAllTasks();
        tasks.add(task.copy());
        saveAllTasks(tasks);
    }

    public boolean updateTask(Task updated) {
        if (updated == null) {
            return false;
        }
        List<Task> tasks = getAllTasks();
        for (int i = 0; i < tasks.size(); i++) {
            if (tasks.get(i).getId().equals(updated.getId())) {
                tasks.set(i, updated.copy());
                saveAllTasks(tasks);
                return true;
            }
        }
        return false;
    }

    public boolean deleteTask(String taskId) {
        if (taskId == null) {
            return false;
        }
        List<Task> tasks = getAllTasks();
        boolean removed = false;
        for (int i = tasks.size() - 1; i >= 0; i--) {
            if (taskId.equals(tasks.get(i).getId())) {
                tasks.remove(i);
                removed = true;
            }
        }
        if (removed) {
            saveAllTasks(tasks);
        }
        return removed;
    }

    public Task toggleTaskCompletion(String taskId) {
        if (taskId == null) {
            return null;
        }
        List<Task> tasks = getAllTasks();
        for (int i = 0; i < tasks.size(); i++) {
            Task current = tasks.get(i);
            if (taskId.equals(current.getId())) {
                current.setCompleted(!current.isCompleted());
                saveAllTasks(tasks);
                return current.copy();
            }
        }
        return null;
    }

    public int clearCompletedTasks() {
        List<Task> tasks = getAllTasks();
        int initialSize = tasks.size();
        List<Task> remaining = new ArrayList<>();
        for (Task task : tasks) {
            if (!task.isCompleted()) {
                remaining.add(task);
            }
        }
        int cleared = initialSize - remaining.size();
        if (cleared > 0) {
            saveAllTasks(remaining);
        }
        return cleared;
    }

    public void clearAllTasks() {
        saveAllTasks(new ArrayList<>());
    }

    public int loadSampleTasks() {
        List<Task> samples = new ArrayList<>();
        samples.add(new Task(
                "Submit Data Structures Lab",
                "Complete linked list & binary tree exercises and export PDF report.",
                DateUtils.getOffsetDateIso(0),
                Task.SUBJECT_CODING,
                Task.PRIORITY_HIGH
        ));
        samples.add(new Task(
                "Revise Calculus Chapter 4",
                "Practice integration by parts problems (Exercise 4.2, Q1–Q15).",
                DateUtils.getOffsetDateIso(2),
                Task.SUBJECT_MATH,
                Task.PRIORITY_MEDIUM
        ));
        samples.add(new Task(
                "Physics Practical Record",
                "Draw circuit diagrams and verify ohm's law readings before submission.",
                DateUtils.getOffsetDateIso(-1),
                Task.SUBJECT_SCIENCE,
                Task.PRIORITY_HIGH
        ));
        samples.add(new Task(
                "Draft Technical Seminar Slides",
                "Prepare 10 concise slides covering architecture, UI design, and testing.",
                DateUtils.getOffsetDateIso(5),
                Task.SUBJECT_ENGLISH,
                Task.PRIORITY_LOW
        ));
        Task doneSample = new Task(
                "Review Midterm Exam Syllabus",
                "Check weightage for all modules and mark important theorems.",
                DateUtils.getOffsetDateIso(1),
                Task.SUBJECT_EXAM,
                Task.PRIORITY_MEDIUM
        );
        doneSample.setCompleted(true);
        samples.add(doneSample);

        List<Task> existing = getAllTasks();
        existing.addAll(samples);
        saveAllTasks(existing);
        return samples.size();
    }

    public void saveAllTasks(List<Task> tasks) {
        JSONArray array = new JSONArray();
        if (tasks != null) {
            for (Task task : tasks) {
                if (task == null) {
                    continue;
                }
                try {
                    array.put(task.toJson());
                } catch (JSONException ignored) {
                    // Skip malformed item without dropping remaining tasks
                }
            }
        }
        prefs.edit().putString(KEY_TASKS_JSON, array.toString()).commit();
    }

    public static void sortTasks(List<Task> tasks, String sortMode) {
        if (tasks == null || tasks.size() <= 1) {
            return;
        }
        Comparator<Task> comparator;
        if (SORT_PRIORITY.equals(sortMode)) {
            comparator = (a, b) -> {
                if (a.isCompleted() != b.isCompleted()) {
                    return a.isCompleted() ? 1 : -1;
                }
                int pr = Integer.compare(b.getPriorityRank(), a.getPriorityRank());
                if (pr != 0) return pr;
                return safeCompareDates(a.getDueDate(), b.getDueDate());
            };
        } else if (SORT_TITLE.equals(sortMode)) {
            comparator = (a, b) -> {
                if (a.isCompleted() != b.isCompleted()) {
                    return a.isCompleted() ? 1 : -1;
                }
                return a.getTitle().compareToIgnoreCase(b.getTitle());
            };
        } else if (SORT_RECENT.equals(sortMode)) {
            comparator = (a, b) -> Long.compare(b.getCreatedAt(), a.getCreatedAt());
        } else {
            // Default: DUE_DATE (pending first, soonest due date first, then priority)
            comparator = (a, b) -> {
                if (a.isCompleted() != b.isCompleted()) {
                    return a.isCompleted() ? 1 : -1;
                }
                int dateCmp = safeCompareDates(a.getDueDate(), b.getDueDate());
                if (dateCmp != 0) return dateCmp;
                return Integer.compare(b.getPriorityRank(), a.getPriorityRank());
            };
        }
        Collections.sort(tasks, comparator);
    }

    private static int safeCompareDates(String dateA, String dateB) {
        boolean validA = DateUtils.isValidIsoDate(dateA);
        boolean validB = DateUtils.isValidIsoDate(dateB);
        if (validA && validB) {
            return dateA.compareTo(dateB);
        }
        if (validA) return -1;
        if (validB) return 1;
        return 0;
    }

    // ------------------------------------------------------------------------
    // Storage Metrics
    // ------------------------------------------------------------------------

    public String getStorageSummary() {
        List<Task> tasks = getAllTasks();
        String raw = prefs.getString(KEY_TASKS_JSON, "[]");
        int bytes = raw == null ? 0 : raw.getBytes(StandardCharsets.UTF_8).length;
        String sizeLabel = bytes >= 1024
                ? String.format(java.util.Locale.US, "%.1f KB", bytes / 1024.0)
                : bytes + " bytes";
        String countLabel = tasks.size() == 1 ? "1 task" : tasks.size() + " tasks";
        return countLabel + " saved • " + sizeLabel + " offline";
    }

    // ------------------------------------------------------------------------
    // Preferences
    // ------------------------------------------------------------------------

    public String getStudentName() {
        String name = prefs.getString(KEY_STUDENT_NAME, "Student");
        return (name == null || name.trim().isEmpty()) ? "Student" : name.trim();
    }

    public void setStudentName(String name) {
        String clean = (name == null || name.trim().isEmpty()) ? "Student" : name.trim();
        prefs.edit().putString(KEY_STUDENT_NAME, clean).commit();
    }

    public String getThemeMode() {
        return prefs.getString(KEY_THEME_MODE, ThemeHelper.THEME_SYSTEM);
    }

    public void setThemeMode(String mode) {
        prefs.edit().putString(KEY_THEME_MODE, mode).commit();
    }

    public String getDefaultPriority() {
        return Task.normalizePriority(prefs.getString(KEY_DEFAULT_PRIORITY, Task.PRIORITY_MEDIUM));
    }

    public void setDefaultPriority(String priority) {
        prefs.edit().putString(KEY_DEFAULT_PRIORITY, Task.normalizePriority(priority)).commit();
    }

    public String getDefaultSort() {
        return prefs.getString(KEY_DEFAULT_SORT, SORT_DUE_DATE);
    }

    public void setDefaultSort(String sortMode) {
        prefs.edit().putString(KEY_DEFAULT_SORT, sortMode).commit();
    }

    public boolean isShowCompletedOnHome() {
        return prefs.getBoolean(KEY_SHOW_COMPLETED_HOME, true);
    }

    public void setShowCompletedOnHome(boolean show) {
        prefs.edit().putBoolean(KEY_SHOW_COMPLETED_HOME, show).commit();
    }
}
