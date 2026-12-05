package com.example.gestioncomptes;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Locale;

public class HomeActivity extends AppCompatActivity {

    private static final int MAX_HOME_DEADLINES = 3;

    private TextView tvBienvenue;
    private TextView tvEmail;
    private TextView tvNombreMatieres;
    private TextView tvTaskSummary;
    private TextView tvUpcomingDeadlines;
    private DatabaseHelper dbHelper;
    private String emailUtilisateur;
    private int currentUserId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);
        WindowInsetsHelper.apply(this);

        dbHelper = new DatabaseHelper(this);
        tvBienvenue = findViewById(R.id.tvBienvenue);
        tvEmail = findViewById(R.id.tvEmail);
        tvNombreMatieres = findViewById(R.id.tvNombreMatieres);
        tvTaskSummary = findViewById(R.id.tvTaskSummary);
        tvUpcomingDeadlines = findViewById(R.id.tvUpcomingDeadlines);

        String prenom = getIntent().getStringExtra("prenom");
        emailUtilisateur = getIntent().getStringExtra("email");
        tvBienvenue.setText(prenom == null || prenom.trim().isEmpty()
                ? getString(R.string.bienvenue)
                : getString(R.string.bienvenue_avec_prenom, prenom));

        if (emailUtilisateur != null) {
            tvEmail.setText(emailUtilisateur);
            currentUserId = dbHelper.getUserIdByEmail(emailUtilisateur);
        }

        findViewById(R.id.btnVoirMatieres).setOnClickListener(v -> ouvrirListeMatieres());
        findViewById(R.id.btnAjouterMatiere).setOnClickListener(v -> ouvrirFormulaireMatiere());
        findViewById(R.id.btnVoirTaches).setOnClickListener(v -> ouvrirTaches());
        tvUpcomingDeadlines.setOnClickListener(v -> ouvrirTaches());
        findViewById(R.id.btnVoirArchives).setOnClickListener(v -> ouvrirArchives());
        findViewById(R.id.btnDeconnexion).setOnClickListener(v -> {
            startActivity(new Intent(HomeActivity.this, LoginActivity.class));
            finish();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (currentUserId > 0) {
            ArrayList<Subject> subjects = dbHelper.getMatieresParUser(currentUserId);
            int count = subjects.size();
            tvNombreMatieres.setText(getResources().getQuantityString(
                    R.plurals.subject_count, count, count));
            ArrayList<Task> tasks = dbHelper.getTachesParUser(currentUserId);
            int taskCount = tasks.size();
            tvTaskSummary.setText(taskCount == 0
                    ? getString(R.string.aucune_tache)
                    : getResources().getQuantityString(R.plurals.task_count, taskCount, taskCount));
            afficherProchainesEcheances(tasks);
        }
    }

    private void afficherProchainesEcheances(ArrayList<Task> tasks) {
        StringBuilder summary = new StringBuilder();
        int displayedCount = 0;
        for (Task task : tasks) {
            if (Task.STATUS_COMPLETED.equals(task.getStatus())
                    || !TaskDateUtils.isValidStorageDate(task.getDueDate())) {
                continue;
            }

            if (displayedCount == MAX_HOME_DEADLINES) {
                break;
            }
            if (displayedCount > 0) {
                summary.append('\n');
            }

            String date = TaskDateUtils.toDisplayDate(task.getDueDate(), Locale.getDefault());
            int rowResource = TaskDateUtils.isBeforeToday(task.getDueDate())
                    ? R.string.home_overdue_deadline_item
                    : R.string.home_deadline_item;
            summary.append(getString(rowResource, task.getTitle(), date));
            displayedCount++;
        }

        tvUpcomingDeadlines.setText(displayedCount == 0
                ? getString(R.string.aucune_echeance)
                : summary.toString());
    }

    private void ouvrirListeMatieres() {
        if (currentUserId <= 0) {
            Toast.makeText(this, R.string.err_session_utilisateur, Toast.LENGTH_SHORT).show();
            return;
        }
        Intent intent = new Intent(this, SubjectsActivity.class);
        intent.putExtra("userId", currentUserId);
        startActivity(intent);
    }

    private void ouvrirFormulaireMatiere() {
        if (currentUserId <= 0) {
            Toast.makeText(this, R.string.err_session_utilisateur, Toast.LENGTH_SHORT).show();
            return;
        }
        Intent intent = new Intent(this, AddSubjectActivity.class);
        intent.putExtra("userId", currentUserId);
        startActivity(intent);
    }

    private void ouvrirTaches() {
        if (currentUserId <= 0) {
            Toast.makeText(this, R.string.err_session_utilisateur, Toast.LENGTH_SHORT).show();
            return;
        }
        Intent intent = new Intent(this, TaskActivity.class);
        intent.putExtra("userId", currentUserId);
        startActivity(intent);
    }

    private void ouvrirArchives() {
        if (currentUserId <= 0) {
            Toast.makeText(this, R.string.err_session_utilisateur, Toast.LENGTH_SHORT).show();
            return;
        }
        Intent intent = new Intent(this, ArchiveActivity.class);
        intent.putExtra("userId", currentUserId);
        startActivity(intent);
    }
}
