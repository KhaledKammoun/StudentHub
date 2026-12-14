package com.example.gestioncomptes;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class TaskActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private int userId;
    private TaskAdapter adapter;
    private RecyclerView recyclerTasks;
    private View emptyStateTask;
    private View addAction;
    private ChipGroup chipGroupTaskFilters;
    private TextView tvCountTodo;
    private TextView tvCountInProgress;
    private TextView tvCountCompleted;
    private final ArrayList<Integer> subjectFilterIds = new ArrayList<>();
    private ArrayList<Task> allTasks = new ArrayList<>();
    private int selectedSubjectFilterId = -1;
    private boolean sortByPriority;
    private ActivityResultLauncher<Intent> taskDetailsLauncher;
    private ActivityResultLauncher<Intent> taskFormLauncher;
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
        setContentView(R.layout.activity_tasks);
        WindowInsetsHelper.apply(this);

        userId = SessionManager.getUserId(this);

        dbHelper = DatabaseHelper.getInstance(this);
        taskDetailsLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> FeedbackHelper.showResult(
                        this, result.getResultCode(), result.getData(), dbHelper, userId,
                        this::refreshTasks
                )
        );
        taskFormLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> FeedbackHelper.showResult(
                        this, result.getResultCode(), result.getData(), dbHelper, userId,
                        this::refreshTasks
                )
        );
        recyclerTasks = findViewById(R.id.recyclerTasks);
        emptyStateTask = findViewById(R.id.emptyStateTask);
        addAction = findViewById(R.id.btnListAddAction);
        chipGroupTaskFilters = findViewById(R.id.chipGroupTaskFilters);
        tvCountTodo = findViewById(R.id.tvCountTodo);
        tvCountInProgress = findViewById(R.id.tvCountInProgress);
        tvCountCompleted = findViewById(R.id.tvCountCompleted);

        adapter = new TaskAdapter(
                this::ouvrirDetails,
                this::toggleTaskCompletion,
                this::toggleTaskTimer
        );
        recyclerTasks.setLayoutManager(new LinearLayoutManager(this));
        recyclerTasks.setAdapter(adapter);
        attachSwipeActions();

        chipGroupTaskFilters.setOnCheckedStateChangeListener((group, checkedIds) ->
                appliquerFiltre());
        TopBarHelper.setupTopLevel(this, getString(R.string.titre_taches));
        BottomNavHelper.setup(this, R.id.nav_tasks);
        findViewById(R.id.btnOpenTaskFilters).setOnClickListener(v -> ouvrirFiltres());
        addAction.setOnClickListener(v -> ouvrirFormulaire(-1));
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (dbHelper != null) {
            chargerTaches();
            timerHandler.removeCallbacks(timerRefresh);
            timerHandler.post(timerRefresh);
        }
    }

    @Override
    protected void onPause() {
        timerHandler.removeCallbacks(timerRefresh);
        super.onPause();
    }

    private void chargerTaches() {
        Map<Integer, String> subjectNames = new HashMap<>();
        Map<Integer, Integer> subjectColorIndexes = new HashMap<>();
        for (Subject subject : dbHelper.getMatieresParUser(userId)) {
            subjectNames.put(subject.getId(), subject.getName());
            subjectColorIndexes.put(subject.getId(), subject.getColorIndex());
        }

        allTasks = dbHelper.getTachesParUser(userId);
        adapter.setSubjectNames(subjectNames);
        adapter.setSubjectColorIndexes(subjectColorIndexes);
        refreshTimerDisplays();
        mettreAJourCompteurs();
        appliquerFiltre();
    }

    private void refreshTimerDisplays() {
        if (dbHelper == null || adapter == null) {
            return;
        }
        Map<Integer, TaskTimerState> timerStates = new HashMap<>();
        long nowMillis = System.currentTimeMillis();
        for (Task task : allTasks) {
            timerStates.put(
                    task.getId(),
                    dbHelper.getTaskTimerState(task.getId(), userId, nowMillis)
            );
        }
        adapter.setTimerStates(timerStates);
        adapter.refreshTimerDisplays();
    }

    private void refreshTasks() {
        chargerTaches();
    }

    private void mettreAJourCompteurs() {
        int todo = 0;
        int progress = 0;
        int completed = 0;
        for (Task task : allTasks) {
            if (Task.STATUS_COMPLETED.equals(task.getStatus())) {
                completed++;
            } else if (Task.STATUS_IN_PROGRESS.equals(task.getStatus())) {
                progress++;
            } else {
                todo++;
            }
        }
        tvCountTodo.setText(getString(R.string.task_count_todo, todo));
        tvCountInProgress.setText(getString(R.string.task_count_in_progress, progress));
        tvCountCompleted.setText(getString(R.string.task_count_completed, completed));
    }

    private void appliquerFiltre() {
        int checkedId = chipGroupTaskFilters.getCheckedChipId();
        String selectedStatus = statusForFilter(checkedId);
        ArrayList<Task> visibleTasks = new ArrayList<>();
        for (Task task : allTasks) {
            boolean statusMatches = selectedStatus == null || selectedStatus.equals(task.getStatus());
            boolean subjectMatches = selectedSubjectFilterId == -1
                    || task.getSubjectId() == selectedSubjectFilterId;
            if (statusMatches && subjectMatches) {
                visibleTasks.add(task);
            }
        }
        Collections.sort(
                visibleTasks,
                sortByPriority ? TaskSortUtils.byPriority() : TaskSortUtils.byDueDate()
        );
        adapter.submitList(visibleTasks);

        boolean isEmpty = visibleTasks.isEmpty();
        emptyStateTask.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        recyclerTasks.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
        addAction.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
        boolean hasActiveFilter = checkedId != R.id.chipTaskFilterAll
                || selectedSubjectFilterId != -1;
        if (isEmpty && hasActiveFilter && !allTasks.isEmpty()) {
            EmptyStateHelper.bind(
                    emptyStateTask,
                    R.drawable.ic_task,
                    R.string.task_filter_no_results,
                    R.string.task_filter_no_results_detail,
                    R.string.task_filter_clear,
                    this::clearFilters
            );
        } else {
            EmptyStateHelper.bind(
                    emptyStateTask,
                    R.drawable.ic_task,
                    R.string.aucune_tache,
                    R.string.aucune_tache_detail,
                    R.string.add_action_short,
                    () -> ouvrirFormulaire(-1)
            );
        }
    }

    private void clearFilters() {
        selectedSubjectFilterId = -1;
        sortByPriority = false;
        chipGroupTaskFilters.check(R.id.chipTaskFilterAll);
        appliquerFiltre();
    }

    private String statusForFilter(int checkedId) {
        if (checkedId == R.id.chipTaskFilterTodo) {
            return Task.STATUS_TODO;
        }
        if (checkedId == R.id.chipTaskFilterInProgress) {
            return Task.STATUS_IN_PROGRESS;
        }
        if (checkedId == R.id.chipTaskFilterCompleted) {
            return Task.STATUS_COMPLETED;
        }
        return null;
    }

    private void ouvrirFiltres() {
        BottomSheetDialog dialog = new BottomSheetDialog(this);
        View sheet = LayoutInflater.from(this).inflate(R.layout.sheet_task_filters, null, false);
        Spinner subjectSpinner = sheet.findViewById(R.id.spinnerTaskSubjectFilter);
        ChipGroup sortGroup = sheet.findViewById(R.id.chipGroupTaskSort);
        ArrayList<String> labels = new ArrayList<>();
        subjectFilterIds.clear();
        labels.add(getString(R.string.task_filter_subject_all));
        subjectFilterIds.add(-1);
        for (Subject subject : dbHelper.getMatieresParUser(userId)) {
            labels.add(subject.getName());
            subjectFilterIds.add(subject.getId());
        }
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, labels);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        subjectSpinner.setAdapter(spinnerAdapter);
        for (int i = 0; i < subjectFilterIds.size(); i++) {
            if (subjectFilterIds.get(i) == selectedSubjectFilterId) {
                subjectSpinner.setSelection(i);
                break;
            }
        }
        sortGroup.check(sortByPriority ? R.id.chipTaskSortPriority : R.id.chipTaskSortDeadline);
        sheet.findViewById(R.id.btnApplyTaskFilters).setOnClickListener(v -> {
            int position = subjectSpinner.getSelectedItemPosition();
            selectedSubjectFilterId = position >= 0 && position < subjectFilterIds.size()
                    ? subjectFilterIds.get(position) : -1;
            sortByPriority = sortGroup.getCheckedChipId() == R.id.chipTaskSortPriority;
            appliquerFiltre();
            dialog.dismiss();
        });
        sheet.findViewById(R.id.btnResetTaskFilters).setOnClickListener(v -> {
            selectedSubjectFilterId = -1;
            sortByPriority = false;
            chipGroupTaskFilters.check(R.id.chipTaskFilterAll);
            appliquerFiltre();
            dialog.dismiss();
        });
        dialog.setContentView(sheet);
        dialog.show();
    }

    private void toggleTaskCompletion(Task task, boolean isChecked) {
        boolean hasActiveFilter = chipGroupTaskFilters.getCheckedChipId() != R.id.chipTaskFilterAll
                || selectedSubjectFilterId != -1;
        setTaskCompleted(
                task,
                isChecked,
                isChecked && hasActiveFilter
                        ? getString(R.string.task_complete_undo)
                        : null
        );
    }

    private void setTaskCompleted(Task task, boolean completed, String undoMessage) {
        if (!dbHelper.setTaskCompleted(
                task.getId(), userId, completed, System.currentTimeMillis())) {
            FeedbackHelper.show(this, getString(R.string.err_tache_enregistrement));
            recyclerTasks.post(this::chargerTaches);
            return;
        }
        recyclerTasks.post(this::chargerTaches);
        if (undoMessage != null) {
            FeedbackHelper.showUndo(this, undoMessage, view -> {
                if (dbHelper.setTaskCompleted(
                        task.getId(), userId, false, System.currentTimeMillis())) {
                    recyclerTasks.post(this::chargerTaches);
                } else {
                    FeedbackHelper.show(this, getString(R.string.err_tache_enregistrement));
                    recyclerTasks.post(this::chargerTaches);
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
        chargerTaches();
    }

    private void attachSwipeActions() {
        ItemTouchHelper.SimpleCallback callback = new ItemTouchHelper.SimpleCallback(
                0, ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {
            @Override
            public int getSwipeDirs(RecyclerView recyclerView, RecyclerView.ViewHolder viewHolder) {
                int position = viewHolder.getBindingAdapterPosition();
                if (position == RecyclerView.NO_POSITION) {
                    return 0;
                }
                Task task = adapter.getCurrentList().get(position);
                return Task.STATUS_COMPLETED.equals(task.getStatus())
                        ? ItemTouchHelper.LEFT
                        : ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT;
            }

            @Override
            public boolean onMove(
                    RecyclerView recyclerView,
                    RecyclerView.ViewHolder viewHolder,
                    RecyclerView.ViewHolder target
            ) {
                return false;
            }

            @Override
            public void onSwiped(RecyclerView.ViewHolder viewHolder, int direction) {
                int position = viewHolder.getBindingAdapterPosition();
                if (position == RecyclerView.NO_POSITION) {
                    chargerTaches();
                    return;
                }
                Task task = adapter.getCurrentList().get(position);
                if (direction == ItemTouchHelper.RIGHT) {
                    setTaskCompleted(task, true, getString(R.string.task_complete_undo));
                } else {
                    archiverDepuisListe(task);
                }
            }

            @Override
            public void onChildDraw(
                    Canvas canvas,
                    RecyclerView recyclerView,
                    RecyclerView.ViewHolder viewHolder,
                    float dX,
                    float dY,
                    int actionState,
                    boolean isCurrentlyActive
            ) {
                if (actionState == ItemTouchHelper.ACTION_STATE_SWIPE && dX != 0) {
                    View item = viewHolder.itemView;
                    boolean complete = dX > 0;
                    Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
                    paint.setColor(getColor(complete ? R.color.success : R.color.danger));
                    float left = complete ? item.getLeft() : item.getRight() + dX;
                    float right = complete ? item.getLeft() + dX : item.getRight();
                    canvas.drawRoundRect(
                            new RectF(left, item.getTop(), right, item.getBottom()),
                            getResources().getDimension(R.dimen.card_corner_radius),
                            getResources().getDimension(R.dimen.card_corner_radius),
                            paint
                    );
                    paint.setColor(getColor(R.color.surface));
                    paint.setTextSize(getResources().getDimension(R.dimen.text_size_body_medium));
                    paint.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
                    String label = getString(complete
                            ? R.string.task_swipe_complete
                            : R.string.task_swipe_archive);
                    float textX = complete
                            ? left + getResources().getDimension(R.dimen.space_16)
                            : right - paint.measureText(label)
                            - getResources().getDimension(R.dimen.space_16);
                    canvas.drawText(
                            label,
                            textX,
                            item.getTop() + item.getHeight() / 2f
                                    - (paint.ascent() + paint.descent()) / 2f,
                            paint
                    );
                }
                super.onChildDraw(
                        canvas, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive);
            }
        };
        new ItemTouchHelper(callback).attachToRecyclerView(recyclerTasks);
    }

    private void archiverDepuisListe(Task task) {
        if (!dbHelper.archiverTache(task.getId(), userId)) {
            FeedbackHelper.show(this, getString(R.string.err_tache_enregistrement));
            chargerTaches();
            return;
        }
        chargerTaches();
        FeedbackHelper.showUndo(this, getString(R.string.task_archive_undo), view -> {
            if (dbHelper.restaurerTache(task.getId(), userId)) {
                chargerTaches();
            } else {
                FeedbackHelper.show(this, getString(R.string.err_enregistrement));
            }
        });
    }

    private void ouvrirDetails(Task task) {
        Intent intent = new Intent(this, TaskDetailsActivity.class);
        intent.putExtra("taskId", task.getId());
        taskDetailsLauncher.launch(intent);
    }

    private void ouvrirFormulaire(int taskId) {
        Intent intent = new Intent(this, AddTaskActivity.class);
        intent.putExtra("taskId", taskId);
        taskFormLauncher.launch(intent);
    }
}
