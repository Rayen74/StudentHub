package com.example.studenthub;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.os.LocaleListCompat;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.navigation.NavigationView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class HomeActivity extends AppCompatActivity {

    private SessionManager sessionManager;
    private DatabaseHelper databaseHelper;
    private TextView tvWelcome;
    private TextView tvHomeAvatarInitials;
    private TextView tvStatTotal, tvStatTodo, tvStatInProgress, tvStatCompleted, tvStatOverdue;
    private RecyclerView recyclerViewUpcoming;
    private MaterialButton btnToggleTheme;
    private MaterialButton btnToggleLang;
    private DrawerLayout drawerLayout;
    private DonutChartView chartTaskProgress;
    private WeeklyProductivityChartView chartWeeklyProductivity;
    private PriorityDistributionChartView chartTaskPriorities;

    private final ExecutorService executorService = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sessionManager = new SessionManager(this);
        databaseHelper = new DatabaseHelper(this);

        if (!sessionManager.isLoggedIn()) {
            startActivity(new Intent(HomeActivity.this, LoginActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_home);

        tvWelcome = findViewById(R.id.tvWelcome);
        tvHomeAvatarInitials = findViewById(R.id.tvHomeAvatarInitials);
        btnToggleTheme = findViewById(R.id.btnToggleTheme);
        btnToggleLang = findViewById(R.id.btnToggleLang);
        View ivProfileAvatar = findViewById(R.id.ivProfileAvatar);
        ImageView btnMenu = findViewById(R.id.btnMenu);

        drawerLayout = findViewById(R.id.drawerLayout);
        NavigationView navigationView = findViewById(R.id.navigationView);

        tvStatTotal = findViewById(R.id.tvStatTotal);
        tvStatTodo = findViewById(R.id.tvStatTodo);
        tvStatInProgress = findViewById(R.id.tvStatInProgress);
        tvStatCompleted = findViewById(R.id.tvStatCompleted);
        tvStatOverdue = findViewById(R.id.tvStatOverdue);
        recyclerViewUpcoming = findViewById(R.id.recyclerViewUpcoming);
        recyclerViewUpcoming.setLayoutManager(new LinearLayoutManager(this));

        chartTaskProgress = findViewById(R.id.chartTaskProgress);
        chartWeeklyProductivity = findViewById(R.id.chartWeeklyProductivity);
        chartTaskPriorities = findViewById(R.id.chartTaskPriorities);

        BottomNavigationView bottomNavigationView = findViewById(R.id.bottomNavigationView);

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

        navigationView.setNavigationItemSelectedListener(item -> {
            drawerLayout.closeDrawer(GravityCompat.START);
            int id = item.getItemId();
            if (id == R.id.nav_drawer_home) {
                return true;
            } else if (id == R.id.nav_drawer_subjects) {
                startActivity(new Intent(HomeActivity.this, SubjectsActivity.class));
                return true;
            } else if (id == R.id.nav_drawer_tasks) {
                startActivity(new Intent(HomeActivity.this, TasksActivity.class));
                return true;
            } else if (id == R.id.nav_drawer_profile) {
                startActivity(new Intent(HomeActivity.this, ProfileActivity.class));
                return true;
            } else if (id == R.id.nav_drawer_users) {
                startActivity(new Intent(HomeActivity.this, UserListActivity.class));
                return true;
            } else if (id == R.id.nav_drawer_security) {
                startActivity(new Intent(HomeActivity.this, SecurityActivity.class));
                return true;
            } else if (id == R.id.nav_drawer_logout) {
                showLogoutConfirmationDialog();
                return true;
            }
            return false;
        });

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
                return true;
            } else if (id == R.id.nav_tasks) {
                Intent intent = new Intent(HomeActivity.this, TasksActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
                return true;
            } else if (id == R.id.nav_profile) {
                Intent intent = new Intent(HomeActivity.this, ProfileActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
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
        String nom = sessionManager.getNom();
        String namePart = (prenom != null && !prenom.isEmpty()) ? prenom : "";

        Calendar calendar = Calendar.getInstance();
        int hour = calendar.get(Calendar.HOUR_OF_DAY);
        String greeting;
        if (hour >= 5 && hour < 12) {
            greeting = getString(R.string.greeting_morning, namePart);
        } else if (hour >= 12 && hour < 18) {
            greeting = getString(R.string.greeting_afternoon, namePart);
        } else {
            greeting = getString(R.string.greeting_evening, namePart);
        }
        tvWelcome.setText(greeting);

        String initials = "";
        if (prenom != null && !prenom.trim().isEmpty()) {
            initials += prenom.trim().substring(0, 1).toUpperCase();
        }
        if (nom != null && !nom.trim().isEmpty()) {
            initials += nom.trim().substring(0, 1).toUpperCase();
        }
        if (initials.isEmpty()) {
            initials = "U";
        }
        if (tvHomeAvatarInitials != null) {
            tvHomeAvatarInitials.setText(initials);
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

            // Weekly productivity data (last 7 days)
            List<Integer> weeklyCounts = new ArrayList<>();
            List<String> dayLabels = new ArrayList<>();
            SimpleDateFormat sdfDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            SimpleDateFormat sdfDay = new SimpleDateFormat("E", Locale.getDefault());

            Calendar cal = Calendar.getInstance();
            for (int i = 6; i >= 0; i--) {
                Calendar c = (Calendar) cal.clone();
                c.add(Calendar.DAY_OF_YEAR, -i);
                String dateStr = sdfDate.format(c.getTime());
                String dayStr = sdfDay.format(c.getTime());

                int count = databaseHelper.getCompletedTaskCountForDate(userId, dateStr);
                weeklyCounts.add(count);
                dayLabels.add(dayStr);
            }

            // Priority distribution for unfinished tasks
            int highPriority = databaseHelper.getTaskCountByPriorityAndUser(userId, "HIGH", true);
            int medPriority = databaseHelper.getTaskCountByPriorityAndUser(userId, "MEDIUM", true);
            int lowPriority = databaseHelper.getTaskCountByPriorityAndUser(userId, "LOW", true);

            mainHandler.post(() -> {
                if (tvStatTotal != null) tvStatTotal.setText(String.valueOf(total));
                if (tvStatTodo != null) tvStatTodo.setText(String.valueOf(todo));
                if (tvStatInProgress != null) tvStatInProgress.setText(String.valueOf(inProgress));
                if (tvStatCompleted != null) tvStatCompleted.setText(String.valueOf(completed));
                if (tvStatOverdue != null) tvStatOverdue.setText(String.valueOf(overdue));

                if (chartTaskProgress != null) {
                    chartTaskProgress.setData(completed, inProgress, todo);
                }
                if (chartWeeklyProductivity != null) {
                    chartWeeklyProductivity.setData(weeklyCounts, dayLabels);
                }
                if (chartTaskPriorities != null) {
                    chartTaskPriorities.setData(highPriority, medPriority, lowPriority);
                }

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

    private void showLogoutConfirmationDialog() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.logout_confirm_title)
                .setMessage(R.string.logout_confirm_message)
                .setPositiveButton(R.string.logout_button, (dialog, which) -> {
                    sessionManager.logoutUser();
                    Intent intent = new Intent(HomeActivity.this, LoginActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                })
                .setNegativeButton(R.string.cancel, (dialog, which) -> dialog.dismiss())
                .show();
    }
}
