package com.example.gestioncomptes;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import com.google.android.material.chip.ChipGroup;

public class TaskActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private int userId;
    private TaskAdapter adapter;
    private RecyclerView recyclerTasks;
    private View cardAucuneTache;
    private TextView tvEmptyTaskTitle;
    private TextView tvEmptyTaskDetail;
    private View btnClearTaskFilter;
    private ChipGroup chipGroupTaskFilters;
    private ChipGroup chipGroupTaskSort;
    private ArrayList<Task> allTasks = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tasks);
        WindowInsetsHelper.apply(this);

        userId = getIntent().getIntExtra("userId", -1);
        if (userId <= 0) {
            Toast.makeText(this, R.string.err_session_utilisateur, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        dbHelper = new DatabaseHelper(this);
        recyclerTasks = findViewById(R.id.recyclerTasks);
        cardAucuneTache = findViewById(R.id.cardAucuneTache);
        tvEmptyTaskTitle = findViewById(R.id.tvEmptyTaskTitle);
        tvEmptyTaskDetail = findViewById(R.id.tvEmptyTaskDetail);
        btnClearTaskFilter = findViewById(R.id.btnClearTaskFilter);
        chipGroupTaskFilters = findViewById(R.id.chipGroupTaskFilters);
        chipGroupTaskSort = findViewById(R.id.chipGroupTaskSort);
        adapter = new TaskAdapter(this::ouvrirDetails, this::choisirStatut);
        recyclerTasks.setLayoutManager(new LinearLayoutManager(this));
        recyclerTasks.setAdapter(adapter);
        chipGroupTaskFilters.setOnCheckedStateChangeListener((group, checkedIds) ->
                appliquerFiltre());
        chipGroupTaskSort.setOnCheckedStateChangeListener((group, checkedIds) ->
                appliquerFiltre());
        btnClearTaskFilter.setOnClickListener(v ->
                chipGroupTaskFilters.check(R.id.chipTaskFilterAll));

        findViewById(R.id.btnRetourTaches).setOnClickListener(v -> finish());
        findViewById(R.id.btnVoirArchivesTaches).setOnClickListener(v -> {
            Intent intent = new Intent(this, ArchiveActivity.class);
            intent.putExtra("userId", userId);
            startActivity(intent);
        });
        findViewById(R.id.btnAjouterTache).setOnClickListener(v -> ouvrirFormulaire(-1));
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (dbHelper != null) {
            chargerTaches();
        }
    }

    private void chargerTaches() {
        Map<Integer, String> subjectNames = new HashMap<>();
        for (Subject subject : dbHelper.getMatieresParUser(userId)) {
            subjectNames.put(subject.getId(), subject.getName());
        }

        allTasks = dbHelper.getTachesParUser(userId);
        adapter.setSubjectNames(subjectNames);
        appliquerFiltre();
    }

    private void appliquerFiltre() {
        int checkedId = chipGroupTaskFilters.getCheckedChipId();
        String selectedStatus = statusForFilter(checkedId);
        ArrayList<Task> visibleTasks = new ArrayList<>();
        for (Task task : allTasks) {
            if (selectedStatus == null || selectedStatus.equals(task.getStatus())) {
                visibleTasks.add(task);
            }
        }
        Collections.sort(
                visibleTasks,
                chipGroupTaskSort.getCheckedChipId() == R.id.chipTaskSortPriority
                        ? TaskSortUtils.byPriority()
                        : TaskSortUtils.byDueDate()
        );
        adapter.submitList(visibleTasks);

        boolean isEmpty = visibleTasks.isEmpty();
        cardAucuneTache.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        recyclerTasks.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
        boolean hasActiveFilter = checkedId != R.id.chipTaskFilterAll;
        if (isEmpty && hasActiveFilter && !allTasks.isEmpty()) {
            tvEmptyTaskTitle.setText(R.string.task_filter_no_results);
            tvEmptyTaskDetail.setText(R.string.task_filter_no_results_detail);
            btnClearTaskFilter.setVisibility(View.VISIBLE);
        } else {
            tvEmptyTaskTitle.setText(R.string.aucune_tache);
            tvEmptyTaskDetail.setText(R.string.aucune_tache_detail);
            btnClearTaskFilter.setVisibility(View.GONE);
        }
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

    private void choisirStatut(Task task) {
        int selectedPosition = positionStatut(task.getStatus());
        new AlertDialog.Builder(this)
                .setTitle(R.string.label_statut_tache)
                .setSingleChoiceItems(
                        R.array.task_status_labels,
                        selectedPosition,
                        (dialog, which) -> {
                            String status = statutPourPosition(which);
                            if (!dbHelper.modifierStatutTache(task.getId(), userId, status)) {
                                Toast.makeText(
                                        this,
                                        R.string.err_tache_enregistrement,
                                        Toast.LENGTH_SHORT
                                ).show();
                            } else {
                                Toast.makeText(
                                        this,
                                        R.string.msg_task_status_updated,
                                        Toast.LENGTH_SHORT
                                ).show();
                                chargerTaches();
                            }
                            dialog.dismiss();
                        }
                )
                .setNegativeButton(R.string.btn_annuler, null)
                .show();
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

    private String statutPourPosition(int position) {
        if (position == 1) {
            return Task.STATUS_IN_PROGRESS;
        }
        if (position == 2) {
            return Task.STATUS_COMPLETED;
        }
        return Task.STATUS_TODO;
    }

    private void ouvrirDetails(Task task) {
        Intent intent = new Intent(this, TaskDetailsActivity.class);
        intent.putExtra("userId", userId);
        intent.putExtra("taskId", task.getId());
        startActivity(intent);
    }

    private void ouvrirFormulaire(int taskId) {
        Intent intent = new Intent(this, AddTaskActivity.class);
        intent.putExtra("userId", userId);
        intent.putExtra("taskId", taskId);
        startActivity(intent);
    }
}
