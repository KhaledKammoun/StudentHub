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
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.card.MaterialCardView;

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

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_subject_details);
        WindowInsetsHelper.apply(this);

        userId = SessionManager.getUserId(this);
        subjectId = getIntent().getIntExtra("subjectId", -1);
        if (userId <= 0) {
            Toast.makeText(this, R.string.err_session_utilisateur, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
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
                this::choisirStatut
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
        }
    }

    private void afficherMatiere() {
        Subject subject = dbHelper.getMatiereParId(subjectId, userId);
        if (subject == null) {
            Toast.makeText(this, R.string.err_matiere_introuvable, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        tvName.setText(subject.getName());
        tvCode.setText(subject.getCode());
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

    private void choisirStatut(Task task) {
        BottomSheetDialog dialog = new BottomSheetDialog(this);
        android.widget.LinearLayout content = new android.widget.LinearLayout(this);
        content.setOrientation(android.widget.LinearLayout.VERTICAL);
        int padding = getResources().getDimensionPixelSize(R.dimen.screen_padding_horizontal);
        content.setPadding(padding, padding, padding, padding);

        TextView title = new TextView(this);
        title.setText(R.string.label_statut_tache);
        title.setTextColor(getColor(R.color.text_primary));
        title.setTextSize(20);
        title.setTypeface(title.getTypeface(), android.graphics.Typeface.BOLD);
        content.addView(title);

        ChipGroup group = new ChipGroup(this);
        group.setSingleSelection(true);
        group.setSelectionRequired(true);
        group.setChipSpacingHorizontal(getResources().getDimensionPixelSize(R.dimen.space_8));
        group.setChipSpacingVertical(getResources().getDimensionPixelSize(R.dimen.space_8));
        android.widget.LinearLayout.LayoutParams groupParams =
                new android.widget.LinearLayout.LayoutParams(
                        android.widget.LinearLayout.LayoutParams.MATCH_PARENT,
                        android.widget.LinearLayout.LayoutParams.WRAP_CONTENT
                );
        groupParams.topMargin = getResources().getDimensionPixelSize(R.dimen.space_16);
        content.addView(group, groupParams);

        String[] statuses = {
                Task.STATUS_TODO,
                Task.STATUS_IN_PROGRESS,
                Task.STATUS_COMPLETED
        };
        int[] labels = {
                R.string.task_status_todo_label,
                R.string.task_status_in_progress_label,
                R.string.task_status_completed_label
        };
        for (int i = 0; i < statuses.length; i++) {
            final String nextStatus = statuses[i];
            Chip chip = new Chip(this);
            chip.setId(View.generateViewId());
            chip.setText(labels[i]);
            chip.setCheckable(true);
            chip.setChipBackgroundColorResource(R.color.filter_chip_background);
            chip.setTextColor(getColorStateList(R.color.filter_chip_text));
            chip.setOnClickListener(v -> {
                String previousStatus = task.getStatus();
                if (!previousStatus.equals(nextStatus)) {
                    if (dbHelper.modifierStatutTache(task.getId(), userId, nextStatus)) {
                        afficherMatiere();
                        FeedbackHelper.showUndo(
                                this,
                                getString(R.string.msg_task_status_updated),
                                view -> {
                                    if (dbHelper.modifierStatutTache(
                                            task.getId(), userId, previousStatus)) {
                                        afficherMatiere();
                                    } else {
                                        FeedbackHelper.show(
                                                this, getString(R.string.err_tache_enregistrement));
                                    }
                                }
                        );
                    } else {
                        FeedbackHelper.show(this, getString(R.string.err_tache_enregistrement));
                    }
                }
                dialog.dismiss();
            });
            group.addView(chip);
        }
        group.check(group.getChildAt(TaskUiUtils.statusPosition(task.getStatus())).getId());
        dialog.setContentView(content);
        dialog.show();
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
