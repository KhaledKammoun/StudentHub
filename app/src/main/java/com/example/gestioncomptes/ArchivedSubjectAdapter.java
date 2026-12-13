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

public class ArchivedSubjectAdapter extends ListAdapter<Subject, ArchivedSubjectAdapter.ViewHolder> {

    public interface OnArchivedSubjectActionListener {
        void onRestaurer(Subject subject);
        void onSupprimerDefinitivement(Subject subject);
    }

    private static final DiffUtil.ItemCallback<Subject> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<Subject>() {
                @Override
                public boolean areItemsTheSame(@NonNull Subject oldItem, @NonNull Subject newItem) {
                    return oldItem.getId() == newItem.getId();
                }

                @Override
                public boolean areContentsTheSame(@NonNull Subject oldItem, @NonNull Subject newItem) {
                    return TextUtils.equals(oldItem.getName(), newItem.getName())
                            && TextUtils.equals(oldItem.getCode(), newItem.getCode())
                            && TextUtils.equals(oldItem.getTeacher(), newItem.getTeacher());
                }
            };

    private final OnArchivedSubjectActionListener listener;

    public ArchivedSubjectAdapter(OnArchivedSubjectActionListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_archived_subject, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Subject subject = getItem(position);
        holder.bind(subject, listener);
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvName;
        private final TextView tvCode;
        private final TextView tvTeacher;
        private final ImageButton btnRestaurer;
        private final ImageButton btnSupprimerDefinitif;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvArchivedSubjectName);
            tvCode = itemView.findViewById(R.id.tvArchivedSubjectCode);
            tvTeacher = itemView.findViewById(R.id.tvArchivedSubjectTeacher);
            btnRestaurer = itemView.findViewById(R.id.btnRestaurerSubject);
            btnSupprimerDefinitif = itemView.findViewById(R.id.btnSupprimerDefinitifSubject);
        }

        void bind(Subject subject, OnArchivedSubjectActionListener listener) {
            tvName.setText(subject.getName());
            tvCode.setText(itemView.getContext().getString(
                    R.string.google_classroom_code_compact, subject.getCode()));
            String teacher = subject.getTeacher();
            tvTeacher.setText(teacher == null || teacher.trim().isEmpty()
                    ? itemView.getContext().getString(R.string.teacher_not_set)
                    : teacher);

            btnRestaurer.setOnClickListener(v -> listener.onRestaurer(subject));
            btnSupprimerDefinitif.setOnClickListener(v -> listener.onSupprimerDefinitivement(subject));
        }
    }
}
