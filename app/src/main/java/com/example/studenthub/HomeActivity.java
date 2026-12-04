package com.example.studenthub;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.os.LocaleListCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class HomeActivity extends AppCompatActivity {

    private SessionManager sessionManager;
    private DatabaseHelper databaseHelper;
    private TextView tvWelcome;
    private TextView tvStatTotal, tvStatTodo, tvStatInProgress, tvStatCompleted, tvStatOverdue;
    private RecyclerView recyclerViewUpcoming;
    private MaterialButton btnToggleTheme;
    private MaterialButton btnToggleLang;

    private final ExecutorService executorService = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sessionManager = new SessionManager(this);
        databaseHelper = new DatabaseHelper(this);

        setContentView(R.layout.activity_home);

        tvWelcome = findViewById(R.id.tvWelcome);
        btnToggleTheme = findViewById(R.id.btnToggleTheme);
        btnToggleLang = findViewById(R.id.btnToggleLang);
        ImageView ivProfileAvatar = findViewById(R.id.ivProfileAvatar);

        tvStatTotal = findViewById(R.id.tvStatTotal);
        tvStatTodo = findViewById(R.id.tvStatTodo);
        tvStatInProgress = findViewById(R.id.tvStatInProgress);
        tvStatCompleted = findViewById(R.id.tvStatCompleted);
        tvStatOverdue = findViewById(R.id.tvStatOverdue);
        recyclerViewUpcoming = findViewById(R.id.recyclerViewUpcoming);
        recyclerViewUpcoming.setLayoutManager(new LinearLayoutManager(this));

        MaterialCardView cardMatieres = findViewById(R.id.cardMatieres);
        MaterialCardView cardTaches = findViewById(R.id.cardTaches);
        MaterialCardView cardEcheances = findViewById(R.id.cardEcheances);
        MaterialCardView cardProfile = findViewById(R.id.cardProfile);
        MaterialCardView cardUsers = findViewById(R.id.cardUsers);
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottomNavigationView);

        updateUI();
        loadStatistics();

        // Theme Toggle
        btnToggleTheme.setOnClickListener(v -> {
            boolean currentDark = sessionManager.isDarkMode();
            boolean newDark = !currentDark;
            sessionManager.setDarkMode(newDark);
            if (newDark) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
                Toast.makeText(this, getString(R.string.toast_theme_dark), Toast.LENGTH_SHORT).show();
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
                Toast.makeText(this, getString(R.string.toast_theme_light), Toast.LENGTH_SHORT).show();
            }
        });

        // Language Toggle (FR / EN)
        btnToggleLang.setOnClickListener(v -> {
            String currentLang = sessionManager.getLanguage();
            String newLang = "en".equalsIgnoreCase(currentLang) ? "fr" : "en";
            sessionManager.setLanguage(newLang);

            LocaleListCompat appLocales = LocaleListCompat.forLanguageTags(newLang);
            AppCompatDelegate.setApplicationLocales(appLocales);
        });

        ivProfileAvatar.setOnClickListener(v -> startActivity(new Intent(HomeActivity.this, ProfileActivity.class)));

        // Academic Feature Cards
        cardMatieres.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, SubjectsActivity.class);
            startActivity(intent);
        });

        cardTaches.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, TasksActivity.class);
            startActivity(intent);
        });
        cardEcheances.setOnClickListener(v -> showAcademicInfoDialog(getString(R.string.section_echeances_title), getString(R.string.section_echeances_info_message)));

        // Primary Destination Cards
        cardProfile.setOnClickListener(v -> startActivity(new Intent(HomeActivity.this, ProfileActivity.class)));
        cardUsers.setOnClickListener(v -> startActivity(new Intent(HomeActivity.this, UserListActivity.class)));

        // Bottom Navigation
        bottomNavigationView.setSelectedItemId(R.id.nav_home);
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                return true;
            } else if (id == R.id.nav_subjects) {
                Intent intent = new Intent(HomeActivity.this, SubjectsActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
                finish();
                return true;
            } else if (id == R.id.nav_tasks) {
                Intent intent = new Intent(HomeActivity.this, TasksActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
                finish();
                return true;
            } else if (id == R.id.nav_profile) {
                Intent intent = new Intent(HomeActivity.this, ProfileActivity.class);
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
        updateUI();
        loadStatistics();
    }

    private void updateUI() {
        String prenom = sessionManager.getPrenom();
        if (prenom != null && !prenom.isEmpty()) {
            tvWelcome.setText(getString(R.string.welcome_user, prenom));
        } else {
            tvWelcome.setText(getString(R.string.welcome));
        }

        if (sessionManager.isDarkMode()) {
            btnToggleTheme.setText(getString(R.string.theme_dark));
        } else {
            btnToggleTheme.setText(getString(R.string.theme_light));
        }

        String currentLang = sessionManager.getLanguage();
        if ("en".equalsIgnoreCase(currentLang)) {
            btnToggleLang.setText(getString(R.string.lang_en));
        } else {
            btnToggleLang.setText(getString(R.string.lang_fr));
        }
    }

    private void loadStatistics() {
        int userId = sessionManager.getUserId();
        String currentDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

        executorService.execute(() -> {
            int total = databaseHelper.getTaskCountByUser(userId);
            int todo = databaseHelper.getTaskCountByStatusAndUser(userId, "TODO");
            int inProgress = databaseHelper.getTaskCountByStatusAndUser(userId, "IN_PROGRESS");
            int completed = databaseHelper.getTaskCountByStatusAndUser(userId, "COMPLETED");
            int overdue = databaseHelper.getOverdueTaskCountByUser(userId, currentDate);
            List<Task> upcoming = databaseHelper.getUpcomingDeadlinesByUser(userId, 5);

            mainHandler.post(() -> {
                if (tvStatTotal != null) tvStatTotal.setText(String.valueOf(total));
                if (tvStatTodo != null) tvStatTodo.setText(String.valueOf(todo));
                if (tvStatInProgress != null) tvStatInProgress.setText(String.valueOf(inProgress));
                if (tvStatCompleted != null) tvStatCompleted.setText(String.valueOf(completed));
                if (tvStatOverdue != null) tvStatOverdue.setText(String.valueOf(overdue));

                if (recyclerViewUpcoming != null) {
                    TaskAdapter adapter = new TaskAdapter(upcoming, new TaskAdapter.OnTaskActionListener() {
                        @Override
                        public void onView(Task task) {
                            Intent intent = new Intent(HomeActivity.this, TaskDetailsActivity.class);
                            intent.putExtra(TaskDetailsActivity.EXTRA_TASK_ID, task.getId());
                            startActivity(intent);
                        }

                        @Override
                        public void onEdit(Task task) {
                            Intent intent = new Intent(HomeActivity.this, AddTaskActivity.class);
                            intent.putExtra(AddTaskActivity.EXTRA_TASK_ID, task.getId());
                            startActivity(intent);
                        }

                        @Override
                        public void onDelete(Task task) {
                            new AlertDialog.Builder(HomeActivity.this)
                                    .setTitle(R.string.delete_task_title)
                                    .setMessage(R.string.delete_task_confirmation)
                                    .setPositiveButton(R.string.supprimer, (d, w) -> {
                                        databaseHelper.deleteTask(task.getId(), userId);
                                        loadStatistics();
                                    })
                                    .setNegativeButton(R.string.cancel, (d, w) -> d.dismiss())
                                    .show();
                        }
                    }, databaseHelper, userId);
                    recyclerViewUpcoming.setAdapter(adapter);
                }
            });
        });
    }

    private void showAcademicInfoDialog(String title, String message) {
        new AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton(R.string.ok, (dialog, which) -> dialog.dismiss())
                .show();
    }
}
