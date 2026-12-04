package com.example.studenthub;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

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
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        String internalStatus = TaskUtils.getInternalStatus(task.getStatus(), holder.itemView.getContext());
        boolean isOverdue = dueDate != null && !dueDate.trim().isEmpty() && dueDate.compareTo(today) < 0 && !"COMPLETED".equalsIgnoreCase(internalStatus);

        if (dueDate != null && !dueDate.trim().isEmpty()) {
            if (isOverdue) {
                holder.tvTaskDueDate.setText(holder.itemView.getContext().getString(R.string.task_due_date) + ": " + dueDate + " (" + holder.itemView.getContext().getString(R.string.overdue_label) + ")");
                holder.tvTaskDueDate.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.error));
            } else {
                holder.tvTaskDueDate.setText(holder.itemView.getContext().getString(R.string.task_due_date) + ": " + dueDate);
                holder.tvTaskDueDate.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.text_secondary));
            }
            holder.tvTaskDueDate.setVisibility(View.VISIBLE);
        } else {
            holder.tvTaskDueDate.setVisibility(View.GONE);
        }

        String priority = task.getPriority();
        if (priority != null && !priority.trim().isEmpty()) {
            TaskUtils.stylePriorityBadge(holder.tvTaskPriority, priority, holder.itemView.getContext());
            holder.tvTaskPriority.setVisibility(View.VISIBLE);
        } else {
            holder.tvTaskPriority.setVisibility(View.GONE);
        }

        String status = task.getStatus();
        if (status != null && !status.trim().isEmpty()) {
            TaskUtils.styleStatusBadge(holder.tvTaskStatus, status, holder.itemView.getContext());
            holder.tvTaskStatus.setVisibility(View.VISIBLE);

            // Quick status change for unfinished tasks (immutability enforced if COMPLETED)
            if (!"COMPLETED".equalsIgnoreCase(internalStatus)) {
                holder.tvTaskStatus.setOnClickListener(v -> {
                    String nextStatus = "IN_PROGRESS".equals(internalStatus) ? "COMPLETED" : "IN_PROGRESS";
                    task.setStatus(nextStatus);
                    databaseHelper.updateTask(task, userId);
                    TaskUtils.styleStatusBadge(holder.tvTaskStatus, nextStatus, holder.itemView.getContext());
                    notifyItemChanged(holder.getAdapterPosition());
                });
            } else {
                holder.tvTaskStatus.setOnClickListener(null);
            }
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
