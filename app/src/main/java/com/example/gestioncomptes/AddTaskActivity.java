package com.example.gestioncomptes;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;

public class AddTaskActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private EditText etTitre, etDescription;
    private Spinner spinnerMatiere;
    private TextView tvTitre;
    private Button btnSupprimer;
    private final ArrayList<Integer> subjectIds = new ArrayList<>();
    private int userId;
    private int taskId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_task);
        WindowInsetsHelper.apply(this);

        userId = getIntent().getIntExtra("userId", -1);
        taskId = getIntent().getIntExtra("taskId", -1);
        if (userId <= 0) {
            Toast.makeText(this, R.string.err_session_utilisateur, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        dbHelper = new DatabaseHelper(this);
        tvTitre = findViewById(R.id.tvTitreTache);
        etTitre = findViewById(R.id.etTitreTache);
        etDescription = findViewById(R.id.etDescriptionTache);
        spinnerMatiere = findViewById(R.id.spinnerMatiereTache);
        btnSupprimer = findViewById(R.id.btnSupprimerTache);

        findViewById(R.id.btnRetourTache).setOnClickListener(v -> finish());
        chargerMatieres(-1);
        if (taskId != -1 && !chargerTacheExistante()) {
            return;
        }

        Button btnEnregistrer = findViewById(R.id.btnEnregistrerTache);
        btnEnregistrer.setOnClickListener(v -> enregistrerTache());
        btnSupprimer.setOnClickListener(v -> confirmerSuppression());
        findViewById(R.id.tvAnnulerTache).setOnClickListener(v -> finish());
    }

    private void chargerMatieres(int selectedSubjectId) {
        ArrayList<Subject> subjects = dbHelper.getMatieresParUser(userId);
        ArrayList<String> labels = new ArrayList<>();
        subjectIds.clear();

        labels.add(getString(R.string.aucune_matiere_associee));
        subjectIds.add(-1);
        for (Subject subject : subjects) {
            labels.add(subject.getName() + " (" + subject.getCode() + ")");
            subjectIds.add(subject.getId());
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                labels
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerMatiere.setAdapter(adapter);

        for (int i = 0; i < subjectIds.size(); i++) {
            if (subjectIds.get(i) == selectedSubjectId) {
                spinnerMatiere.setSelection(i);
                break;
            }
        }
    }

    private boolean chargerTacheExistante() {
        Task task = dbHelper.getTacheParId(taskId, userId);
        if (task == null) {
            Toast.makeText(this, R.string.err_tache_introuvable, Toast.LENGTH_SHORT).show();
            finish();
            return false;
        }

        tvTitre.setText(R.string.titre_modifier_tache);
        etTitre.setText(task.getTitle());
        etDescription.setText(task.getDescription());
        chargerMatieres(task.getSubjectId());
        btnSupprimer.setVisibility(View.VISIBLE);
        return true;
    }

    private void enregistrerTache() {
        String title = etTitre.getText().toString().trim();
        if (title.isEmpty()) {
            etTitre.setError(getString(R.string.err_titre_tache));
            etTitre.requestFocus();
            return;
        }

        int position = spinnerMatiere.getSelectedItemPosition();
        int subjectId = position >= 0 && position < subjectIds.size()
                ? subjectIds.get(position)
                : -1;
        Task task = new Task(
                taskId,
                title,
                etDescription.getText().toString().trim(),
                subjectId,
                userId
        );

        boolean success = taskId == -1
                ? dbHelper.insererTache(task)
                : dbHelper.modifierTache(task);
        if (!success) {
            Toast.makeText(this, R.string.err_tache_enregistrement, Toast.LENGTH_SHORT).show();
            return;
        }

        Toast.makeText(
                this,
                taskId == -1 ? R.string.msg_tache_ajoutee : R.string.msg_tache_modifiee,
                Toast.LENGTH_SHORT
        ).show();
        finish();
    }

    private void confirmerSuppression() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.confirm_supprimer_tache_titre)
                .setMessage(R.string.confirm_supprimer_tache_msg)
                .setNegativeButton(R.string.btn_annuler, null)
                .setPositiveButton(R.string.btn_supprimer, (dialog, which) -> supprimerTache())
                .show();
    }

    private void supprimerTache() {
        if (!dbHelper.supprimerTache(taskId, userId)) {
            Toast.makeText(this, R.string.err_tache_enregistrement, Toast.LENGTH_SHORT).show();
            return;
        }

        Toast.makeText(this, R.string.msg_tache_supprimee, Toast.LENGTH_SHORT).show();
        finish();
    }
}
