package com.example.studenthub;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class HomeActivity extends BaseActivity {

    private DatabaseHelper databaseHelper;
    private TextView tvWelcome;
    private TextView tvStatTotal, tvStatTodo, tvStatInProgress, tvStatCompleted, tvStatOverdue;
    private RecyclerView recyclerViewUpcoming;
    private DonutChartView chartTaskProgress;
    private WeeklyProductivityChartView chartWeeklyProductivity;
    private PriorityDistributionChartView chartTaskPriorities;

    private final ExecutorService executorService = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        databaseHelper = new DatabaseHelper(this);

        setContentView(R.layout.activity_home);

        tvWelcome = findViewById(R.id.tvWelcome);
        tvStatTotal = findViewById(R.id.tvStatTotal);
        tvStatTodo = findViewById(R.id.tvStatTodo);
        tvStatInProgress = findViewById(R.id.tvStatInProgress);
        tvStatCompleted = findViewById(R.id.tvStatCompleted);
        tvStatOverdue = findViewById(R.id.tvStatOverdue);
        recyclerViewUpcoming = findViewById(R.id.recyclerViewUpcoming);
        if (recyclerViewUpcoming != null) {
            recyclerViewUpcoming.setLayoutManager(new LinearLayoutManager(this));
        }

        chartTaskProgress = findViewById(R.id.chartTaskProgress);
        chartWeeklyProductivity = findViewById(R.id.chartWeeklyProductivity);
        chartTaskPriorities = findViewById(R.id.chartTaskPriorities);

        updateUI();
        loadStatistics();
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateUI();
        loadStatistics();
    }

    private void updateUI() {
        if (sessionManager == null) return;
        String prenom = sessionManager.getPrenom();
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
        if (tvWelcome != null) {
            tvWelcome.setText(greeting);
        }
    }

    private void loadStatistics() {
        if (sessionManager == null) return;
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
                if (isFinishing() || isDestroyed()) return;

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

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executorService.shutdown();
    }
}
