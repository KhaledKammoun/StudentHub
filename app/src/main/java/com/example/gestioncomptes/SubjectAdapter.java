package com.example.gestioncomptes;

import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

public class SubjectAdapter extends ListAdapter<Subject, SubjectAdapter.SubjectViewHolder> {

    public interface OnSubjectClickListener {
        void onSubjectClick(Subject subject);
    }

    private static final DiffUtil.ItemCallback<Subject> SUBJECT_DIFF_CALLBACK =
            new DiffUtil.ItemCallback<Subject>() {
                @Override
                public boolean areItemsTheSame(
                        @NonNull Subject oldItem, @NonNull Subject newItem) {
                    return oldItem.getId() == newItem.getId()
                            && oldItem.getUserId() == newItem.getUserId();
                }

                @Override
                public boolean areContentsTheSame(
                        @NonNull Subject oldItem, @NonNull Subject newItem) {
                    return TextUtils.equals(oldItem.getName(), newItem.getName())
                            && TextUtils.equals(oldItem.getCode(), newItem.getCode())
                            && TextUtils.equals(oldItem.getTeacher(), newItem.getTeacher())
                            && TextUtils.equals(oldItem.getDescription(), newItem.getDescription());
                }
            };

    private final OnSubjectClickListener listener;

    public SubjectAdapter(OnSubjectClickListener listener) {
        super(SUBJECT_DIFF_CALLBACK);
        this.listener = listener;
    }

    @NonNull
    @Override
    public SubjectViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_subject, parent, false);
        return new SubjectViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SubjectViewHolder holder, int position) {
        Subject subject = getItem(position);
        holder.tvName.setText(subject.getName());
        holder.tvCode.setText(subject.getCode());
        String teacher = subject.getTeacher();
        holder.tvTeacher.setText(teacher == null || teacher.trim().isEmpty()
                ? holder.itemView.getContext().getString(R.string.teacher_not_set)
                : teacher);
        holder.itemView.setContentDescription(holder.itemView.getContext().getString(
                R.string.subject_item_accessibility, subject.getName(), subject.getCode()));
        holder.itemView.setOnClickListener(v -> listener.onSubjectClick(subject));
    }

    static class SubjectViewHolder extends RecyclerView.ViewHolder {

        private final TextView tvName;
        private final TextView tvCode;
        private final TextView tvTeacher;

        SubjectViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvSubjectName);
            tvCode = itemView.findViewById(R.id.tvSubjectCode);
            tvTeacher = itemView.findViewById(R.id.tvSubjectTeacher);
        }
    }
}
