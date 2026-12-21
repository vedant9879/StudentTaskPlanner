package com.example.studenttaskplanner;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.example.studenttaskplanner.data.TaskStorageManager;
import com.example.studenttaskplanner.model.Task;
import com.example.studenttaskplanner.util.DateUtils;
import com.example.studenttaskplanner.util.ThemeHelper;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.List;

/**
 * Instrumented Android tests verifying real SharedPreferences CRUD,
 * persistence across storage manager instances, preferences, and corruption recovery.
 */
@RunWith(AndroidJUnit4.class)
public class StudentTaskPlannerInstrumentedTest {

    private Context context;
    private TaskStorageManager storage;

    @Before
    public void setUp() {
        context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        SharedPreferences prefs = context.getSharedPreferences(TaskStorageManager.PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().clear().commit();
        storage = new TaskStorageManager(context);
    }

    @After
    public void tearDown() {
        SharedPreferences prefs = context.getSharedPreferences(TaskStorageManager.PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().clear().commit();
    }

    @Test
    public void testCrudAndPersistenceAcrossFreshInstance() {
        assertTrue(storage.getAllTasks().isEmpty());

        Task task = new Task("Submit Chemistry Lab", "Include titration table",
                DateUtils.getOffsetDateIso(2), Task.SUBJECT_SCIENCE, Task.PRIORITY_HIGH);
        storage.addTask(task);

        // Simulate reopening the app with a fresh TaskStorageManager instance
        TaskStorageManager reopened = new TaskStorageManager(context);
        List<Task> loaded = reopened.getAllTasks();
        assertEquals(1, loaded.size());
        assertEquals("Submit Chemistry Lab", loaded.get(0).getTitle());
        assertEquals(Task.PRIORITY_HIGH, loaded.get(0).getPriority());

        // Edit
        Task toEdit = loaded.get(0);
        toEdit.setTitle("Submit Chemistry Lab v2");
        toEdit.setDescription("Updated readings");
        assertTrue(reopened.updateTask(toEdit));

        Task afterEdit = new TaskStorageManager(context).getTaskById(task.getId());
        assertNotNull(afterEdit);
        assertEquals("Submit Chemistry Lab v2", afterEdit.getTitle());
        assertEquals("Updated readings", afterEdit.getDescription());

        // Toggle complete
        Task toggled = reopened.toggleTaskCompletion(task.getId());
        assertNotNull(toggled);
        assertTrue(toggled.isCompleted());
        assertTrue(new TaskStorageManager(context).getTaskById(task.getId()).isCompleted());

        // Delete
        assertTrue(reopened.deleteTask(task.getId()));
        assertNull(new TaskStorageManager(context).getTaskById(task.getId()));
        assertTrue(new TaskStorageManager(context).getAllTasks().isEmpty());
    }

    @Test
    public void testCorruptJsonRecoveryDoesNotCrash() {
        SharedPreferences prefs = context.getSharedPreferences(TaskStorageManager.PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().putString("tasks_json", "{not valid json[").commit();

        TaskStorageManager fresh = new TaskStorageManager(context);
        List<Task> tasks = fresh.getAllTasks();
        assertNotNull(tasks);
        assertTrue(tasks.isEmpty());
    }

    @Test
    public void testSampleTasksAndClearCompleted() {
        int added = storage.loadSampleTasks();
        assertEquals(5, added);
        assertEquals(5, storage.getAllTasks().size());

        int cleared = storage.clearCompletedTasks();
        assertEquals(1, cleared);
        assertEquals(4, storage.getAllTasks().size());

        storage.clearAllTasks();
        assertTrue(storage.getAllTasks().isEmpty());
    }

    @Test
    public void testSettingsPreferencesPersistence() {
        storage.setStudentName("Aarav");
        storage.setThemeMode(ThemeHelper.THEME_DARK);
        storage.setDefaultPriority(Task.PRIORITY_HIGH);
        storage.setDefaultSort(TaskStorageManager.SORT_PRIORITY);
        storage.setShowCompletedOnHome(false);

        TaskStorageManager fresh = new TaskStorageManager(context);
        assertEquals("Aarav", fresh.getStudentName());
        assertEquals(ThemeHelper.THEME_DARK, fresh.getThemeMode());
        assertEquals(Task.PRIORITY_HIGH, fresh.getDefaultPriority());
        assertEquals(TaskStorageManager.SORT_PRIORITY, fresh.getDefaultSort());
        assertFalse(fresh.isShowCompletedOnHome());
    }
}
