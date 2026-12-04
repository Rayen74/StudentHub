package com.example.studenthub;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;

import java.util.List;

public class TasksActivity extends AppCompatActivity {

    private DatabaseHelper databaseHelper;
    private SessionManager sessionManager;
    private RecyclerView recyclerViewTasks;
    private LinearLayout layoutEmptyState;
    private MaterialButton btnAddTask;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tasks);

        databaseHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);

        ImageView ivBack = findViewById(R.id.ivBack);
        recyclerViewTasks = findViewById(R.id.recyclerViewTasks);
        layoutEmptyState = findViewById(R.id.layoutEmptyState);
        btnAddTask = findViewById(R.id.btnAddTask);
        MaterialButton btnAddFirstTask = findViewById(R.id.btnAddFirstTask);
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottomNavigationView);

        recyclerViewTasks.setLayoutManager(new LinearLayoutManager(this));

        ivBack.setOnClickListener(v -> navigateToHome());
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                navigateToHome();
            }
        });

        btnAddTask.setOnClickListener(v -> openAddTask());
        btnAddFirstTask.setOnClickListener(v -> openAddTask());

        // Persistent Bottom Navigation
        bottomNavigationView.setSelectedItemId(R.id.nav_tasks);
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                navigateToHome();
                return true;
            } else if (id == R.id.nav_subjects) {
                Intent intent = new Intent(TasksActivity.this, SubjectsActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
                finish();
                return true;
            } else if (id == R.id.nav_tasks) {
                return true;
            } else if (id == R.id.nav_profile) {
                Intent intent = new Intent(TasksActivity.this, ProfileActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
                finish();
                return true;
            }
            return false;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadTasks();
    }

    private void loadTasks() {
        int userId = sessionManager.getUserId();
        List<Task> taskList = databaseHelper.getTasksByUser(userId);

        TaskAdapter adapter = new TaskAdapter(taskList, new TaskAdapter.OnTaskActionListener() {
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

        recyclerViewTasks.setAdapter(adapter);

        if (taskList.isEmpty()) {
            layoutEmptyState.setVisibility(View.VISIBLE);
            recyclerViewTasks.setVisibility(View.GONE);
        } else {
            layoutEmptyState.setVisibility(View.GONE);
            recyclerViewTasks.setVisibility(View.VISIBLE);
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
