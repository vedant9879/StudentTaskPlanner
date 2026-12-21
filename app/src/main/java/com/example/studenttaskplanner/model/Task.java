package com.example.studenttaskplanner.model;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.Objects;
import java.util.UUID;

/**
 * Immutable-friendly data model representing a single student task.
 * Persisted offline as JSON inside SharedPreferences.
 */
public class Task {

    public static final String PRIORITY_HIGH = "HIGH";
    public static final String PRIORITY_MEDIUM = "MEDIUM";
    public static final String PRIORITY_LOW = "LOW";

    public static final String SUBJECT_GENERAL = "General";
    public static final String SUBJECT_MATH = "Math";
    public static final String SUBJECT_SCIENCE = "Science";
    public static final String SUBJECT_CODING = "Coding";
    public static final String SUBJECT_ENGLISH = "English";
    public static final String SUBJECT_EXAM = "Exam";

    private static final String KEY_ID = "id";
    private static final String KEY_TITLE = "title";
    private static final String KEY_DESCRIPTION = "description";
    private static final String KEY_DUE_DATE = "dueDate";
    private static final String KEY_SUBJECT = "subject";
    private static final String KEY_PRIORITY = "priority";
    private static final String KEY_COMPLETED = "completed";
    private static final String KEY_CREATED_AT = "createdAt";
    private static final String KEY_UPDATED_AT = "updatedAt";

    private final String id;
    private String title;
    private String description;
    private String dueDate; // ISO yyyy-MM-dd
    private String subject;
    private String priority;
    private boolean completed;
    private final long createdAt;
    private long updatedAt;

    public Task(String title, String description, String dueDate, String subject, String priority) {
        this(UUID.randomUUID().toString(), title, description, dueDate, subject, priority,
                false, System.currentTimeMillis(), System.currentTimeMillis());
    }

    public Task(String id, String title, String description, String dueDate,
                String subject, String priority, boolean completed,
                long createdAt, long updatedAt) {
        this.id = (id == null || id.trim().isEmpty()) ? UUID.randomUUID().toString() : id;
        this.title = title == null ? "" : title.trim();
        this.description = description == null ? "" : description.trim();
        this.dueDate = dueDate == null ? "" : dueDate.trim();
        this.subject = (subject == null || subject.trim().isEmpty()) ? SUBJECT_GENERAL : subject.trim();
        this.priority = normalizePriority(priority);
        this.completed = completed;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Task copy() {
        return new Task(id, title, description, dueDate, subject, priority, completed, createdAt, updatedAt);
    }

    public static String normalizePriority(String priority) {
        if (PRIORITY_HIGH.equalsIgnoreCase(priority)) {
            return PRIORITY_HIGH;
        }
        if (PRIORITY_LOW.equalsIgnoreCase(priority)) {
            return PRIORITY_LOW;
        }
        return PRIORITY_MEDIUM;
    }

    public int getPriorityRank() {
        if (PRIORITY_HIGH.equals(priority)) {
            return 3;
        }
        if (PRIORITY_MEDIUM.equals(priority)) {
            return 2;
        }
        return 1;
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title == null ? "" : title.trim();
        touch();
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description == null ? "" : description.trim();
        touch();
    }

    public String getDueDate() {
        return dueDate;
    }

    public void setDueDate(String dueDate) {
        this.dueDate = dueDate == null ? "" : dueDate.trim();
        touch();
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = (subject == null || subject.trim().isEmpty()) ? SUBJECT_GENERAL : subject.trim();
        touch();
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = normalizePriority(priority);
        touch();
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
        touch();
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public long getUpdatedAt() {
        return updatedAt;
    }

    private void touch() {
        this.updatedAt = System.currentTimeMillis();
    }

    public JSONObject toJson() throws JSONException {
        JSONObject obj = new JSONObject();
        obj.put(KEY_ID, id);
        obj.put(KEY_TITLE, title);
        obj.put(KEY_DESCRIPTION, description);
        obj.put(KEY_DUE_DATE, dueDate);
        obj.put(KEY_SUBJECT, subject);
        obj.put(KEY_PRIORITY, priority);
        obj.put(KEY_COMPLETED, completed);
        obj.put(KEY_CREATED_AT, createdAt);
        obj.put(KEY_UPDATED_AT, updatedAt);
        return obj;
    }

    public static Task fromJson(JSONObject obj) {
        if (obj == null) {
            return null;
        }
        String title = obj.optString(KEY_TITLE, "").trim();
        if (title.isEmpty()) {
            return null;
        }
        long now = System.currentTimeMillis();
        return new Task(
                obj.optString(KEY_ID, UUID.randomUUID().toString()),
                title,
                obj.optString(KEY_DESCRIPTION, ""),
                obj.optString(KEY_DUE_DATE, ""),
                obj.optString(KEY_SUBJECT, SUBJECT_GENERAL),
                obj.optString(KEY_PRIORITY, PRIORITY_MEDIUM),
                obj.optBoolean(KEY_COMPLETED, false),
                obj.optLong(KEY_CREATED_AT, now),
                obj.optLong(KEY_UPDATED_AT, now)
        );
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Task)) return false;
        Task task = (Task) o;
        return completed == task.completed
                && createdAt == task.createdAt
                && updatedAt == task.updatedAt
                && Objects.equals(id, task.id)
                && Objects.equals(title, task.title)
                && Objects.equals(description, task.description)
                && Objects.equals(dueDate, task.dueDate)
                && Objects.equals(subject, task.subject)
                && Objects.equals(priority, task.priority);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, title, description, dueDate, subject, priority, completed, createdAt, updatedAt);
    }
}
