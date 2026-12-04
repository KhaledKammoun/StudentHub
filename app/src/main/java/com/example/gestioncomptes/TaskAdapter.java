package com.example.gestioncomptes;

import android.content.res.ColorStateList;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class TaskAdapter extends ListAdapter<Task, TaskAdapter.TaskViewHolder> {

    public interface OnTaskClickListener {
        void onTaskClick(Task task);
    }

    public interface OnTaskStatusClickListener {
        void onTaskStatusClick(Task task);
    }

    private static final DiffUtil.ItemCallback<Task> TASK_DIFF_CALLBACK =
            new DiffUtil.ItemCallback<Task>() {
                @Override
                public boolean areItemsTheSame(@NonNull Task oldItem, @NonNull Task newItem) {
                    return oldItem.getId() == newItem.getId()
                            && oldItem.getUserId() == newItem.getUserId();
                }

                @Override
                public boolean areContentsTheSame(@NonNull Task oldItem, @NonNull Task newItem) {
                    return TextUtils.equals(oldItem.getTitle(), newItem.getTitle())
                            && TextUtils.equals(oldItem.getDescription(), newItem.getDescription())
                            && TextUtils.equals(oldItem.getDueDate(), newItem.getDueDate())
                            && TextUtils.equals(oldItem.getPriority(), newItem.getPriority())
                            && TextUtils.equals(oldItem.getStatus(), newItem.getStatus())
                            && oldItem.getSubjectId() == newItem.getSubjectId();
                }
            };

    private final OnTaskClickListener taskClickListener;
    private final OnTaskStatusClickListener statusClickListener;
    private Map<Integer, String> subjectNames = new HashMap<>();

    public TaskAdapter(
            OnTaskClickListener taskClickListener,
            OnTaskStatusClickListener statusClickListener
    ) {
        super(TASK_DIFF_CALLBACK);
        this.taskClickListener = taskClickListener;
        this.statusClickListener = statusClickListener;
    }

    public void setSubjectNames(Map<Integer, String> subjectNames) {
        this.subjectNames = new HashMap<>(subjectNames);
        notifyItemRangeChanged(0, getItemCount());
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_task, parent, false);
        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        holder.bind(getItem(position), subjectNames, taskClickListener, statusClickListener);
    }

    static class TaskViewHolder extends RecyclerView.ViewHolder {

        private final TextView tvTitle;
        private final TextView tvCourse;
        private final TextView tvDueDate;
        private final TextView tvPriority;
        private final TextView tvStatus;
        private final TextView tvDescription;

        TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTaskTitle);
            tvCourse = itemView.findViewById(R.id.tvTaskCourse);
            tvDueDate = itemView.findViewById(R.id.tvTaskDueDate);
            tvPriority = itemView.findViewById(R.id.tvTaskPriority);
            tvStatus = itemView.findViewById(R.id.tvTaskStatus);
            tvDescription = itemView.findViewById(R.id.tvTaskDescription);
        }

        void bind(
                Task task,
                Map<Integer, String> subjectNames,
                OnTaskClickListener taskClickListener,
                OnTaskStatusClickListener statusClickListener
        ) {
            android.content.Context context = itemView.getContext();
            tvTitle.setText(task.getTitle());

            String subjectName = subjectNames.get(task.getSubjectId());
            tvCourse.setText(subjectName == null
                    ? context.getString(R.string.task_course_missing)
                    : context.getString(R.string.task_course_summary, subjectName));

            String dueDate = TaskDateUtils.toDisplayDate(
                    task.getDueDate(),
                    Locale.getDefault()
            );
            if (dueDate.isEmpty()) {
                tvDueDate.setText(R.string.task_due_date_missing);
                tvDueDate.setTextColor(context.getColor(R.color.text_secondary));
            } else if (Task.STATUS_COMPLETED.equals(task.getStatus())) {
                tvDueDate.setText(context.getString(R.string.task_due_date_summary, dueDate));
                tvDueDate.setTextColor(context.getColor(R.color.text_secondary));
            } else if (TaskDateUtils.isBeforeToday(task.getDueDate())) {
                tvDueDate.setText(context.getString(R.string.task_overdue_due_date, dueDate));
                tvDueDate.setTextColor(context.getColor(R.color.danger));
            } else {
                tvDueDate.setText(context.getString(R.string.task_due_date_summary, dueDate));
                tvDueDate.setTextColor(context.getColor(R.color.text_secondary));
            }

            String[] priorityLabels = context.getResources()
                    .getStringArray(R.array.task_priority_labels);
            int priorityPosition = positionPriorite(task.getPriority());
            tvPriority.setText(priorityLabels[priorityPosition]);
            int priorityTextColor = priorityPosition == 2
                    ? R.color.danger
                    : priorityPosition == 1
                    ? R.color.deadline_accent
                    : R.color.text_secondary;
            tvPriority.setTextColor(context.getColor(priorityTextColor));
            tvPriority.setBackgroundTintList(ColorStateList.valueOf(
                    context.getColor(priorityPosition == 2
                            ? R.color.danger_surface
                            : priorityPosition == 1
                            ? R.color.deadline_panel
                            : R.color.surface_subtle)
            ));

            String[] statusLabels = context.getResources()
                    .getStringArray(R.array.task_status_labels);
            int statusPosition = positionStatut(task.getStatus());
            tvStatus.setText(statusLabels[statusPosition]);
            tvStatus.setTextColor(context.getColor(statusPosition == 2
                    ? R.color.success
                    : statusPosition == 1
                    ? R.color.primary
                    : R.color.text_secondary));
            tvStatus.setBackgroundTintList(ColorStateList.valueOf(
                    context.getColor(statusPosition == 2
                            ? R.color.task_status_completed_bg
                            : statusPosition == 1
                            ? R.color.task_status_progress_bg
                            : R.color.task_status_todo_bg)
            ));
            tvStatus.setContentDescription(context.getString(
                    R.string.task_status_accessibility, statusLabels[statusPosition]));

            String description = task.getDescription();
            boolean hasDescription = description != null && !description.trim().isEmpty();
            tvDescription.setVisibility(hasDescription ? View.VISIBLE : View.GONE);
            if (hasDescription) {
                tvDescription.setText(description);
            }

            itemView.setContentDescription(context.getString(
                    R.string.task_item_accessibility, task.getTitle()));
            itemView.setOnClickListener(v -> taskClickListener.onTaskClick(task));
            tvStatus.setOnClickListener(v -> statusClickListener.onTaskStatusClick(task));
        }

        private int positionPriorite(String priority) {
            if (Task.PRIORITY_LOW.equals(priority)) {
                return 0;
            }
            if (Task.PRIORITY_HIGH.equals(priority)) {
                return 2;
            }
            return 1;
        }

        private int positionStatut(String status) {
            if (Task.STATUS_IN_PROGRESS.equals(status)) {
                return 1;
            }
            if (Task.STATUS_COMPLETED.equals(status)) {
                return 2;
            }
            return 0;
        }
    }
}

