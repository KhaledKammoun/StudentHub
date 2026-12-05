package com.example.gestioncomptes;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;

public class SubjectsActivity extends AppCompatActivity {

    private int userId;
    private DatabaseHelper dbHelper;
    private SubjectAdapter adapter;
    private RecyclerView recyclerSubjects;
    private TextView tvEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_subjects);
        WindowInsetsHelper.apply(this);

        userId = getIntent().getIntExtra("userId", -1);
        if (userId <= 0) {
            Toast.makeText(this, R.string.err_session_utilisateur, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        dbHelper = new DatabaseHelper(this);
        recyclerSubjects = findViewById(R.id.recyclerSubjects);
        tvEmpty = findViewById(R.id.tvEmptySubjects);
        adapter = new SubjectAdapter(subject -> {
            Intent intent = new Intent(this, SubjectDetailsActivity.class);
            intent.putExtra("userId", userId);
            intent.putExtra("subjectId", subject.getId());
            startActivity(intent);
        });
        recyclerSubjects.setLayoutManager(new LinearLayoutManager(this));
        recyclerSubjects.setAdapter(adapter);

        findViewById(R.id.btnRetourMatieres).setOnClickListener(v -> finish());
        findViewById(R.id.btnVoirArchivesMatieres).setOnClickListener(v -> {
            Intent intent = new Intent(this, ArchiveActivity.class);
            intent.putExtra("userId", userId);
            startActivity(intent);
        });
        findViewById(R.id.btnAjouterMatiereListe).setOnClickListener(v -> {
            Intent intent = new Intent(this, AddSubjectActivity.class);
            intent.putExtra("userId", userId);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (dbHelper == null) {
            return;
        }
        ArrayList<Subject> subjects = dbHelper.getMatieresParUser(userId);
        adapter.submitList(subjects);
        boolean isEmpty = subjects.isEmpty();
        tvEmpty.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        recyclerSubjects.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
    }
}
