package com.example.gestioncomptes;

import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class ArchivedTaskAdapter extends ListAdapter<Task, ArchivedTaskAdapter.ViewHolder> {

    public interface OnArchivedTaskActionListener {
        void onRestaurer(Task task);
        void onSupprimerDefinitivement(Task task);
    }

    private static final DiffUtil.ItemCallback<Task> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<Task>() {
                @Override
                public boolean areItemsTheSame(@NonNull Task oldItem, @NonNull Task newItem) {
                    return oldItem.getId() == newItem.getId();
                }

                @Override
                public boolean areContentsTheSame(@NonNull Task oldItem, @NonNull Task newItem) {
                    return TextUtils.equals(oldItem.getTitle(), newItem.getTitle())
                            && TextUtils.equals(oldItem.getDueDate(), newItem.getDueDate())
                            && oldItem.getSubjectId() == newItem.getSubjectId();
                }
            };

    private final OnArchivedTaskActionListener listener;
    private Map<Integer, String> subjectNames = new HashMap<>();

    public ArchivedTaskAdapter(OnArchivedTaskActionListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    public void setSubjectNames(Map<Integer, String> subjectNames) {
        this.subjectNames = new HashMap<>(subjectNames);
        notifyItemRangeChanged(0, getItemCount());
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_archived_task, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(getItem(position), subjectNames, listener);
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvTitle;
        private final TextView tvCourse;
        private final TextView tvDueDate;
        private final ImageButton btnRestaurer;
        private final ImageButton btnSupprimerDefinitif;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvArchivedTaskTitle);
            tvCourse = itemView.findViewById(R.id.tvArchivedTaskCourse);
            tvDueDate = itemView.findViewById(R.id.tvArchivedTaskDueDate);
            btnRestaurer = itemView.findViewById(R.id.btnRestaurerTask);
            btnSupprimerDefinitif = itemView.findViewById(R.id.btnSupprimerDefinitifTask);
        }

        void bind(Task task, Map<Integer, String> subjectNames, OnArchivedTaskActionListener listener) {
            android.content.Context context = itemView.getContext();
            tvTitle.setText(task.getTitle());

            String subjectName = subjectNames.get(task.getSubjectId());
            tvCourse.setText(subjectName == null
                    ? context.getString(R.string.task_course_missing)
                    : context.getString(R.string.task_course_summary, subjectName));

            String dueDate = TaskDateUtils.toDisplayDate(task.getDueDate(), Locale.getDefault());
            tvDueDate.setText(dueDate.isEmpty()
                    ? context.getString(R.string.task_due_date_missing)
                    : context.getString(R.string.task_due_date_summary, dueDate));

            btnRestaurer.setOnClickListener(v -> listener.onRestaurer(task));
            btnSupprimerDefinitif.setOnClickListener(v -> listener.onSupprimerDefinitivement(task));
        }
    }
}
