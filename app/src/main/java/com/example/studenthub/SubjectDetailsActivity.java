package com.example.studenthub;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.util.List;

public class SubjectDetailsActivity extends AppCompatActivity {

    public static final String EXTRA_SUBJECT_ID = "extra_subject_id";

    private DatabaseHelper databaseHelper;
    private SessionManager sessionManager;

    private TextView tvDetailName, tvDetailCode, tvDetailTeacher, tvDetailDescription, tvTaskSummary;
    private RecyclerView recyclerViewSubjectTasks;
    private int subjectId = -1;
    private Subject currentSubject;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        databaseHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);

        if (!sessionManager.isLoggedIn()) {
            Intent intent = new Intent(SubjectDetailsActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
            return;
        }

        setContentView(R.layout.activity_subject_details);

        ImageView ivBack = findViewById(R.id.ivBack);
        tvDetailName = findViewById(R.id.tvDetailName);
        tvDetailCode = findViewById(R.id.tvDetailCode);
        tvDetailTeacher = findViewById(R.id.tvDetailTeacher);
        tvDetailDescription = findViewById(R.id.tvDetailDescription);
        tvTaskSummary = findViewById(R.id.tvTaskSummary);
        recyclerViewSubjectTasks = findViewById(R.id.recyclerViewSubjectTasks);
        MaterialButton btnEditSubject = findViewById(R.id.btnEditSubject);
        MaterialButton btnDeleteSubject = findViewById(R.id.btnDeleteSubject);

        recyclerViewSubjectTasks.setLayoutManager(new LinearLayoutManager(this));

        if (getIntent().hasExtra(EXTRA_SUBJECT_ID)) {
            subjectId = getIntent().getIntExtra(EXTRA_SUBJECT_ID, -1);
        }

        ivBack.setOnClickListener(v -> finish());
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                finish();
            }
        });

        btnEditSubject.setOnClickListener(v -> {
            if (currentSubject != null) {
                Intent intent = new Intent(SubjectDetailsActivity.this, AddSubjectActivity.class);
                intent.putExtra(AddSubjectActivity.EXTRA_SUBJECT_ID, currentSubject.getId());
                startActivity(intent);
            }
        });

        btnDeleteSubject.setOnClickListener(v -> showDeleteConfirmationDialog());
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadSubjectDetails();
    }

    private void loadSubjectDetails() {
        if (subjectId == -1) {
            Toast.makeText(this, getString(R.string.subject_not_found), Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        int userId = sessionManager.getUserId();
        currentSubject = databaseHelper.getSubjectByIdAndUser(subjectId, userId);

        if (currentSubject != null) {
            tvDetailName.setText(currentSubject.getName());
            tvDetailCode.setText(currentSubject.getCode());

            String teacher = currentSubject.getTeacher();
            if (teacher != null && !teacher.trim().isEmpty()) {
                tvDetailTeacher.setText(teacher);
            } else {
                tvDetailTeacher.setText(getString(R.string.teacher_not_specified));
            }

            String desc = currentSubject.getDescription();
            if (desc != null && !desc.trim().isEmpty()) {
                tvDetailDescription.setText(desc);
            } else {
                tvDetailDescription.setText(getString(R.string.description_not_available));
            }

            // Load associated tasks
            List<Task> subjectTasks = databaseHelper.getTasksBySubject(subjectId, userId);
            int totalTasks = subjectTasks.size();
            int completedTasks = 0;
            for (Task t : subjectTasks) {
                if ("COMPLETED".equalsIgnoreCase(t.getStatus())) {
                    completedTasks++;
                }
            }
            int remainingTasks = totalTasks - completedTasks;
            tvTaskSummary.setText("Tasks: " + totalTasks + " total | " + completedTasks + " completed | " + remainingTasks + " remaining");

            TaskAdapter adapter = new TaskAdapter(subjectTasks, new TaskAdapter.OnTaskActionListener() {
                @Override
                public void onView(Task task) {
                    Intent intent = new Intent(SubjectDetailsActivity.this, TaskDetailsActivity.class);
                    intent.putExtra(TaskDetailsActivity.EXTRA_TASK_ID, task.getId());
                    startActivity(intent);
                }

                @Override
                public void onEdit(Task task) {
                    Intent intent = new Intent(SubjectDetailsActivity.this, AddTaskActivity.class);
                    intent.putExtra(AddTaskActivity.EXTRA_TASK_ID, task.getId());
                    startActivity(intent);
                }

                @Override
                public void onDelete(Task task) {
                    databaseHelper.deleteTask(task.getId(), userId);
                    loadSubjectDetails();
                }
            }, databaseHelper, userId);
            recyclerViewSubjectTasks.setAdapter(adapter);

        } else {
            Toast.makeText(this, getString(R.string.subject_not_found), Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void showDeleteConfirmationDialog() {
        int userId = sessionManager.getUserId();
        int taskCount = databaseHelper.getTaskCountForSubject(subjectId, userId);

        String message = getString(R.string.delete_subject_confirmation);
        if (taskCount > 0) {
            message = "This subject has " + taskCount + " associated task(s) that will also be permanently deleted. " + message;
        }

        new AlertDialog.Builder(this)
                .setTitle(R.string.delete_subject_title)
                .setMessage(message)
                .setPositiveButton(R.string.supprimer, (dialog, which) -> deleteSubject())
                .setNegativeButton(R.string.cancel, (dialog, which) -> dialog.dismiss())
                .show();
    }

    private void deleteSubject() {
        int userId = sessionManager.getUserId();
        boolean success = databaseHelper.deleteSubject(subjectId, userId);
        if (success) {
            LottieFeedbackDialog.showSuccess(this,
                    getString(R.string.subjects_title),
                    getString(R.string.subject_deleted_successfully),
                    this::finish);
        } else {
            LottieFeedbackDialog.showError(this,
                    getString(R.string.subjects_title),
                    getString(R.string.subject_delete_error),
                    null);
        }
    }
}
