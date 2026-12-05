package com.example.studenthub;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;

import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.util.List;

public class SubjectsActivity extends BaseActivity {

    private DatabaseHelper databaseHelper;
    private SessionManager sessionManager;
    private RecyclerView recyclerViewSubjects;
    private LinearLayout layoutEmptyState;
    private MaterialButton btnAddSubject;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        databaseHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);

        setContentView(R.layout.activity_subjects);

        recyclerViewSubjects = findViewById(R.id.recyclerViewSubjects);
        layoutEmptyState = findViewById(R.id.layoutEmptyState);
        btnAddSubject = findViewById(R.id.btnAddSubject);

        recyclerViewSubjects.setLayoutManager(new LinearLayoutManager(this));

        btnAddSubject.setOnClickListener(v -> openAddSubject());
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadSubjects();
    }

    private void loadSubjects() {
        int userId = sessionManager.getUserId();
        List<Subject> subjectList = databaseHelper.getSubjectsByUser(userId);

        SubjectAdapter adapter = new SubjectAdapter(subjectList, new SubjectAdapter.OnSubjectActionListener() {
            @Override
            public void onView(Subject subject) {
                Intent intent = new Intent(SubjectsActivity.this, SubjectDetailsActivity.class);
                intent.putExtra(SubjectDetailsActivity.EXTRA_SUBJECT_ID, subject.getId());
                startActivity(intent);
            }

            @Override
            public void onEdit(Subject subject) {
                Intent intent = new Intent(SubjectsActivity.this, AddSubjectActivity.class);
                intent.putExtra(AddSubjectActivity.EXTRA_SUBJECT_ID, subject.getId());
                startActivity(intent);
            }

            @Override
            public void onDelete(Subject subject) {
                showDeleteConfirmationDialog(subject);
            }
        });

        recyclerViewSubjects.setAdapter(adapter);

        if (subjectList.isEmpty()) {
            layoutEmptyState.setVisibility(View.VISIBLE);
            recyclerViewSubjects.setVisibility(View.GONE);
        } else {
            layoutEmptyState.setVisibility(View.GONE);
            recyclerViewSubjects.setVisibility(View.VISIBLE);
        }
    }

    private void showDeleteConfirmationDialog(Subject subject) {
        int userId = sessionManager.getUserId();
        int taskCount = databaseHelper.getTaskCountForSubject(subject.getId(), userId);
        String message = taskCount > 0 ?
                getString(R.string.delete_subject_with_tasks_confirmation, taskCount) :
                getString(R.string.delete_subject_confirmation);

        new AlertDialog.Builder(this)
                .setTitle(R.string.delete_subject_title)
                .setMessage(message)
                .setPositiveButton(R.string.supprimer, (dialog, which) -> deleteSubject(subject))
                .setNegativeButton(R.string.cancel, (dialog, which) -> dialog.dismiss())
                .show();
    }

    private void deleteSubject(Subject subject) {
        int userId = sessionManager.getUserId();
        boolean success = databaseHelper.deleteSubject(subject.getId(), userId);
        if (success) {
            LottieFeedbackDialog.showSuccess(this,
                    getString(R.string.subjects_title),
                    getString(R.string.subject_deleted_successfully),
                    this::loadSubjects);
        } else {
            LottieFeedbackDialog.showError(this,
                    getString(R.string.subjects_title),
                    getString(R.string.subject_delete_error),
                    null);
        }
    }

    private void openAddSubject() {
        Intent intent = new Intent(SubjectsActivity.this, AddSubjectActivity.class);
        startActivity(intent);
    }

    private void navigateToHome() {
        Intent intent = new Intent(SubjectsActivity.this, HomeActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
        finish();
    }
}
