package com.example.studenthub;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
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
import com.google.android.material.textfield.TextInputEditText;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class TasksActivity extends AppCompatActivity {

    private DatabaseHelper databaseHelper;
    private SessionManager sessionManager;
    private RecyclerView recyclerViewTasks;
    private LinearLayout layoutEmptyState;
    private TextInputEditText etSearchTasks;
    private Spinner spinnerFilter, spinnerSort;
    private DrawerLayout drawerLayout;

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

        if (!sessionManager.isLoggedIn()) {
            Intent intent = new Intent(TasksActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
            return;
        }

        setContentView(R.layout.activity_tasks);

        ImageView btnMenu = findViewById(R.id.btnMenu);
        recyclerViewTasks = findViewById(R.id.recyclerViewTasks);
        layoutEmptyState = findViewById(R.id.layoutEmptyState);
        MaterialButton btnAddTask = findViewById(R.id.btnAddTask);
        MaterialButton btnAddFirstTask = findViewById(R.id.btnAddFirstTask);
        etSearchTasks = findViewById(R.id.etSearchTasks);
        spinnerFilter = findViewById(R.id.spinnerFilter);
        spinnerSort = findViewById(R.id.spinnerSort);
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottomNavigationView);

        drawerLayout = findViewById(R.id.drawerLayout);
        NavigationView navigationView = findViewById(R.id.navigationView);

        recyclerViewTasks.setLayoutManager(new LinearLayoutManager(this));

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

        navigationView.setCheckedItem(R.id.nav_drawer_tasks);
        navigationView.setNavigationItemSelectedListener(item -> {
            drawerLayout.closeDrawer(GravityCompat.START);
            int id = item.getItemId();
            if (id == R.id.nav_drawer_home) {
                navigateToHome();
                return true;
            } else if (id == R.id.nav_drawer_subjects) {
                Intent intent = new Intent(TasksActivity.this, SubjectsActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
                finish();
                return true;
            } else if (id == R.id.nav_drawer_tasks) {
                return true;
            } else if (id == R.id.nav_drawer_profile) {
                Intent intent = new Intent(TasksActivity.this, ProfileActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
                finish();
                return true;
            } else if (id == R.id.nav_drawer_users) {
                startActivity(new Intent(TasksActivity.this, UserListActivity.class));
                return true;
            } else if (id == R.id.nav_drawer_security) {
                startActivity(new Intent(TasksActivity.this, SecurityActivity.class));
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

    private void setupSpinners() {
        String[] filters = {
                getString(R.string.filter_all),
                getString(R.string.status_todo),
                getString(R.string.status_in_progress),
                getString(R.string.status_completed),
                getString(R.string.priority_high),
                getString(R.string.stats_overdue)
        };
        ArrayAdapter<String> filterAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, filters);
        filterAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerFilter.setAdapter(filterAdapter);
        spinnerFilter.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                switch (position) {
                    case 1: currentFilter = "TODO"; break;
                    case 2: currentFilter = "IN_PROGRESS"; break;
                    case 3: currentFilter = "COMPLETED"; break;
                    case 4: currentFilter = "HIGH"; break;
                    case 5: currentFilter = "OVERDUE"; break;
                    case 0:
                    default: currentFilter = "ALL"; break;
                }
                filterAndSortTasks();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        String[] sorts = {
                getString(R.string.sort_due_date),
                getString(R.string.sort_priority),
                getString(R.string.sort_title)
        };
        ArrayAdapter<String> sortAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, sorts);
        sortAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerSort.setAdapter(sortAdapter);
        spinnerSort.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                switch (position) {
                    case 1: currentSort = "PRIORITY"; break;
                    case 2: currentSort = "TITLE"; break;
                    case 0:
                    default: currentSort = "DUE_DATE"; break;
                }
                filterAndSortTasks();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!sessionManager.isLoggedIn()) {
            Intent intent = new Intent(TasksActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
            return;
        }
        loadTasks();
    }

    private void loadTasks() {
        int userId = sessionManager.getUserId();
        allTasks = databaseHelper.getTasksByUser(userId);
        filterAndSortTasks();
    }

    private void filterAndSortTasks() {
        int userId = sessionManager.getUserId();
        filteredTasks = new ArrayList<>();
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

        for (Task task : allTasks) {
            // Search query match
            boolean matchesSearch = searchQuery.isEmpty() ||
                    task.getTitle().toLowerCase(Locale.getDefault()).contains(searchQuery.toLowerCase(Locale.getDefault())) ||
                    (task.getDescription() != null && task.getDescription().toLowerCase(Locale.getDefault()).contains(searchQuery.toLowerCase(Locale.getDefault())));

            if (!matchesSearch) continue;

            // Filter match
            boolean matchesFilter = true;
            String internalStatus = TaskUtils.getInternalStatus(task.getStatus(), this);
            String internalPriority = TaskUtils.getInternalPriority(task.getPriority(), this);

            if ("TODO".equals(currentFilter)) {
                matchesFilter = "TODO".equals(internalStatus);
            } else if ("IN_PROGRESS".equals(currentFilter)) {
                matchesFilter = "IN_PROGRESS".equals(internalStatus);
            } else if ("COMPLETED".equals(currentFilter)) {
                matchesFilter = "COMPLETED".equals(internalStatus);
            } else if ("HIGH".equals(currentFilter)) {
                matchesFilter = "HIGH".equals(internalPriority);
            } else if ("OVERDUE".equals(currentFilter)) {
                boolean isOverdue = task.getDueDate() != null && !task.getDueDate().isEmpty() &&
                        task.getDueDate().compareTo(today) < 0 && !"COMPLETED".equals(internalStatus);
                matchesFilter = isOverdue;
            }

            if (matchesFilter) {
                filteredTasks.add(task);
            }
        }

        // Sorting
        Collections.sort(filteredTasks, new Comparator<Task>() {
            @Override
            public int compare(Task t1, Task t2) {
                if ("PRIORITY".equals(currentSort)) {
                    int p1 = getPriorityWeight(t1.getPriority());
                    int p2 = getPriorityWeight(t2.getPriority());
                    return Integer.compare(p2, p1); // High priority first
                } else if ("TITLE".equals(currentSort)) {
                    return t1.getTitle().compareToIgnoreCase(t2.getTitle());
                } else {
                    // Due Date
                    String d1 = t1.getDueDate() != null ? t1.getDueDate() : "9999-12-31";
                    String d2 = t2.getDueDate() != null ? t2.getDueDate() : "9999-12-31";
                    return d1.compareTo(d2);
                }
            }
        });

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
        String internal = TaskUtils.getInternalPriority(priority, this);
        if ("HIGH".equals(internal)) return 3;
        if ("MEDIUM".equals(internal)) return 2;
        return 1;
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

    private void showLogoutConfirmationDialog() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.logout_confirm_title)
                .setMessage(R.string.logout_confirm_message)
                .setPositiveButton(R.string.logout_button, (dialog, which) -> {
                    sessionManager.logoutUser();
                    Intent intent = new Intent(TasksActivity.this, LoginActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                })
                .setNegativeButton(R.string.cancel, (dialog, which) -> dialog.dismiss())
                .show();
    }
}
