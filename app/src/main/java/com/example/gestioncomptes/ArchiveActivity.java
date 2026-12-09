package com.example.gestioncomptes;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.DialogInterface;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import com.google.android.material.chip.Chip;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class ArchiveActivity extends AppCompatActivity {

    private int userId;
    private DatabaseHelper dbHelper;
    private RecyclerView recyclerArchives;
    private View emptyState;
    private FilterChipGroup chipGroupArchiveType;
    private Chip chipArchiveSubjects;
    private Chip chipArchiveTasks;

    private ArchivedSubjectAdapter subjectAdapter;
    private ArchivedTaskAdapter taskAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_archive);
        WindowInsetsHelper.apply(this);

        userId = SessionManager.getUserId(this);
        if (userId <= 0) {
            Toast.makeText(this, R.string.err_session_utilisateur, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        dbHelper = DatabaseHelper.getInstance(this);
        recyclerArchives = findViewById(R.id.recyclerArchives);
        emptyState = findViewById(R.id.emptyStateArchive);
        chipGroupArchiveType = findViewById(R.id.chipGroupArchiveType);
        chipArchiveSubjects = findViewById(R.id.chipArchiveSubjects);
        chipArchiveTasks = findViewById(R.id.chipArchiveTasks);

        recyclerArchives.setLayoutManager(new LinearLayoutManager(this));

        subjectAdapter = new ArchivedSubjectAdapter(new ArchivedSubjectAdapter.OnArchivedSubjectActionListener() {
            @Override
            public void onRestaurer(Subject subject) {
                restaurerMatiere(subject);
            }

            @Override
            public void onSupprimerDefinitivement(Subject subject) {
                confirmerSuppressionDefinitiveMatiere(subject);
            }
        });

        taskAdapter = new ArchivedTaskAdapter(new ArchivedTaskAdapter.OnArchivedTaskActionListener() {
            @Override
            public void onRestaurer(Task task) {
                restaurerTache(task);
            }

            @Override
            public void onSupprimerDefinitivement(Task task) {
                confirmerSuppressionDefinitiveTache(task);
            }
        });

        TopBarHelper.setupTopLevel(this, getString(R.string.titre_archives));
        BottomNavHelper.setup(this, R.id.nav_archive);

        chipGroupArchiveType.setOnCheckedStateChangeListener((group, checkedIds) ->
                chargerDonnees());
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (dbHelper != null) {
            chargerDonnees();
        }
    }

    private void chargerDonnees() {
        ArrayList<Subject> archivedSubjects = dbHelper.getMatieresArchiveesParUser(userId);
        ArrayList<Task> archivedTasks = dbHelper.getTachesArchiveesParUser(userId);
        chipArchiveSubjects.setText(archivedSubjects.isEmpty()
                ? getString(R.string.tab_matieres_archivees)
                : getString(R.string.archive_subjects_count, archivedSubjects.size()));
        chipArchiveTasks.setText(archivedTasks.isEmpty()
                ? getString(R.string.tab_taches_archivees)
                : getString(R.string.archive_tasks_count, archivedTasks.size()));
        boolean isMatieres = chipGroupArchiveType.getCheckedChipId() == R.id.chipArchiveSubjects;

        if (isMatieres) {
            recyclerArchives.setAdapter(subjectAdapter);
            subjectAdapter.submitList(archivedSubjects);
            boolean isEmpty = archivedSubjects.isEmpty();
            showEmptyState(isEmpty, R.string.aucune_archive_matiere);
            recyclerArchives.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
        } else {
            recyclerArchives.setAdapter(taskAdapter);

            Map<Integer, String> subjectNames = new HashMap<>();
            for (Subject s : dbHelper.getMatieresParUser(userId)) {
                subjectNames.put(s.getId(), s.getName());
            }
            for (Subject s : dbHelper.getMatieresArchiveesParUser(userId)) {
                subjectNames.put(s.getId(), s.getName());
            }
            taskAdapter.setSubjectNames(subjectNames);

            taskAdapter.submitList(archivedTasks);
            boolean isEmpty = archivedTasks.isEmpty();
            showEmptyState(isEmpty, R.string.aucune_archive_tache);
            recyclerArchives.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
        }
    }

    private void showEmptyState(boolean isEmpty, int detail) {
        emptyState.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        if (isEmpty) {
            EmptyStateHelper.bind(
                    emptyState,
                    R.drawable.ic_archive,
                    R.string.titre_archives,
                    detail,
                    0,
                    null
            );
        }
    }

    private void restaurerMatiere(Subject subject) {
        if (dbHelper.restaurerMatiere(subject.getId(), userId)) {
            chargerDonnees();
            FeedbackHelper.showUndo(this, getString(R.string.msg_matiere_restauree), view -> {
                if (dbHelper.archiverMatiere(subject.getId(), userId)) {
                    chargerDonnees();
                } else {
                    FeedbackHelper.show(this, getString(R.string.err_enregistrement));
                }
            });
        } else {
            FeedbackHelper.show(this, getString(R.string.err_enregistrement));
        }
    }

    private void restaurerTache(Task task) {
        if (dbHelper.restaurerTache(task.getId(), userId)) {
            chargerDonnees();
            FeedbackHelper.showUndo(this, getString(R.string.msg_tache_restauree), view -> {
                if (dbHelper.archiverTache(task.getId(), userId)) {
                    chargerDonnees();
                } else {
                    FeedbackHelper.show(this, getString(R.string.err_enregistrement));
                }
            });
        } else {
            FeedbackHelper.show(this, getString(R.string.err_enregistrement));
        }
    }

    private void confirmerSuppressionDefinitiveMatiere(Subject subject) {
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setIcon(R.drawable.ic_warning)
                .setTitle(R.string.confirm_supprimer_definitif_titre)
                .setMessage(R.string.confirm_supprimer_definitif_msg)
                .setNegativeButton(R.string.btn_annuler, null)
                .setPositiveButton(R.string.btn_supprimer_definitif, (alert, which) -> {
                    if (dbHelper.supprimerDefinitivementMatiere(subject.getId(), userId)) {
                        chargerDonnees();
                        FeedbackHelper.show(this, getString(R.string.msg_matiere_supprimee));
                    } else {
                        FeedbackHelper.show(this, getString(R.string.err_enregistrement));
                    }
                })
                .create();
        dialog.setOnShowListener(ignored ->
                dialog.getButton(DialogInterface.BUTTON_POSITIVE).setTextColor(getColor(R.color.danger)));
        dialog.show();
    }

    private void confirmerSuppressionDefinitiveTache(Task task) {
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setIcon(R.drawable.ic_warning)
                .setTitle(R.string.confirm_supprimer_definitif_titre)
                .setMessage(R.string.confirm_supprimer_definitif_msg)
                .setNegativeButton(R.string.btn_annuler, null)
                .setPositiveButton(R.string.btn_supprimer_definitif, (alert, which) -> {
                    if (dbHelper.supprimerDefinitivementTache(task.getId(), userId)) {
                        chargerDonnees();
                        FeedbackHelper.show(this, getString(R.string.msg_tache_supprimee));
                    } else {
                        FeedbackHelper.show(this, getString(R.string.err_enregistrement));
                    }
                })
                .create();
        dialog.setOnShowListener(ignored ->
                dialog.getButton(DialogInterface.BUTTON_POSITIVE).setTextColor(getColor(R.color.danger)));
        dialog.show();
    }
}
