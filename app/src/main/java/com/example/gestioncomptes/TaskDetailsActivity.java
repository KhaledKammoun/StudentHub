package com.example.gestioncomptes;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Locale;

public class TaskDetailsActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private int userId;
    private int taskId;
    private TextView tvTitle;
    private TextView tvCourse;
    private TextView tvDueDate;
    private TextView tvPriority;
    private TextView tvStatus;
    private TextView tvDescription;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_task_details);
        WindowInsetsHelper.apply(this);

        userId = getIntent().getIntExtra("userId", -1);
        taskId = getIntent().getIntExtra("taskId", -1);
        if (userId <= 0) {
            Toast.makeText(this, R.string.err_session_utilisateur, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        if (taskId <= 0) {
            Toast.makeText(this, R.string.err_tache_introuvable, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        dbHelper = new DatabaseHelper(this);
        tvTitle = findViewById(R.id.tvTaskDetailTitle);
        tvCourse = findViewById(R.id.tvTaskDetailCourse);
        tvDueDate = findViewById(R.id.tvTaskDetailDueDate);
        tvPriority = findViewById(R.id.tvTaskDetailPriority);
        tvStatus = findViewById(R.id.tvTaskDetailStatus);
        tvDescription = findViewById(R.id.tvTaskDetailDescription);

        findViewById(R.id.btnRetourDetailsTache).setOnClickListener(v -> finish());
        findViewById(R.id.btnModifierTacheDetails).setOnClickListener(v -> modifier());
        findViewById(R.id.btnSupprimerTacheDetails).setOnClickListener(v -> confirmerSuppression());
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (dbHelper != null) {
            afficherTache();
        }
    }

    private void afficherTache() {
        Task task = dbHelper.getTacheParId(taskId, userId);
        if (task == null) {
            Toast.makeText(this, R.string.err_tache_introuvable, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        tvTitle.setText(task.getTitle());
        Subject subject = task.getSubjectId() > 0
                ? dbHelper.getMatiereParId(task.getSubjectId(), userId)
                : null;
        tvCourse.setText(subject == null
                ? getString(R.string.task_course_missing)
                : subject.getName());

        String dueDate = TaskDateUtils.toDisplayDate(task.getDueDate(), Locale.getDefault());
        if (dueDate.isEmpty()) {
            tvDueDate.setText(R.string.task_due_date_missing);
            tvDueDate.setTextColor(getColor(R.color.text_secondary));
        } else if (!Task.STATUS_COMPLETED.equals(task.getStatus())
                && TaskDateUtils.isBeforeToday(task.getDueDate())) {
            tvDueDate.setText(getString(R.string.task_overdue_due_date, dueDate));
            tvDueDate.setTextColor(getColor(R.color.danger));
        } else {
            tvDueDate.setText(dueDate);
            tvDueDate.setTextColor(getColor(R.color.text_primary));
        }

        String[] priorityLabels = getResources().getStringArray(R.array.task_priority_labels);
        tvPriority.setText(priorityLabels[positionPriorite(task.getPriority())]);
        String[] statusLabels = getResources().getStringArray(R.array.task_status_labels);
        tvStatus.setText(statusLabels[positionStatut(task.getStatus())]);

        String description = task.getDescription();
        boolean hasDescription = description != null && !description.trim().isEmpty();
        tvDescription.setText(hasDescription
                ? description
                : getString(R.string.task_description_not_set));
        tvDescription.setTextColor(hasDescription
                ? getColor(R.color.text_primary)
                : getColor(R.color.text_secondary));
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

    private void modifier() {
        Intent intent = new Intent(this, AddTaskActivity.class);
        intent.putExtra("userId", userId);
        intent.putExtra("taskId", taskId);
        startActivity(intent);
    }

    private void confirmerSuppression() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.confirm_supprimer_tache_titre)
                .setMessage(R.string.confirm_supprimer_tache_msg)
                .setNegativeButton(R.string.btn_annuler, null)
                .setPositiveButton(R.string.btn_supprimer, (dialog, which) -> supprimer())
                .show();
    }

    private void supprimer() {
        if (!dbHelper.supprimerTache(taskId, userId)) {
            Toast.makeText(this, R.string.err_tache_enregistrement, Toast.LENGTH_SHORT).show();
            return;
        }

        Toast.makeText(this, R.string.msg_tache_supprimee, Toast.LENGTH_SHORT).show();
        finish();
    }
}
