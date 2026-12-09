package com.example.gestioncomptes;

import android.content.res.ColorStateList;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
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

    public interface OnTaskCompletionListener {
        void onTaskCompletionClick(Task task);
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
    private final OnTaskCompletionListener completionListener;
    private Map<Integer, String> subjectNames = new HashMap<>();
    private Map<Integer, Integer> subjectColorIndexes = new HashMap<>();

    public TaskAdapter(
            OnTaskClickListener taskClickListener,
            OnTaskStatusClickListener statusClickListener
    ) {
        this(taskClickListener, statusClickListener, task -> { });
    }

    public TaskAdapter(
            OnTaskClickListener taskClickListener,
            OnTaskStatusClickListener statusClickListener,
            OnTaskCompletionListener completionListener
    ) {
        super(TASK_DIFF_CALLBACK);
        this.taskClickListener = taskClickListener;
        this.statusClickListener = statusClickListener;
        this.completionListener = completionListener;
    }

    public void setSubjectNames(Map<Integer, String> subjectNames) {
        this.subjectNames = new HashMap<>(subjectNames);
        notifyItemRangeChanged(0, getItemCount());
    }

    public void setSubjectColorIndexes(Map<Integer, Integer> colorIndexes) {
        subjectColorIndexes = new HashMap<>(colorIndexes);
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
        holder.bind(
                getItem(position),
                subjectNames,
                subjectColorIndexes,
                taskClickListener,
                statusClickListener,
                completionListener
        );
    }

    static class TaskViewHolder extends RecyclerView.ViewHolder {

        private final TextView tvTitle;
        private final TextView tvCourse;
        private final TextView tvDueDate;
        private final TextView tvStatus;
        private final TextView tvDescription;
        private final CheckBox checkCompleted;
        private final View priorityDot;

        TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTaskTitle);
            tvCourse = itemView.findViewById(R.id.tvTaskCourse);
            tvDueDate = itemView.findViewById(R.id.tvTaskDueDate);
            tvStatus = itemView.findViewById(R.id.tvTaskStatus);
            tvDescription = itemView.findViewById(R.id.tvTaskDescription);
            checkCompleted = itemView.findViewById(R.id.checkTaskCompleted);
            priorityDot = itemView.findViewById(R.id.tvTaskPriority);
        }

        void bind(
                Task task,
                Map<Integer, String> subjectNames,
                Map<Integer, Integer> subjectColorIndexes,
                OnTaskClickListener taskClickListener,
                OnTaskStatusClickListener statusClickListener,
                OnTaskCompletionListener completionListener
        ) {
            android.content.Context context = itemView.getContext();
            tvTitle.setText(task.getTitle());

            String subjectName = subjectNames.get(task.getSubjectId());
            tvCourse.setText(subjectName == null
                    ? context.getString(R.string.task_course_missing)
                    : subjectName);
            int courseIndex = subjectColorIndexes.containsKey(task.getSubjectId())
                    ? subjectColorIndexes.get(task.getSubjectId())
                    : 0;
            int courseColor = context.getColor(CourseColorUtils.colorResource(courseIndex));
            tvCourse.setTextColor(courseColor);
            tvCourse.setBackgroundTintList(ColorStateList.valueOf(
                    context.getColor(CourseColorUtils.surfaceResource(courseIndex))
            ));

            String dueDate = TaskDateUtils.toDisplayDate(
                    task.getDueDate(),
                    Locale.getDefault()
            );
            if (dueDate.isEmpty()) {
                tvDueDate.setText(R.string.task_due_date_missing);
                tvDueDate.setTextColor(context.getColor(R.color.text_secondary));
            } else if (Task.STATUS_COMPLETED.equals(task.getStatus())) {
                tvDueDate.setText(dueDate);
                tvDueDate.setTextColor(context.getColor(R.color.text_secondary));
            } else if (TaskDateUtils.isBeforeToday(task.getDueDate())) {
                tvDueDate.setText(
                        TaskDateUtils.relativeDateLabel(context, task.getDueDate(), dueDate)
                );
                tvDueDate.setTextColor(context.getColor(R.color.danger));
            } else {
                tvDueDate.setText(TaskDateUtils.relativeDateLabel(context, task.getDueDate(), dueDate));
                tvDueDate.setTextColor(context.getColor(R.color.text_secondary));
            }

            int priorityPosition = TaskUiUtils.priorityPosition(task.getPriority());
            int priorityTextColor = priorityPosition == 2
                    ? R.color.danger
                    : priorityPosition == 1
                    ? R.color.warning
                    : R.color.success;
            priorityDot.setBackgroundTintList(ColorStateList.valueOf(context.getColor(priorityTextColor)));
            priorityDot.setContentDescription(context.getString(
                    R.string.task_priority_accessibility,
                    context.getResources().getStringArray(R.array.task_priority_labels)[priorityPosition]
            ));

            String[] statusLabels = context.getResources()
                    .getStringArray(R.array.task_status_labels);
            int statusPosition = TaskUiUtils.statusPosition(task.getStatus());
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
            boolean completed = Task.STATUS_COMPLETED.equals(task.getStatus());
            checkCompleted.setOnCheckedChangeListener(null);
            checkCompleted.setChecked(completed);
            checkCompleted.setContentDescription(context.getString(
                    completed ? R.string.task_mark_incomplete : R.string.task_mark_completed
            ));
            tvTitle.setPaintFlags(completed
                    ? tvTitle.getPaintFlags() | android.graphics.Paint.STRIKE_THRU_TEXT_FLAG
                    : tvTitle.getPaintFlags() & ~android.graphics.Paint.STRIKE_THRU_TEXT_FLAG);
            tvTitle.animate().cancel();
            tvTitle.setAlpha(1f);
            itemView.setAlpha(completed ? 0.72f : 1f);

            itemView.setContentDescription(context.getString(
                    R.string.task_item_accessibility, task.getTitle()));
            itemView.setOnClickListener(v -> taskClickListener.onTaskClick(task));
            tvStatus.setOnClickListener(v -> statusClickListener.onTaskStatusClick(task));
            checkCompleted.setOnCheckedChangeListener((button, checked) -> {
                if (checked != completed) {
                    tvTitle.setPaintFlags(checked
                            ? tvTitle.getPaintFlags() | android.graphics.Paint.STRIKE_THRU_TEXT_FLAG
                            : tvTitle.getPaintFlags()
                            & ~android.graphics.Paint.STRIKE_THRU_TEXT_FLAG);
                    tvTitle.setAlpha(0f);
                    tvTitle.animate().alpha(1f).setDuration(180).start();
                    completionListener.onTaskCompletionClick(task);
                }
            });
        }

    }
}

