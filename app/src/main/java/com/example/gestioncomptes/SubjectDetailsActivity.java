package com.example.gestioncomptes;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

public class SubjectDetailsActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private int userId;
    private int subjectId;
    private TextView tvName;
    private TextView tvCode;
    private TextView tvTeacher;
    private TextView tvDescription;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_subject_details);
        WindowInsetsHelper.apply(this);

        userId = getIntent().getIntExtra("userId", -1);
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

        dbHelper = new DatabaseHelper(this);
        tvName = findViewById(R.id.tvSubjectDetailName);
        tvCode = findViewById(R.id.tvSubjectDetailCode);
        tvTeacher = findViewById(R.id.tvSubjectDetailTeacher);
        tvDescription = findViewById(R.id.tvSubjectDetailDescription);

        findViewById(R.id.btnRetourDetailsMatiere).setOnClickListener(v -> finish());
        findViewById(R.id.btnModifierMatiere).setOnClickListener(v -> modifier());
        findViewById(R.id.btnSupprimerMatiere).setOnClickListener(v -> confirmerSuppression());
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
    }

    private void modifier() {
        Intent intent = new Intent(this, AddSubjectActivity.class);
        intent.putExtra("userId", userId);
        intent.putExtra("subjectId", subjectId);
        startActivity(intent);
    }

    private void confirmerSuppression() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.confirm_archiver_matiere_titre)
                .setMessage(R.string.confirm_archiver_matiere_msg)
                .setNegativeButton(R.string.btn_annuler, null)
                .setPositiveButton(R.string.btn_supprimer, (dialog, which) -> supprimer())
                .show();
    }

    private void supprimer() {
        if (dbHelper.archiverMatiere(subjectId, userId)) {
            Toast.makeText(this, R.string.msg_matiere_archivee, Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, R.string.err_enregistrement, Toast.LENGTH_SHORT).show();
        }
    }
}
