package com.example.gestioncomptes;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class TaskActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private int userId;
    private LinearLayout layoutListeTaches;
    private MaterialCardView cardAucuneTache;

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
        layoutListeTaches = findViewById(R.id.layoutListeTaches);
        cardAucuneTache = findViewById(R.id.cardAucuneTache);

        findViewById(R.id.btnRetourTaches).setOnClickListener(v -> finish());
        Button btnAjouter = findViewById(R.id.btnAjouterTache);
        btnAjouter.setOnClickListener(v -> ouvrirFormulaire(-1));
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (dbHelper != null) {
            chargerTaches();
        }
    }

    private void chargerTaches() {
        ArrayList<Task> tasks = dbHelper.getTachesParUser(userId);
        layoutListeTaches.removeAllViews();

        if (tasks.isEmpty()) {
            layoutListeTaches.addView(cardAucuneTache);
            return;
        }

        Map<Integer, String> subjectNames = new HashMap<>();
        for (Subject subject : dbHelper.getMatieresParUser(userId)) {
            subjectNames.put(subject.getId(), subject.getName());
        }

        for (Task task : tasks) {
            layoutListeTaches.addView(creerCarteTache(task, subjectNames));
        }
    }

    private MaterialCardView creerCarteTache(Task task, Map<Integer, String> subjectNames) {
        float density = getResources().getDisplayMetrics().density;
        MaterialCardView card = new MaterialCardView(this);
        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        cardParams.bottomMargin = Math.round(12 * density);
        card.setLayoutParams(cardParams);
        card.setCardBackgroundColor(getColor(R.color.surface));
        card.setCardElevation(0);
        card.setRadius(18 * density);
        card.setStrokeColor(getColor(R.color.outline));
        card.setStrokeWidth(Math.round(density));
        card.setClickable(true);
        card.setFocusable(true);
        card.setContentDescription(getString(R.string.task_edit_accessibility, task.getTitle()));

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(
                Math.round(20 * density),
                Math.round(18 * density),
                Math.round(20 * density),
                Math.round(18 * density)
        );

        TextView title = new TextView(this);
        title.setText(task.getTitle());
        title.setTextColor(getColor(R.color.text_primary));
        title.setTextSize(17);
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        content.addView(title);

        String subjectName = subjectNames.get(task.getSubjectId());
        if (subjectName != null) {
            TextView subject = new TextView(this);
            subject.setText(getString(R.string.task_course_summary, subjectName));
            subject.setTextColor(getColor(R.color.primary));
            subject.setTextSize(13);
            LinearLayout.LayoutParams subjectParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            subjectParams.topMargin = Math.round(6 * density);
            content.addView(subject, subjectParams);
        }

        if (task.getDescription() != null && !task.getDescription().trim().isEmpty()) {
            TextView description = new TextView(this);
            description.setText(task.getDescription());
            description.setTextColor(getColor(R.color.text_secondary));
            description.setTextSize(14);
            LinearLayout.LayoutParams descriptionParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            descriptionParams.topMargin = Math.round(8 * density);
            content.addView(description, descriptionParams);
        }

        card.addView(content);
        card.setOnClickListener(v -> ouvrirFormulaire(task.getId()));
        return card;
    }

    private void ouvrirFormulaire(int taskId) {
        Intent intent = new Intent(this, AddTaskActivity.class);
        intent.putExtra("userId", userId);
        intent.putExtra("taskId", taskId);
        startActivity(intent);
    }
}
