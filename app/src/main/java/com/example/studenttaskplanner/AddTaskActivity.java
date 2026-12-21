package com.example.studenttaskplanner;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.MenuItem;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.studenttaskplanner.data.TaskStorageManager;
import com.example.studenttaskplanner.model.Task;
import com.example.studenttaskplanner.util.DateUtils;
import com.example.studenttaskplanner.util.TaskValidator;
import com.example.studenttaskplanner.util.ThemeHelper;
import com.example.studenttaskplanner.util.UiUtils;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.Calendar;
import java.util.Date;

/**
 * Screen 2: Add / Edit Task Screen.
 * Supports creating new tasks and editing/deleting existing ones,
 * with inline input validation, quick date chips, past-date warning,
 * unsaved-changes confirmation, and rotation state preservation.
 */
public class AddTaskActivity extends AppCompatActivity {

    public static final String EXTRA_TASK_ID = "extra_task_id";

    private static final String STATE_DUE_DATE_ISO = "state_due_date_iso";
    private static final String STATE_SELECTED_SUBJECT = "state_selected_subject";
    private static final String STATE_SELECTED_PRIORITY = "state_selected_priority";
    private static final String STATE_COMPLETED = "state_completed";

    private TaskStorageManager storage;
    private Task editingTask;
    private boolean isEditMode = false;

    private MaterialToolbar toolbar;
    private TextInputLayout tilTitle;
    private TextInputEditText etTitle;
    private TextInputLayout tilDescription;
    private TextInputEditText etDescription;
    private TextInputLayout tilDueDate;
    private TextInputEditText etDueDate;
    private TextView tvPastDateWarning;
    private ChipGroup chipGroupQuickDate;
    private ChipGroup chipGroupSubject;
    private ChipGroup chipGroupPriority;
    private LinearLayout layoutCompletedToggle;
    private MaterialSwitch switchCompleted;
    private MaterialButton btnSave;
    private MaterialButton btnCancel;
    private MaterialButton btnDelete;

    private String selectedDueDateIso = "";
    private String initialTitle = "";
    private String initialDesc = "";
    private String initialDate = "";
    private String initialSubject = Task.SUBJECT_GENERAL;
    private String initialPriority = Task.PRIORITY_MEDIUM;
    private boolean initialCompleted = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        storage = new TaskStorageManager(this);
        ThemeHelper.applySavedTheme(storage);
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_add_task);

        UiUtils.applySystemBarInsets(findViewById(R.id.rootAddTask));

        bindViews();
        loadTaskOrDefaults();
        if (savedInstanceState != null) {
            restoreInstanceState(savedInstanceState);
        }
        setupToolbar();
        setupListeners();
        setupBackNavigation();
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(STATE_DUE_DATE_ISO, selectedDueDateIso);
        outState.putString(STATE_SELECTED_SUBJECT, getSelectedSubject());
        outState.putString(STATE_SELECTED_PRIORITY, getSelectedPriority());
        outState.putBoolean(STATE_COMPLETED, switchCompleted.isChecked());
    }

    private void bindViews() {
        toolbar = findViewById(R.id.toolbar);
        tilTitle = findViewById(R.id.tilTitle);
        etTitle = findViewById(R.id.etTitle);
        tilDescription = findViewById(R.id.tilDescription);
        etDescription = findViewById(R.id.etDescription);
        tilDueDate = findViewById(R.id.tilDueDate);
        etDueDate = findViewById(R.id.etDueDate);
        tvPastDateWarning = findViewById(R.id.tvPastDateWarning);
        chipGroupQuickDate = findViewById(R.id.chipGroupQuickDate);
        chipGroupSubject = findViewById(R.id.chipGroupSubject);
        chipGroupPriority = findViewById(R.id.chipGroupPriority);
        layoutCompletedToggle = findViewById(R.id.layoutCompletedToggle);
        switchCompleted = findViewById(R.id.switchCompleted);
        btnSave = findViewById(R.id.btnSaveTask);
        btnCancel = findViewById(R.id.btnCancelTask);
        btnDelete = findViewById(R.id.btnDeleteTask);
    }

    private void loadTaskOrDefaults() {
        String taskId = getIntent().getStringExtra(EXTRA_TASK_ID);
        if (taskId != null && !taskId.isEmpty()) {
            editingTask = storage.getTaskById(taskId);
            if (editingTask == null) {
                Toast.makeText(this, R.string.msg_task_not_found, Toast.LENGTH_SHORT).show();
                finish();
                return;
            }
            isEditMode = true;
            toolbar.setTitle(R.string.title_edit_task);
            btnSave.setText(R.string.action_update_task);
            layoutCompletedToggle.setVisibility(View.VISIBLE);
            btnDelete.setVisibility(View.VISIBLE);

            initialTitle = editingTask.getTitle();
            initialDesc = editingTask.getDescription();
            initialDate = editingTask.getDueDate();
            initialSubject = editingTask.getSubject();
            initialPriority = editingTask.getPriority();
            initialCompleted = editingTask.isCompleted();

            etTitle.setText(initialTitle);
            etDescription.setText(initialDesc);
            applyDueDate(initialDate);
            selectSubjectChip(initialSubject);
            selectPriorityChip(initialPriority);
            switchCompleted.setChecked(initialCompleted);
        } else {
            isEditMode = false;
            toolbar.setTitle(R.string.title_add_task);
            btnSave.setText(R.string.action_save_task);
            layoutCompletedToggle.setVisibility(View.GONE);
            btnDelete.setVisibility(View.GONE);

            initialPriority = storage.getDefaultPriority();
            selectPriorityChip(initialPriority);
            selectSubjectChip(Task.SUBJECT_GENERAL);
            initialDate = DateUtils.getTodayIso();
            applyDueDate(initialDate);
            chipGroupQuickDate.check(R.id.chipDateToday);
        }
    }

    private void restoreInstanceState(Bundle state) {
        String savedDate = state.getString(STATE_DUE_DATE_ISO, "");
        if (!savedDate.isEmpty()) {
            applyDueDate(savedDate);
        }
        String savedSubject = state.getString(STATE_SELECTED_SUBJECT, Task.SUBJECT_GENERAL);
        selectSubjectChip(savedSubject);
        String savedPriority = state.getString(STATE_SELECTED_PRIORITY, Task.PRIORITY_MEDIUM);
        selectPriorityChip(savedPriority);
        switchCompleted.setChecked(state.getBoolean(STATE_COMPLETED, false));
    }

    private void setupToolbar() {
        UiUtils.setupToolbarBack(this, toolbar);
        MenuItem deleteMenu = toolbar.getMenu().findItem(R.id.action_delete_task);
        if (deleteMenu != null) {
            deleteMenu.setVisible(isEditMode);
        }
        toolbar.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.action_delete_task) {
                confirmDeleteTask();
                return true;
            }
            return false;
        });
    }

    private void setupListeners() {
        // Clear inline errors as user types
        etTitle.addTextChangedListener(new SimpleErrorCleaner(tilTitle));
        etDescription.addTextChangedListener(new SimpleErrorCleaner(tilDescription));

        // Date picker trigger
        View.OnClickListener openDatePicker = v -> showDatePicker();
        etDueDate.setOnClickListener(openDatePicker);
        tilDueDate.setStartIconOnClickListener(openDatePicker);

        // Quick date chips
        findViewById(R.id.chipDateToday).setOnClickListener(v -> applyDueDate(DateUtils.getTodayIso()));
        findViewById(R.id.chipDateTomorrow).setOnClickListener(v -> applyDueDate(DateUtils.getOffsetDateIso(1)));
        findViewById(R.id.chipDateNextWeek).setOnClickListener(v -> applyDueDate(DateUtils.getOffsetDateIso(7)));

        btnSave.setOnClickListener(v -> attemptSave());
        btnCancel.setOnClickListener(v -> getOnBackPressedDispatcher().onBackPressed());
        btnDelete.setOnClickListener(v -> confirmDeleteTask());
    }

    private void setupBackNavigation() {
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (hasUnsavedChanges()) {
                    new MaterialAlertDialogBuilder(AddTaskActivity.this)
                            .setTitle(R.string.dialog_discard_title)
                            .setMessage(R.string.dialog_discard_message)
                            .setNegativeButton(R.string.action_keep_editing, null)
                            .setPositiveButton(R.string.action_discard, (dialog, which) -> finish())
                            .show();
                } else {
                    finish();
                }
            }
        });
    }

    private boolean hasUnsavedChanges() {
        String currentTitle = getText(etTitle);
        String currentDesc = getText(etDescription);
        return !currentTitle.equals(initialTitle)
                || !currentDesc.equals(initialDesc)
                || !selectedDueDateIso.equals(initialDate)
                || !getSelectedSubject().equals(initialSubject)
                || !getSelectedPriority().equals(initialPriority)
                || (isEditMode && switchCompleted.isChecked() != initialCompleted);
    }

    private void showDatePicker() {
        Calendar cal = Calendar.getInstance();
        Date existing = DateUtils.parseIso(selectedDueDateIso);
        if (existing != null) {
            cal.setTime(existing);
        }
        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    String iso = DateUtils.formatIso(year, month, dayOfMonth);
                    applyDueDate(iso);
                    syncQuickDateChip(iso);
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)
        );
        dialog.show();
    }

    private void applyDueDate(String isoDate) {
        selectedDueDateIso = isoDate == null ? "" : isoDate.trim();
        if (DateUtils.isValidIsoDate(selectedDueDateIso)) {
            etDueDate.setText(DateUtils.toDisplayDate(selectedDueDateIso));
            tilDueDate.setError(null);
            boolean past = DateUtils.isPastDate(selectedDueDateIso);
            tvPastDateWarning.setVisibility(past ? View.VISIBLE : View.GONE);
        } else {
            etDueDate.setText("");
            tvPastDateWarning.setVisibility(View.GONE);
        }
    }

    private void syncQuickDateChip(String isoDate) {
        if (DateUtils.getTodayIso().equals(isoDate)) {
            chipGroupQuickDate.check(R.id.chipDateToday);
        } else if (DateUtils.getOffsetDateIso(1).equals(isoDate)) {
            chipGroupQuickDate.check(R.id.chipDateTomorrow);
        } else if (DateUtils.getOffsetDateIso(7).equals(isoDate)) {
            chipGroupQuickDate.check(R.id.chipDateNextWeek);
        } else {
            chipGroupQuickDate.clearCheck();
        }
    }

    private void attemptSave() {
        String title = getText(etTitle);
        String desc = getText(etDescription);

        TaskValidator.ErrorCode titleError = TaskValidator.validateTitle(title);
        TaskValidator.ErrorCode descError = TaskValidator.validateDescription(desc);
        TaskValidator.ErrorCode dateError = TaskValidator.validateDueDate(selectedDueDateIso);

        boolean valid = true;
        if (titleError != TaskValidator.ErrorCode.NONE) {
            valid = false;
            if (titleError == TaskValidator.ErrorCode.TITLE_EMPTY) {
                tilTitle.setError(getString(R.string.error_title_empty));
            } else if (titleError == TaskValidator.ErrorCode.TITLE_TOO_SHORT) {
                tilTitle.setError(getString(R.string.error_title_short));
            } else {
                tilTitle.setError(getString(R.string.error_title_long));
            }
            etTitle.requestFocus();
        } else {
            tilTitle.setError(null);
        }

        if (descError != TaskValidator.ErrorCode.NONE) {
            valid = false;
            tilDescription.setError(getString(R.string.error_desc_long));
            if (titleError == TaskValidator.ErrorCode.NONE) {
                etDescription.requestFocus();
            }
        } else {
            tilDescription.setError(null);
        }

        if (dateError != TaskValidator.ErrorCode.NONE) {
            valid = false;
            tilDueDate.setError(dateError == TaskValidator.ErrorCode.DATE_EMPTY
                    ? getString(R.string.error_date_empty)
                    : getString(R.string.error_date_invalid));
        } else {
            tilDueDate.setError(null);
        }

        if (!valid) {
            return;
        }

        String subject = getSelectedSubject();
        String priority = getSelectedPriority();

        if (isEditMode && editingTask != null) {
            editingTask.setTitle(title);
            editingTask.setDescription(desc);
            editingTask.setDueDate(selectedDueDateIso);
            editingTask.setSubject(subject);
            editingTask.setPriority(priority);
            editingTask.setCompleted(switchCompleted.isChecked());
            storage.updateTask(editingTask);
            Toast.makeText(this, R.string.msg_task_updated, Toast.LENGTH_SHORT).show();
        } else {
            Task newTask = new Task(title, desc, selectedDueDateIso, subject, priority);
            storage.addTask(newTask);
            Toast.makeText(this, R.string.msg_task_added, Toast.LENGTH_SHORT).show();
        }
        finish();
    }

    private void confirmDeleteTask() {
        if (!isEditMode || editingTask == null) {
            return;
        }
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.dialog_delete_title)
                .setMessage(getString(R.string.dialog_delete_message, editingTask.getTitle()))
                .setNegativeButton(R.string.action_cancel, null)
                .setPositiveButton(R.string.action_delete, (dialog, which) -> {
                    storage.deleteTask(editingTask.getId());
                    Toast.makeText(this, R.string.msg_task_deleted, Toast.LENGTH_SHORT).show();
                    finish();
                })
                .show();
    }

    private String getSelectedSubject() {
        int checkedId = chipGroupSubject.getCheckedChipId();
        if (checkedId == R.id.chipSubMath) return Task.SUBJECT_MATH;
        if (checkedId == R.id.chipSubScience) return Task.SUBJECT_SCIENCE;
        if (checkedId == R.id.chipSubCoding) return Task.SUBJECT_CODING;
        if (checkedId == R.id.chipSubEnglish) return Task.SUBJECT_ENGLISH;
        if (checkedId == R.id.chipSubExam) return Task.SUBJECT_EXAM;
        return Task.SUBJECT_GENERAL;
    }

    private void selectSubjectChip(String subject) {
        if (Task.SUBJECT_MATH.equalsIgnoreCase(subject)) {
            chipGroupSubject.check(R.id.chipSubMath);
        } else if (Task.SUBJECT_SCIENCE.equalsIgnoreCase(subject)) {
            chipGroupSubject.check(R.id.chipSubScience);
        } else if (Task.SUBJECT_CODING.equalsIgnoreCase(subject)) {
            chipGroupSubject.check(R.id.chipSubCoding);
        } else if (Task.SUBJECT_ENGLISH.equalsIgnoreCase(subject)) {
            chipGroupSubject.check(R.id.chipSubEnglish);
        } else if (Task.SUBJECT_EXAM.equalsIgnoreCase(subject)) {
            chipGroupSubject.check(R.id.chipSubExam);
        } else {
            chipGroupSubject.check(R.id.chipSubGeneral);
        }
    }

    private String getSelectedPriority() {
        int checkedId = chipGroupPriority.getCheckedChipId();
        if (checkedId == R.id.chipPriorityHigh) return Task.PRIORITY_HIGH;
        if (checkedId == R.id.chipPriorityLow) return Task.PRIORITY_LOW;
        return Task.PRIORITY_MEDIUM;
    }

    private void selectPriorityChip(String priority) {
        if (Task.PRIORITY_HIGH.equalsIgnoreCase(priority)) {
            chipGroupPriority.check(R.id.chipPriorityHigh);
        } else if (Task.PRIORITY_LOW.equalsIgnoreCase(priority)) {
            chipGroupPriority.check(R.id.chipPriorityLow);
        } else {
            chipGroupPriority.check(R.id.chipPriorityMedium);
        }
    }

    private static String getText(TextInputEditText editText) {
        return editText.getText() == null ? "" : editText.getText().toString().trim();
    }

    private static class SimpleErrorCleaner implements TextWatcher {
        private final TextInputLayout layout;

        SimpleErrorCleaner(TextInputLayout layout) {
            this.layout = layout;
        }

        @Override
        public void beforeTextChanged(CharSequence s, int start, int count, int after) {
        }

        @Override
        public void onTextChanged(CharSequence s, int start, int before, int count) {
            if (layout.getError() != null) {
                layout.setError(null);
            }
        }

        @Override
        public void afterTextChanged(Editable s) {
        }
    }
}
