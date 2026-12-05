package com.example.studenthub;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.Spinner;

import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class TasksActivity extends BaseActivity {

    private DatabaseHelper databaseHelper;
    private SessionManager sessionManager;
    private RecyclerView recyclerViewTasks;
    private LinearLayout layoutEmptyState;
    private TextInputEditText etSearchTasks;
    private Spinner spinnerFilter, spinnerSort;

    private List<Task> allTasks = new ArrayList<>();
    private List<Task> filteredTasks = new ArrayList<>();
    private TaskAdapter taskAdapter;

    private String currentFilter = "ALL";
    private String currentSort = "DUE_DATE";
    private String searchQuery = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        databaseHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);

        setContentView(R.layout.activity_tasks);

        recyclerViewTasks = findViewById(R.id.recyclerViewTasks);
        layoutEmptyState = findViewById(R.id.layoutEmptyState);
        MaterialButton btnAddTask = findViewById(R.id.btnAddTask);
        etSearchTasks = findViewById(R.id.etSearchTasks);
        spinnerFilter = findViewById(R.id.spinnerFilter);
        spinnerSort = findViewById(R.id.spinnerSort);

        recyclerViewTasks.setLayoutManager(new LinearLayoutManager(this));

        setupSpinners();

        etSearchTasks.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchQuery = s != null ? s.toString().trim() : "";
                filterAndSortTasks();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        btnAddTask.setOnClickListener(v -> openAddTask());
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadTasks();
    }

    private void loadTasks() {
        int userId = sessionManager.getUserId();
        allTasks = databaseHelper.getTasksByUser(userId);
        filterAndSortTasks();
    }

    private void setupSpinners() {
        // Filter options: All, To Do, In Progress, Completed, High Priority
        String[] filterOptions = {
                getString(R.string.filter_all),
                getString(R.string.filter_todo),
                getString(R.string.filter_in_progress),
                getString(R.string.filter_completed),
                getString(R.string.filter_high_priority)
        };
        ArrayAdapter<String> filterAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, filterOptions);
        filterAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerFilter.setAdapter(filterAdapter);

        spinnerFilter.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                switch (position) {
                    case 0: currentFilter = "ALL"; break;
                    case 1: currentFilter = "TODO"; break;
                    case 2: currentFilter = "IN_PROGRESS"; break;
                    case 3: currentFilter = "COMPLETED"; break;
                    case 4: currentFilter = "HIGH_PRIORITY"; break;
                }
                filterAndSortTasks();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        // Sort options: Due Date, Priority, Title
        String[] sortOptions = {
                getString(R.string.sort_due_date),
                getString(R.string.sort_priority),
                getString(R.string.sort_title)
        };
        ArrayAdapter<String> sortAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, sortOptions);
        sortAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerSort.setAdapter(sortAdapter);

        spinnerSort.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                switch (position) {
                    case 0: currentSort = "DUE_DATE"; break;
                    case 1: currentSort = "PRIORITY"; break;
                    case 2: currentSort = "TITLE"; break;
                }
                filterAndSortTasks();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void filterAndSortTasks() {
        filteredTasks.clear();

        for (Task task : allTasks) {
            // Apply search query
            if (!searchQuery.isEmpty()) {
                boolean matchesTitle = task.getTitle() != null && task.getTitle().toLowerCase().contains(searchQuery.toLowerCase());
                boolean matchesDesc = task.getDescription() != null && task.getDescription().toLowerCase().contains(searchQuery.toLowerCase());
                if (!matchesTitle && !matchesDesc) {
                    continue;
                }
            }

            // Apply status/priority filter
            if ("TODO".equals(currentFilter)) {
                if (!"TODO".equals(task.getStatus())) continue;
            } else if ("IN_PROGRESS".equals(currentFilter)) {
                if (!"IN_PROGRESS".equals(task.getStatus())) continue;
            } else if ("COMPLETED".equals(currentFilter)) {
                if (!"COMPLETED".equals(task.getStatus())) continue;
            } else if ("HIGH_PRIORITY".equals(currentFilter)) {
                if (!"HIGH".equals(task.getPriority())) continue;
            }

            filteredTasks.add(task);
        }

        // Apply sorting
        Comparator<Task> comparator;
        if ("PRIORITY".equals(currentSort)) {
            comparator = (t1, t2) -> getPriorityWeight(t2.getPriority()) - getPriorityWeight(t1.getPriority());
        } else if ("TITLE".equals(currentSort)) {
            comparator = (t1, t2) -> {
                String title1 = t1.getTitle() != null ? t1.getTitle() : "";
                String title2 = t2.getTitle() != null ? t2.getTitle() : "";
                return title1.compareToIgnoreCase(title2);
            };
        } else {
            // DUE_DATE (default)
            comparator = (t1, t2) -> {
                String d1 = t1.getDueDate() != null ? t1.getDueDate() : "";
                String d2 = t2.getDueDate() != null ? t2.getDueDate() : "";
                return d1.compareTo(d2);
            };
        }
        Collections.sort(filteredTasks, comparator);

        int userId = sessionManager.getUserId();
        taskAdapter = new TaskAdapter(filteredTasks, new TaskAdapter.OnTaskActionListener() {
            @Override
            public void onView(Task task) {
                Intent intent = new Intent(TasksActivity.this, TaskDetailsActivity.class);
                intent.putExtra(TaskDetailsActivity.EXTRA_TASK_ID, task.getId());
                startActivity(intent);
            }

            @Override
            public void onEdit(Task task) {
                Intent intent = new Intent(TasksActivity.this, AddTaskActivity.class);
                intent.putExtra(AddTaskActivity.EXTRA_TASK_ID, task.getId());
                startActivity(intent);
            }

            @Override
            public void onDelete(Task task) {
                showDeleteConfirmationDialog(task);
            }
        }, databaseHelper, userId);

        recyclerViewTasks.setAdapter(taskAdapter);

        if (filteredTasks.isEmpty()) {
            layoutEmptyState.setVisibility(View.VISIBLE);
            recyclerViewTasks.setVisibility(View.GONE);
        } else {
            layoutEmptyState.setVisibility(View.GONE);
            recyclerViewTasks.setVisibility(View.VISIBLE);
        }
    }

    private int getPriorityWeight(String priority) {
        if (priority == null) return 0;
        switch (priority) {
            case "HIGH": return 3;
            case "MEDIUM": return 2;
            case "LOW": return 1;
            default: return 0;
        }
    }

    private void showDeleteConfirmationDialog(Task task) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.delete_task_title)
                .setMessage(R.string.delete_task_confirmation)
                .setPositiveButton(R.string.supprimer, (dialog, which) -> deleteTask(task))
                .setNegativeButton(R.string.cancel, (dialog, which) -> dialog.dismiss())
                .show();
    }

    private void deleteTask(Task task) {
        int userId = sessionManager.getUserId();
        boolean success = databaseHelper.deleteTask(task.getId(), userId);
        if (success) {
            LottieFeedbackDialog.showSuccess(this,
                    getString(R.string.tasks_title),
                    getString(R.string.task_deleted_successfully),
                    this::loadTasks);
        } else {
            LottieFeedbackDialog.showError(this,
                    getString(R.string.tasks_title),
                    getString(R.string.task_delete_error),
                    null);
                }
    }

    private void openAddTask() {
        Intent intent = new Intent(TasksActivity.this, AddTaskActivity.class);
        startActivity(intent);
    }

    private void navigateToHome() {
        Intent intent = new Intent(TasksActivity.this, HomeActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
        finish();
    }
}
