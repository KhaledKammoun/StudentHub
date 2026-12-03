package com.example.gestioncomptes;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;

public class HomeActivity extends AppCompatActivity {

    private TextView tvBienvenue;
    private TextView tvEmail;
    private TextView tvNombreMatieres;
    private TextView tvTaskSummary;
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
        }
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
}
