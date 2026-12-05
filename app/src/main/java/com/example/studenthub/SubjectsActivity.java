package com.example.studenthub;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.navigation.NavigationView;

import java.util.List;

public class SubjectsActivity extends AppCompatActivity {

    private DatabaseHelper databaseHelper;
    private SessionManager sessionManager;
    private RecyclerView recyclerViewSubjects;
    private LinearLayout layoutEmptyState;
    private MaterialButton btnAddSubject;
    private DrawerLayout drawerLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        databaseHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);

        if (!sessionManager.isLoggedIn()) {
            Intent intent = new Intent(SubjectsActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
            return;
        }

        setContentView(R.layout.activity_subjects);

        ImageView btnMenu = findViewById(R.id.btnMenu);
        recyclerViewSubjects = findViewById(R.id.recyclerViewSubjects);
        layoutEmptyState = findViewById(R.id.layoutEmptyState);
        btnAddSubject = findViewById(R.id.btnAddSubject);
        MaterialButton btnAddFirstSubject = findViewById(R.id.btnAddFirstSubject);
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottomNavigationView);

        drawerLayout = findViewById(R.id.drawerLayout);
        NavigationView navigationView = findViewById(R.id.navigationView);

        recyclerViewSubjects.setLayoutManager(new LinearLayoutManager(this));

        // Setup Drawer Header Info
        View headerView = navigationView.getHeaderView(0);
        if (headerView != null) {
            TextView tvDrawerName = headerView.findViewById(R.id.tvDrawerName);
            TextView tvDrawerEmail = headerView.findViewById(R.id.tvDrawerEmail);
            String fullName = sessionManager.getPrenom() + " " + sessionManager.getNom();
            tvDrawerName.setText(fullName.trim().isEmpty() ? "Student" : fullName);
            tvDrawerEmail.setText(sessionManager.getEmail());
        }

        btnMenu.setOnClickListener(v -> {
            if (drawerLayout.isOpen()) {
                drawerLayout.closeDrawer(GravityCompat.START);
            } else {
                drawerLayout.openDrawer(GravityCompat.START);
            }
        });

        navigationView.setCheckedItem(R.id.nav_drawer_subjects);
        navigationView.setNavigationItemSelectedListener(item -> {
            drawerLayout.closeDrawer(GravityCompat.START);
            int id = item.getItemId();
            if (id == R.id.nav_drawer_home) {
                navigateToHome();
                return true;
            } else if (id == R.id.nav_drawer_subjects) {
                return true;
            } else if (id == R.id.nav_drawer_tasks) {
                Intent intent = new Intent(SubjectsActivity.this, TasksActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
                finish();
                return true;
            } else if (id == R.id.nav_drawer_profile) {
                Intent intent = new Intent(SubjectsActivity.this, ProfileActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
                finish();
                return true;
            } else if (id == R.id.nav_drawer_users) {
                startActivity(new Intent(SubjectsActivity.this, UserListActivity.class));
                return true;
            } else if (id == R.id.nav_drawer_security) {
                startActivity(new Intent(SubjectsActivity.this, SecurityActivity.class));
                return true;
            } else if (id == R.id.nav_drawer_logout) {
                showLogoutConfirmationDialog();
                return true;
            }
            return false;
        });

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (drawerLayout.isOpen()) {
                    drawerLayout.closeDrawer(GravityCompat.START);
                } else {
                    navigateToHome();
                }
            }
        });

        btnAddSubject.setOnClickListener(v -> openAddSubject());
        btnAddFirstSubject.setOnClickListener(v -> openAddSubject());

        // Persistent Bottom Navigation
        bottomNavigationView.setSelectedItemId(R.id.nav_subjects);
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                navigateToHome();
                return true;
            } else if (id == R.id.nav_subjects) {
                return true;
            } else if (id == R.id.nav_tasks) {
                Intent intent = new Intent(SubjectsActivity.this, TasksActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
                finish();
                return true;
            } else if (id == R.id.nav_profile) {
                Intent intent = new Intent(SubjectsActivity.this, ProfileActivity.class);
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
        if (!sessionManager.isLoggedIn()) {
            Intent intent = new Intent(SubjectsActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
            return;
        }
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

    private void showLogoutConfirmationDialog() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.logout_confirm_title)
                .setMessage(R.string.logout_confirm_message)
                .setPositiveButton(R.string.logout_button, (dialog, which) -> {
                    sessionManager.logoutUser();
                    Intent intent = new Intent(SubjectsActivity.this, LoginActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                })
                .setNegativeButton(R.string.cancel, (dialog, which) -> dialog.dismiss())
                .show();
    }
}
