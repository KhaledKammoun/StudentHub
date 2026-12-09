package com.example.gestioncomptes;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;

import android.content.DialogInterface;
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
    private ActivityResultLauncher<Intent> editTaskLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_task_details);
        WindowInsetsHelper.apply(this);

        userId = SessionManager.getUserId(this);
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

        dbHelper = DatabaseHelper.getInstance(this);
        editTaskLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    Intent data = result.getData();
                    if (result.getResultCode() == RESULT_OK
                            && data != null
                            && FeedbackHelper.UNDO_TASK_ARCHIVE.equals(
                            data.getStringExtra(FeedbackHelper.EXTRA_UNDO_TYPE))) {
                        setResult(RESULT_OK, data);
                        finish();
                    } else {
                        FeedbackHelper.showResult(
                                this, result.getResultCode(), data, dbHelper, userId,
                                this::afficherTache
                        );
                    }
                }
        );
        tvTitle = findViewById(R.id.tvTaskDetailTitle);
        tvCourse = findViewById(R.id.tvTaskDetailCourse);
        tvDueDate = findViewById(R.id.tvTaskDetailDueDate);
        tvPriority = findViewById(R.id.tvTaskDetailPriority);
        tvStatus = findViewById(R.id.tvTaskDetailStatus);
        tvDescription = findViewById(R.id.tvTaskDetailDescription);

        TopBarHelper.setupDetail(
                this,
                getString(R.string.titre_details_tache),
                v -> modifier(),
                v -> confirmerSuppression()
        );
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
        findViewById(R.id.btnTopBarEdit).setContentDescription(
                getString(R.string.task_edit_accessibility, task.getTitle())
        );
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
        tvPriority.setText(priorityLabels[TaskUiUtils.priorityPosition(task.getPriority())]);
        String[] statusLabels = getResources().getStringArray(R.array.task_status_labels);
        tvStatus.setText(statusLabels[TaskUiUtils.statusPosition(task.getStatus())]);

        String description = task.getDescription();
        boolean hasDescription = description != null && !description.trim().isEmpty();
        tvDescription.setText(hasDescription
                ? description
                : getString(R.string.task_description_not_set));
        tvDescription.setTextColor(hasDescription
                ? getColor(R.color.text_primary)
                : getColor(R.color.text_secondary));
    }

    private void modifier() {
        Intent intent = new Intent(this, AddTaskActivity.class);
        intent.putExtra("taskId", taskId);
        editTaskLauncher.launch(intent);
    }

    private void confirmerSuppression() {
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(R.string.confirm_archiver_tache_titre)
                .setMessage(R.string.confirm_archiver_tache_msg)
                .setNegativeButton(R.string.btn_annuler, null)
                .setPositiveButton(R.string.btn_archiver, (alert, which) -> archiver())
                .create();
        dialog.setOnShowListener(ignored ->
                dialog.getButton(DialogInterface.BUTTON_POSITIVE).setTextColor(getColor(R.color.primary)));
        dialog.show();
    }

    private void archiver() {
        if (!dbHelper.archiverTache(taskId, userId)) {
            FeedbackHelper.show(this, getString(R.string.err_tache_enregistrement));
            return;
        }

        Intent result = new Intent()
                .putExtra(FeedbackHelper.EXTRA_MESSAGE, getString(R.string.msg_tache_archivee))
                .putExtra(FeedbackHelper.EXTRA_UNDO_TYPE, FeedbackHelper.UNDO_TASK_ARCHIVE)
                .putExtra(FeedbackHelper.EXTRA_ITEM_ID, taskId);
        setResult(RESULT_OK, result);
        finish();
    }
}
