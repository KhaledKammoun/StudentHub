package com.example.gestioncomptes;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.chip.ChipGroup;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class ArchiveActivity extends AppCompatActivity {

    private int userId;
    private DatabaseHelper dbHelper;
    private RecyclerView recyclerArchives;
    private TextView tvEmptyArchive;
    private ChipGroup chipGroupArchiveType;

    private ArchivedSubjectAdapter subjectAdapter;
    private ArchivedTaskAdapter taskAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_archive);
        WindowInsetsHelper.apply(this);

        userId = getIntent().getIntExtra("userId", -1);
        if (userId <= 0) {
            Toast.makeText(this, R.string.err_session_utilisateur, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        dbHelper = new DatabaseHelper(this);
        recyclerArchives = findViewById(R.id.recyclerArchives);
        tvEmptyArchive = findViewById(R.id.tvEmptyArchive);
        chipGroupArchiveType = findViewById(R.id.chipGroupArchiveType);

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
        BottomNavHelper.setup(this, R.id.nav_archive, userId);

        chipGroupArchiveType.setOnCheckedStateChangeListener((group, checkedIds) -> chargerDonnees());
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (dbHelper != null) {
            chargerDonnees();
        }
    }

    private void chargerDonnees() {
        boolean isMatieres = chipGroupArchiveType.getCheckedChipId() == R.id.chipArchiveMatieres;

        if (isMatieres) {
            recyclerArchives.setAdapter(subjectAdapter);
            ArrayList<Subject> archivedSubjects = dbHelper.getMatieresArchiveesParUser(userId);
            subjectAdapter.submitList(archivedSubjects);
            boolean isEmpty = archivedSubjects.isEmpty();
            tvEmptyArchive.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
            tvEmptyArchive.setText(R.string.aucune_archive_matiere);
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

            ArrayList<Task> archivedTasks = dbHelper.getTachesArchiveesParUser(userId);
            taskAdapter.submitList(archivedTasks);
            boolean isEmpty = archivedTasks.isEmpty();
            tvEmptyArchive.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
            tvEmptyArchive.setText(R.string.aucune_archive_tache);
            recyclerArchives.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
        }
    }

    private void restaurerMatiere(Subject subject) {
        if (dbHelper.restaurerMatiere(subject.getId(), userId)) {
            Toast.makeText(this, R.string.msg_matiere_restauree, Toast.LENGTH_SHORT).show();
            chargerDonnees();
        } else {
            Toast.makeText(this, R.string.err_enregistrement, Toast.LENGTH_SHORT).show();
        }
    }

    private void restaurerTache(Task task) {
        if (dbHelper.restaurerTache(task.getId(), userId)) {
            Toast.makeText(this, R.string.msg_tache_restauree, Toast.LENGTH_SHORT).show();
            chargerDonnees();
        } else {
            Toast.makeText(this, R.string.err_enregistrement, Toast.LENGTH_SHORT).show();
        }
    }

    private void confirmerSuppressionDefinitiveMatiere(Subject subject) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.confirm_supprimer_definitif_titre)
                .setMessage(R.string.confirm_supprimer_definitif_msg)
                .setNegativeButton(R.string.btn_annuler, null)
                .setPositiveButton(R.string.btn_supprimer_definitif, (dialog, which) -> {
                    if (dbHelper.supprimerDefinitivementMatiere(subject.getId(), userId)) {
                        Toast.makeText(this, R.string.msg_matiere_supprimee, Toast.LENGTH_SHORT).show();
                        chargerDonnees();
                    } else {
                        Toast.makeText(this, R.string.err_enregistrement, Toast.LENGTH_SHORT).show();
                    }
                })
                .show();
    }

    private void confirmerSuppressionDefinitiveTache(Task task) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.confirm_supprimer_definitif_titre)
                .setMessage(R.string.confirm_supprimer_definitif_msg)
                .setNegativeButton(R.string.btn_annuler, null)
                .setPositiveButton(R.string.btn_supprimer_definitif, (dialog, which) -> {
                    if (dbHelper.supprimerDefinitivementTache(task.getId(), userId)) {
                        Toast.makeText(this, R.string.msg_tache_supprimee, Toast.LENGTH_SHORT).show();
                        chargerDonnees();
                    } else {
                        Toast.makeText(this, R.string.err_enregistrement, Toast.LENGTH_SHORT).show();
                    }
                })
                .show();
    }
}
