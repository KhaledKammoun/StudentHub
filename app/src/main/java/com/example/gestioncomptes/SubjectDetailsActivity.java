package com.example.gestioncomptes;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.card.MaterialCardView;
import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class SubjectDetailsActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private int userId;
    private int subjectId;
    private TextView tvName;
    private TextView tvCode;
    private TextView tvTeacher;
    private TextView tvDescription;
    private MaterialCardView cardSubject;
    private View emptyStateTasks;
    private RecyclerView recyclerSubjectTasks;
    private TaskAdapter taskAdapter;
    private ActivityResultLauncher<Intent> editSubjectLauncher;
    private ActivityResultLauncher<Intent> taskDetailsLauncher;
    private final Handler timerHandler = new Handler(Looper.getMainLooper());
    private final Runnable timerRefresh = new Runnable() {
        @Override
        public void run() {
            if (dbHelper != null && !isFinishing() && !isDestroyed()) {
                refreshTimerDisplays();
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
        setContentView(R.layout.activity_subject_details);
        WindowInsetsHelper.apply(this);

        userId = SessionManager.getUserId(this);
        subjectId = getIntent().getIntExtra("subjectId", -1);
        if (subjectId <= 0) {
            Toast.makeText(this, R.string.err_matiere_introuvable, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        dbHelper = DatabaseHelper.getInstance(this);
        editSubjectLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> FeedbackHelper.showResult(
                        this, result.getResultCode(), result.getData(), dbHelper, userId,
                        this::afficherMatiere
                )
        );
        taskDetailsLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> FeedbackHelper.showResult(
                        this, result.getResultCode(), result.getData(), dbHelper, userId,
                        this::afficherMatiere
                )
        );
        tvName = findViewById(R.id.tvSubjectDetailName);
        tvCode = findViewById(R.id.tvSubjectDetailCode);
        tvTeacher = findViewById(R.id.tvSubjectDetailTeacher);
        tvDescription = findViewById(R.id.tvSubjectDetailDescription);
        cardSubject = findViewById(R.id.cardSubjectDetail);
        emptyStateTasks = findViewById(R.id.emptyStateSubjectTasks);
        recyclerSubjectTasks = findViewById(R.id.recyclerSubjectTasks);
        taskAdapter = new TaskAdapter(
                this::ouvrirTache,
                this::toggleTaskCompletion,
                this::toggleTaskTimer
        );
        recyclerSubjectTasks.setLayoutManager(new LinearLayoutManager(this));
        recyclerSubjectTasks.setAdapter(taskAdapter);

        TopBarHelper.setupDetail(
                this,
                getString(R.string.titre_details_matiere),
                v -> modifier(),
                v -> confirmerSuppression()
        );
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (dbHelper != null) {
            afficherMatiere();
            timerHandler.removeCallbacks(timerRefresh);
            timerHandler.post(timerRefresh);
        }
    }

    @Override
    protected void onPause() {
        timerHandler.removeCallbacks(timerRefresh);
        super.onPause();
    }

    private void afficherMatiere() {
        Subject subject = dbHelper.getMatiereParId(subjectId, userId);
        if (subject == null) {
            Toast.makeText(this, R.string.err_matiere_introuvable, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        tvName.setText(subject.getName());
        tvCode.setText(getString(R.string.google_classroom_code_display, subject.getCode()));
        String teacher = subject.getTeacher();
        tvTeacher.setText(teacher == null || teacher.trim().isEmpty()
                ? getString(R.string.teacher_not_set)
                : teacher);
        String description = subject.getDescription();
        tvDescription.setText(description == null || description.trim().isEmpty()
                ? getString(R.string.description_not_set)
                : description);
        int colorIndex = subject.getColorIndex();
        int color = getColor(CourseColorUtils.colorResource(colorIndex));
        cardSubject.setCardBackgroundColor(getColor(CourseColorUtils.surfaceResource(colorIndex)));
        tvCode.setTextColor(color);
        tvCode.setBackgroundTintList(android.content.res.ColorStateList.valueOf(
                getColor(CourseColorUtils.surfaceResource(colorIndex))
        ));

        ArrayList<Task> subjectTasks = new ArrayList<>();
        for (Task task : dbHelper.getTachesParUser(userId)) {
            if (task.getSubjectId() == subjectId) {
                subjectTasks.add(task);
            }
        }
        Map<Integer, String> subjectNames = new HashMap<>();
        subjectNames.put(subjectId, subject.getName());
        Map<Integer, Integer> subjectColors = new HashMap<>();
        subjectColors.put(subjectId, colorIndex);
        taskAdapter.setSubjectNames(subjectNames);
        taskAdapter.setSubjectColorIndexes(subjectColors);
        setTimerStates(subjectTasks);
        taskAdapter.submitList(subjectTasks);
        boolean isEmpty = subjectTasks.isEmpty();
        emptyStateTasks.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        if (isEmpty) {
            EmptyStateHelper.bind(
                    emptyStateTasks,
                    R.drawable.ic_task,
                    R.string.aucune_tache,
                    R.string.subject_tasks_empty,
                    0,
                    null
            );
        }
        recyclerSubjectTasks.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
    }

    private void refreshTimerDisplays() {
        if (taskAdapter != null) {
            setTimerStates(taskAdapter.getCurrentList());
        }
    }

    private void setTimerStates(java.util.List<Task> tasks) {
        Map<Integer, TaskTimerState> states = new HashMap<>();
        long nowMillis = System.currentTimeMillis();
        for (Task task : tasks) {
            states.put(
                    task.getId(),
                    dbHelper.getTaskTimerState(task.getId(), userId, nowMillis)
            );
        }
        taskAdapter.setTimerStates(states);
    }

    private void modifier() {
        Intent intent = new Intent(this, AddSubjectActivity.class);
        intent.putExtra("subjectId", subjectId);
        editSubjectLauncher.launch(intent);
    }

    private void ouvrirTache(Task task) {
        Intent intent = new Intent(this, TaskDetailsActivity.class);
        intent.putExtra("taskId", task.getId());
        taskDetailsLauncher.launch(intent);
    }

    private void toggleTaskCompletion(Task task, boolean isChecked) {
        if (!dbHelper.setTaskCompleted(
                task.getId(), userId, isChecked, System.currentTimeMillis())) {
            FeedbackHelper.show(this, getString(R.string.err_tache_enregistrement));
            recyclerSubjectTasks.post(this::afficherMatiere);
            return;
        }
        recyclerSubjectTasks.post(this::afficherMatiere);
        if (isChecked) {
            FeedbackHelper.showUndo(this, getString(R.string.task_complete_undo), view -> {
                if (dbHelper.setTaskCompleted(
                        task.getId(), userId, false, System.currentTimeMillis())) {
                    recyclerSubjectTasks.post(this::afficherMatiere);
                } else {
                    FeedbackHelper.show(this, getString(R.string.err_tache_enregistrement));
                    recyclerSubjectTasks.post(this::afficherMatiere);
                }
            });
        }
    }

    private void toggleTaskTimer(Task task) {
        TaskTimerState state = dbHelper.getTaskTimerState(
                task.getId(), userId, System.currentTimeMillis());
        if (state.isRunning()) {
            if (!dbHelper.pauseTaskTimer(
                    task.getId(), userId, System.currentTimeMillis())) {
                FeedbackHelper.show(this, getString(R.string.err_tache_enregistrement));
            }
        } else {
            RunningTaskInfo previousRunning = dbHelper.getRunningTaskInfo(userId);
            DatabaseHelper.TimerStartResult result = dbHelper.startTaskTimer(
                    task.getId(), userId, System.currentTimeMillis());
            if (result == DatabaseHelper.TimerStartResult.FAILED) {
                FeedbackHelper.show(this, getString(R.string.err_tache_enregistrement));
                return;
            }
            if (result == DatabaseHelper.TimerStartResult.PAUSED_PREVIOUS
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
        afficherMatiere();
    }

    private void confirmerSuppression() {
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(R.string.confirm_archiver_matiere_titre)
                .setMessage(R.string.confirm_archiver_matiere_msg)
                .setNegativeButton(R.string.btn_annuler, null)
                .setPositiveButton(R.string.btn_archiver, (alert, which) -> archiverMatiere())
                .create();
        dialog.setOnShowListener(ignored ->
                dialog.getButton(DialogInterface.BUTTON_POSITIVE).setTextColor(getColor(R.color.primary)));
        dialog.show();
    }

    private void archiverMatiere() {
        if (dbHelper.archiverMatiere(subjectId, userId)) {
            Intent result = new Intent()
                    .putExtra(FeedbackHelper.EXTRA_MESSAGE, getString(R.string.msg_matiere_archivee))
                    .putExtra(FeedbackHelper.EXTRA_UNDO_TYPE, FeedbackHelper.UNDO_SUBJECT_ARCHIVE)
                    .putExtra(FeedbackHelper.EXTRA_ITEM_ID, subjectId);
            setResult(RESULT_OK, result);
            finish();
        } else {
            FeedbackHelper.show(this, getString(R.string.err_enregistrement));
        }
    }
}
