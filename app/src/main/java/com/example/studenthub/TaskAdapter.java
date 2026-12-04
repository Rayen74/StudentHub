package com.example.studenthub;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {

    public interface OnTaskActionListener {
        void onView(Task task);
        void onEdit(Task task);
        void onDelete(Task task);
    }

    private final List<Task> taskList;
    private final OnTaskActionListener listener;
    private final DatabaseHelper databaseHelper;
    private final int userId;

    public TaskAdapter(List<Task> taskList, OnTaskActionListener listener, DatabaseHelper databaseHelper, int userId) {
        this.taskList = taskList;
        this.listener = listener;
        this.databaseHelper = databaseHelper;
        this.userId = userId;
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_task, parent, false);
        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        Task task = taskList.get(position);
        holder.tvTaskTitle.setText(task.getTitle());

        Subject subject = databaseHelper.getSubjectByIdAndUser(task.getSubjectId(), userId);
        if (subject != null) {
            holder.tvTaskSubject.setText(subject.getName() + " (" + subject.getCode() + ")");
        } else {
            holder.tvTaskSubject.setText(holder.itemView.getContext().getString(R.string.subject_not_found));
        }

        String dueDate = task.getDueDate();
        if (dueDate != null && !dueDate.trim().isEmpty()) {
            holder.tvTaskDueDate.setText(holder.itemView.getContext().getString(R.string.task_due_date) + ": " + dueDate);
            holder.tvTaskDueDate.setVisibility(View.VISIBLE);
        } else {
            holder.tvTaskDueDate.setVisibility(View.GONE);
        }

        String priority = task.getPriority();
        if (priority != null && !priority.trim().isEmpty()) {
            holder.tvTaskPriority.setText(holder.itemView.getContext().getString(R.string.task_priority) + ": " + priority);
            holder.tvTaskPriority.setVisibility(View.VISIBLE);
        } else {
            holder.tvTaskPriority.setVisibility(View.GONE);
        }

        String status = task.getStatus();
        if (status != null && !status.trim().isEmpty()) {
            holder.tvTaskStatus.setText(holder.itemView.getContext().getString(R.string.task_status) + ": " + status);
            holder.tvTaskStatus.setVisibility(View.VISIBLE);
        } else {
            holder.tvTaskStatus.setVisibility(View.GONE);
        }

        holder.btnViewTask.setOnClickListener(v -> {
            if (listener != null) {
                listener.onView(task);
            }
        });

        holder.btnEditTask.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEdit(task);
            }
        });

        holder.btnDeleteTask.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDelete(task);
            }
        });
    }

    @Override
    public int getItemCount() {
        return taskList.size();
    }

    public static class TaskViewHolder extends RecyclerView.ViewHolder {
        TextView tvTaskTitle, tvTaskSubject, tvTaskDueDate, tvTaskPriority, tvTaskStatus;
        ImageButton btnViewTask, btnEditTask, btnDeleteTask;

        public TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTaskTitle = itemView.findViewById(R.id.tvTaskTitle);
            tvTaskSubject = itemView.findViewById(R.id.tvTaskSubject);
            tvTaskDueDate = itemView.findViewById(R.id.tvTaskDueDate);
            tvTaskPriority = itemView.findViewById(R.id.tvTaskPriority);
            tvTaskStatus = itemView.findViewById(R.id.tvTaskStatus);
            btnViewTask = itemView.findViewById(R.id.btnViewTask);
            btnEditTask = itemView.findViewById(R.id.btnEditTask);
            btnDeleteTask = itemView.findViewById(R.id.btnDeleteTask);
        }
    }
}
