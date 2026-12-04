package com.example.studenthub;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

public class TaskDetailsActivity extends AppCompatActivity {

    public static final String EXTRA_TASK_ID = "extra_task_id";

    private DatabaseHelper databaseHelper;
    private SessionManager sessionManager;

    private TextView tvDetailTitle, tvDetailSubject, tvDetailDueDate, tvDetailPriority, tvDetailStatus, tvDetailDescription;
    private int taskId = -1;
    private Task currentTask;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_task_details);

        databaseHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);

        ImageView ivBack = findViewById(R.id.ivBack);
        tvDetailTitle = findViewById(R.id.tvDetailTitle);
        tvDetailSubject = findViewById(R.id.tvDetailSubject);
        tvDetailDueDate = findViewById(R.id.tvDetailDueDate);
        tvDetailPriority = findViewById(R.id.tvDetailPriority);
        tvDetailStatus = findViewById(R.id.tvDetailStatus);
        tvDetailDescription = findViewById(R.id.tvDetailDescription);
        MaterialButton btnEditTask = findViewById(R.id.btnEditTask);
        MaterialButton btnDeleteTask = findViewById(R.id.btnDeleteTask);

        if (getIntent().hasExtra(EXTRA_TASK_ID)) {
            taskId = getIntent().getIntExtra(EXTRA_TASK_ID, -1);
        }

        ivBack.setOnClickListener(v -> finish());
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                finish();
            }
        });

        btnEditTask.setOnClickListener(v -> {
            if (currentTask != null) {
                Intent intent = new Intent(TaskDetailsActivity.this, AddTaskActivity.class);
                intent.putExtra(AddTaskActivity.EXTRA_TASK_ID, currentTask.getId());
                startActivity(intent);
            }
        });

        btnDeleteTask.setOnClickListener(v -> showDeleteConfirmationDialog());
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadTaskDetails();
    }

    private void loadTaskDetails() {
        if (taskId == -1) {
            Toast.makeText(this, getString(R.string.task_not_found), Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        int userId = sessionManager.getUserId();
        currentTask = databaseHelper.getTaskByIdAndUser(taskId, userId);

        if (currentTask != null) {
            tvDetailTitle.setText(currentTask.getTitle());

            Subject subject = databaseHelper.getSubjectByIdAndUser(currentTask.getSubjectId(), userId);
            if (subject != null) {
                tvDetailSubject.setText(subject.getName() + " (" + subject.getCode() + ")");
            } else {
                tvDetailSubject.setText(getString(R.string.subject_not_found));
            }

            String dueDate = currentTask.getDueDate();
            if (dueDate != null && !dueDate.trim().isEmpty()) {
                tvDetailDueDate.setText(dueDate);
            } else {
                tvDetailDueDate.setText("--");
            }

            String priority = currentTask.getPriority();
            if (priority != null && !priority.trim().isEmpty()) {
                TaskUtils.stylePriorityBadge(tvDetailPriority, priority, this);
                tvDetailPriority.setVisibility(View.VISIBLE);
            } else {
                tvDetailPriority.setVisibility(View.GONE);
            }

            String status = currentTask.getStatus();
            if (status != null && !status.trim().isEmpty()) {
                TaskUtils.styleStatusBadge(tvDetailStatus, status, this);
                tvDetailStatus.setVisibility(View.VISIBLE);
            } else {
                tvDetailStatus.setVisibility(View.GONE);
            }

            String desc = currentTask.getDescription();
            if (desc != null && !desc.trim().isEmpty()) {
                tvDetailDescription.setText(desc);
            } else {
                tvDetailDescription.setText(getString(R.string.description_not_available));
            }
        } else {
            Toast.makeText(this, getString(R.string.task_not_found), Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void showDeleteConfirmationDialog() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.delete_task_title)
                .setMessage(R.string.delete_task_confirmation)
                .setPositiveButton(R.string.supprimer, (dialog, which) -> deleteTask())
                .setNegativeButton(R.string.cancel, (dialog, which) -> dialog.dismiss())
                .show();
    }

    private void deleteTask() {
        int userId = sessionManager.getUserId();
        boolean success = databaseHelper.deleteTask(taskId, userId);
        if (success) {
            LottieFeedbackDialog.showSuccess(this,
                    getString(R.string.tasks_title),
                    getString(R.string.task_deleted_successfully),
                    this::finish);
        } else {
            LottieFeedbackDialog.showError(this,
                    getString(R.string.tasks_title),
                    getString(R.string.task_delete_error),
                    null);
        }
    }
}
