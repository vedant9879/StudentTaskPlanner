package com.example.studenttaskplanner;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.example.studenttaskplanner.data.TaskStorageManager;
import com.example.studenttaskplanner.model.Task;
import com.example.studenttaskplanner.util.DateUtils;
import com.example.studenttaskplanner.util.TaskValidator;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Local JVM unit tests validating core Student Task Planner logic:
 * Task model behavior, input validation, date utilities, and sorting.
 */
public class TaskUnitTest {

    @Test
    public void testValidator_rejectsEmptyAndWhitespaceTitle() {
        assertEquals(TaskValidator.ErrorCode.TITLE_EMPTY, TaskValidator.validateTitle(""));
        assertEquals(TaskValidator.ErrorCode.TITLE_EMPTY, TaskValidator.validateTitle("   "));
        assertEquals(TaskValidator.ErrorCode.TITLE_EMPTY, TaskValidator.validateTitle(null));
    }

    @Test
    public void testValidator_rejectsShortAndLongTitle() {
        assertEquals(TaskValidator.ErrorCode.TITLE_TOO_SHORT, TaskValidator.validateTitle("A"));
        StringBuilder overLimit = new StringBuilder();
        for (int i = 0; i < 85; i++) overLimit.append('x');
        assertEquals(TaskValidator.ErrorCode.TITLE_TOO_LONG, TaskValidator.validateTitle(overLimit.toString()));
        assertEquals(TaskValidator.ErrorCode.NONE, TaskValidator.validateTitle("Prepare OS Notes"));
    }

    @Test
    public void testValidator_descriptionLengthLimit() {
        StringBuilder ok = new StringBuilder();
        for (int i = 0; i < 300; i++) ok.append('a');
        assertEquals(TaskValidator.ErrorCode.NONE, TaskValidator.validateDescription(ok.toString()));

        ok.append('b');
        assertEquals(TaskValidator.ErrorCode.DESCRIPTION_TOO_LONG, TaskValidator.validateDescription(ok.toString()));
    }

    @Test
    public void testValidator_dueDateValidation() {
        assertEquals(TaskValidator.ErrorCode.DATE_EMPTY, TaskValidator.validateDueDate(""));
        assertEquals(TaskValidator.ErrorCode.DATE_INVALID, TaskValidator.validateDueDate("2026-13-40"));
        assertEquals(TaskValidator.ErrorCode.DATE_INVALID, TaskValidator.validateDueDate("21/12/2026"));
        assertEquals(TaskValidator.ErrorCode.NONE, TaskValidator.validateDueDate("2026-12-21"));
    }

    @Test
    public void testDateUtils_validAndInvalidIsoDates() {
        assertTrue(DateUtils.isValidIsoDate("2026-12-25"));
        assertFalse(DateUtils.isValidIsoDate("2026-02-30"));
        assertFalse(DateUtils.isValidIsoDate("not-a-date"));
        assertNull(DateUtils.parseIso("invalid"));
        assertNotNull(DateUtils.parseIso("2026-12-25"));
    }

    @Test
    public void testDateUtils_daysBetweenAndGreeting() {
        assertEquals(Integer.valueOf(3), DateUtils.daysBetween("2026-12-20", "2026-12-23"));
        assertEquals(Integer.valueOf(-2), DateUtils.daysBetween("2026-12-20", "2026-12-18"));
        assertEquals(Integer.valueOf(0), DateUtils.daysBetween("2026-12-20", "2026-12-20"));

        assertEquals("Good morning", DateUtils.getGreetingForHour(8));
        assertEquals("Good afternoon", DateUtils.getGreetingForHour(14));
        assertEquals("Good evening", DateUtils.getGreetingForHour(19));
        assertEquals("Study smart", DateUtils.getGreetingForHour(23));
    }

    @Test
    public void testTaskModel_copyAndPriorityNormalization() {
        Task task = new Task("Math Homework", "Chapter 5", "2026-12-22", Task.SUBJECT_MATH, "high");
        assertEquals(Task.PRIORITY_HIGH, task.getPriority());
        assertEquals(3, task.getPriorityRank());

        Task copy = task.copy();
        assertEquals(task, copy);
        copy.setCompleted(true);
        assertFalse(task.isCompleted());
        assertTrue(copy.isCompleted());

        task.setPriority("UNKNOWN_VALUE");
        assertEquals(Task.PRIORITY_MEDIUM, task.getPriority());
    }

    @Test
    public void testSorting_dueDatePriorityAndTitle() {
        Task lowLate = new Task("Alpha Low", "", "2026-12-30", Task.SUBJECT_GENERAL, Task.PRIORITY_LOW);
        Task highMid = new Task("Gamma High", "", "2026-12-25", Task.SUBJECT_EXAM, Task.PRIORITY_HIGH);
        Task medEarly = new Task("Beta Med", "", "2026-12-21", Task.SUBJECT_MATH, Task.PRIORITY_MEDIUM);
        Task doneEarliest = new Task("Done Task", "", "2026-12-19", Task.SUBJECT_CODING, Task.PRIORITY_HIGH);
        doneEarliest.setCompleted(true);

        List<Task> tasks = new ArrayList<>(Arrays.asList(lowLate, highMid, doneEarliest, medEarly));

        TaskStorageManager.sortTasks(tasks, TaskStorageManager.SORT_DUE_DATE);
        assertEquals("Beta Med", tasks.get(0).getTitle());
        assertEquals("Gamma High", tasks.get(1).getTitle());
        assertEquals("Alpha Low", tasks.get(2).getTitle());
        assertEquals("Done Task", tasks.get(3).getTitle());

        TaskStorageManager.sortTasks(tasks, TaskStorageManager.SORT_PRIORITY);
        assertEquals("Gamma High", tasks.get(0).getTitle());
        assertEquals("Beta Med", tasks.get(1).getTitle());

        TaskStorageManager.sortTasks(tasks, TaskStorageManager.SORT_TITLE);
        assertEquals("Alpha Low", tasks.get(0).getTitle());
        assertEquals("Beta Med", tasks.get(1).getTitle());
    }
}
