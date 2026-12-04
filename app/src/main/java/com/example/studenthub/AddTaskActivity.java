package com.example.studenthub;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;

public class AddTaskActivity extends AppCompatActivity {

    public static final String EXTRA_TASK_ID = "extra_task_id";

    private DatabaseHelper databaseHelper;
    private SessionManager sessionManager;

    private AutoCompleteTextView autoCompleteSubject, autoCompletePriority, autoCompleteStatus;
    private TextInputEditText etTaskTitle, etTaskDueDate, etTaskDescription;
    private MaterialButton btnSaveTask;
    private TextView tvBarTitle;

    private int taskId = -1;
    private boolean isEditMode = false;

    private List<Subject> subjectList;
    private List<String> subjectNames;
    private int selectedSubjectId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_task);

        databaseHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);

        ImageView ivBack = findViewById(R.id.ivBack);
        tvBarTitle = findViewById(R.id.tvBarTitle);
        autoCompleteSubject = findViewById(R.id.autoCompleteSubject);
        autoCompletePriority = findViewById(R.id.autoCompletePriority);
        autoCompleteStatus = findViewById(R.id.autoCompleteStatus);
        etTaskTitle = findViewById(R.id.etTaskTitle);
        etTaskDueDate = findViewById(R.id.etTaskDueDate);
        etTaskDescription = findViewById(R.id.etTaskDescription);
        btnSaveTask = findViewById(R.id.btnSaveTask);

        ivBack.setOnClickListener(v -> finish());

        setupDropdowns();
        loadSubjects();

        if (getIntent().hasExtra(EXTRA_TASK_ID)) {
            taskId = getIntent().getIntExtra(EXTRA_TASK_ID, -1);
            if (taskId != -1) {
                isEditMode = true;
                tvBarTitle.setText(getString(R.string.edit_task));
                btnSaveTask.setText(getString(R.string.save_task_changes));
                loadTaskData(taskId);
            }
        }

        btnSaveTask.setOnClickListener(v -> saveTask());
    }

    private void setupDropdowns() {
        // Priority options
        String[] priorities = {
                getString(R.string.priority_low),
                getString(R.string.priority_medium),
                getString(R.string.priority_high)
        };
        ArrayAdapter<String> priorityAdapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, priorities);
        autoCompletePriority.setAdapter(priorityAdapter);
        if (priorities.length > 0) {
            autoCompletePriority.setText(priorities[0], false);
        }

        // Status options
        String[] statuses = {
                getString(R.string.status_todo),
                getString(R.string.status_in_progress),
                getString(R.string.status_completed)
        };
        ArrayAdapter<String> statusAdapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, statuses);
        autoCompleteStatus.setAdapter(statusAdapter);
        if (statuses.length > 0) {
            autoCompleteStatus.setText(statuses[0], false);
        }
    }

    private void loadSubjects() {
        int userId = sessionManager.getUserId();
        subjectList = databaseHelper.getSubjectsByUser(userId);
        subjectNames = new ArrayList<>();

        for (Subject subject : subjectList) {
            subjectNames.add(subject.getName() + " (" + subject.getCode() + ")");
        }

        if (subjectNames.isEmpty()) {
            Toast.makeText(this, getString(R.string.no_subjects_for_task), Toast.LENGTH_LONG).show();
        }

        ArrayAdapter<String> subjectAdapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, subjectNames);
        autoCompleteSubject.setAdapter(subjectAdapter);

        if (!subjectNames.isEmpty()) {
            autoCompleteSubject.setText(subjectNames.get(0), false);
            selectedSubjectId = subjectList.get(0).getId();
        }

        autoCompleteSubject.setOnItemClickListener((parent, view, position, id) -> {
            if (position >= 0 && position < subjectList.size()) {
                selectedSubjectId = subjectList.get(position).getId();
            }
        });
    }

    private void loadTaskData(int id) {
        int userId = sessionManager.getUserId();
        Task task = databaseHelper.getTaskByIdAndUser(id, userId);
        if (task != null) {
            etTaskTitle.setText(task.getTitle());
            etTaskDueDate.setText(task.getDueDate());
            etTaskDescription.setText(task.getDescription());

            if (task.getPriority() != null) {
                autoCompletePriority.setText(task.getPriority(), false);
            }
            if (task.getStatus() != null) {
                autoCompleteStatus.setText(task.getStatus(), false);
            }

            selectedSubjectId = task.getSubjectId();
            for (int i = 0; i < subjectList.size(); i++) {
                if (subjectList.get(i).getId() == selectedSubjectId) {
                    autoCompleteSubject.setText(subjectNames.get(i), false);
                    break;
                }
            }
        } else {
            Toast.makeText(this, getString(R.string.task_not_found), Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void saveTask() {
        String title = etTaskTitle.getText() != null ? etTaskTitle.getText().toString().trim() : "";
        String dueDate = etTaskDueDate.getText() != null ? etTaskDueDate.getText().toString().trim() : "";
        String priority = autoCompletePriority.getText() != null ? autoCompletePriority.getText().toString().trim() : "";
        String status = autoCompleteStatus.getText() != null ? autoCompleteStatus.getText().toString().trim() : "";
        String description = etTaskDescription.getText() != null ? etTaskDescription.getText().toString().trim() : "";

        if (title.isEmpty()) {
            etTaskTitle.setError(getString(R.string.task_title_required));
            Toast.makeText(this, getString(R.string.task_title_required), Toast.LENGTH_SHORT).show();
            return;
        }

        if (selectedSubjectId == -1) {
            Toast.makeText(this, getString(R.string.no_subjects_for_task), Toast.LENGTH_SHORT).show();
            return;
        }

        int userId = sessionManager.getUserId();

        if (!isEditMode) {
            Task newTask = new Task(title, description, dueDate, priority, status, selectedSubjectId, userId);
            long rowId = databaseHelper.insertTask(newTask);
            if (rowId != -1) {
                LottieFeedbackDialog.showSuccess(this,
                        getString(R.string.tasks_title),
                        getString(R.string.task_added_successfully),
                        this::finish);
            } else {
                LottieFeedbackDialog.showError(this,
                        getString(R.string.tasks_title),
                        getString(R.string.task_save_error),
                        null);
            }
        } else {
            Task updatedTask = new Task(taskId, title, description, dueDate, priority, status, selectedSubjectId, userId);
            boolean success = databaseHelper.updateTask(updatedTask, userId);
            if (success) {
                LottieFeedbackDialog.showSuccess(this,
                        getString(R.string.tasks_title),
                        getString(R.string.task_updated_successfully),
                        this::finish);
            } else {
                LottieFeedbackDialog.showError(this,
                        getString(R.string.tasks_title),
                        getString(R.string.task_save_error),
                        null);
            }
        }
    }
}
