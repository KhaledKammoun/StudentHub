package com.example.gestioncomptes;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.snackbar.Snackbar;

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
    private TextView tvTimerElapsed;
    private TextView tvTimerTotal;
    private MaterialButton btnTimer;
    private boolean currentTaskCompleted;
    private ActivityResultLauncher<Intent> editTaskLauncher;
    private final Handler timerHandler = new Handler(Looper.getMainLooper());
    private final Runnable timerRefresh = new Runnable() {
        @Override
        public void run() {
            if (dbHelper != null && !isFinishing() && !isDestroyed()) {
                refreshTimer();
                timerHandler.postDelayed(this, 1000L);
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!SessionManager.requireValidSession(this)) {
            return;
        }
        setContentView(R.layout.activity_task_details);
        WindowInsetsHelper.apply(this);

        userId = SessionManager.getUserId(this);
        taskId = getIntent().getIntExtra("taskId", -1);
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
        tvTimerElapsed = findViewById(R.id.tvTaskTimerElapsed);
        tvTimerTotal = findViewById(R.id.tvTaskTimerTotal);
        btnTimer = findViewById(R.id.btnTaskTimerControl);
        btnTimer.setOnClickListener(v -> toggleTimer());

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
            timerHandler.removeCallbacks(timerRefresh);
            timerHandler.post(timerRefresh);
        }
    }

    @Override
    protected void onPause() {
        timerHandler.removeCallbacks(timerRefresh);
        super.onPause();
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
        currentTaskCompleted = Task.STATUS_COMPLETED.equals(task.getStatus());

        String description = task.getDescription();
        boolean hasDescription = description != null && !description.trim().isEmpty();
        tvDescription.setText(hasDescription
                ? description
                : getString(R.string.task_description_not_set));
        tvDescription.setTextColor(hasDescription
                ? getColor(R.color.text_primary)
                : getColor(R.color.text_secondary));
        refreshTimer();
    }

    private void refreshTimer() {
        TaskTimerState timerState = dbHelper.getTaskTimerState(
                taskId, userId, System.currentTimeMillis());
        long elapsed = timerState.getElapsedMillis(System.currentTimeMillis());
        String formatted = TaskTimerCalculator.formatDuration(elapsed);
        tvTimerElapsed.setText(formatted);
        tvTimerElapsed.setContentDescription(
                getString(R.string.task_timer_elapsed_accessibility, formatted));
        tvTimerTotal.setText(getString(R.string.task_timer_total, formatted));
        btnTimer.setVisibility(currentTaskCompleted
                ? android.view.View.GONE
                : android.view.View.VISIBLE);
        btnTimer.setText(timerState.isRunning()
                ? R.string.task_timer_pause
                : R.string.task_timer_start);
        btnTimer.setContentDescription(getString(timerState.isRunning()
                ? R.string.task_timer_pause_accessibility
                : R.string.task_timer_start_accessibility, tvTitle.getText()));
    }

    private void toggleTimer() {
        TaskTimerState state = dbHelper.getTaskTimerState(
                taskId, userId, System.currentTimeMillis());
        if (state.isRunning()) {
            if (!dbHelper.pauseTaskTimer(taskId, userId, System.currentTimeMillis())) {
                FeedbackHelper.show(this, getString(R.string.err_tache_enregistrement));
            }
        } else {
            RunningTaskInfo previousRunning = dbHelper.getRunningTaskInfo(userId);
            DatabaseHelper.TimerStartResult result = dbHelper.startTaskTimer(
                    taskId, userId, System.currentTimeMillis());
            if (result == DatabaseHelper.TimerStartResult.FAILED) {
                FeedbackHelper.show(this, getString(R.string.err_tache_enregistrement));
            } else if (result == DatabaseHelper.TimerStartResult.PAUSED_PREVIOUS
                    && previousRunning != null) {
                Snackbar.make(
                        findViewById(android.R.id.content),
                        getString(
                                R.string.task_timer_paused_previous,
                                previousRunning.getTask().getTitle()),
                        Snackbar.LENGTH_LONG
                ).show();
            }
        }
        afficherTache();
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
