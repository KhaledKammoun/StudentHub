package com.example.gestioncomptes;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Space;
import android.widget.TextView;

import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;

public class HomeActivity extends AppCompatActivity {

    private TextView tvBienvenue, tvEmail;
    private TextView tvTaskSummary;
    private Button btnDeconnexion, btnAjouterMatiere, btnToutesTaches;
    private LinearLayout layoutListeMatieres;
    private MaterialCardView cardAucuneMatiere;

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
        btnDeconnexion = findViewById(R.id.btnDeconnexion);
        btnAjouterMatiere = findViewById(R.id.btnAjouterMatiere);
        btnToutesTaches = findViewById(R.id.btnToutesTaches);
        tvTaskSummary = findViewById(R.id.tvTaskSummary);
        layoutListeMatieres = findViewById(R.id.layoutListeMatieres);
        cardAucuneMatiere = findViewById(R.id.cardAucuneMatiere);

        String prenom = getIntent().getStringExtra("prenom");
        emailUtilisateur = getIntent().getStringExtra("email");

        if (prenom != null) {
            tvBienvenue.setText(getString(R.string.bienvenue) + ", " + prenom + " !");
        } else {
            tvBienvenue.setText(getString(R.string.bienvenue) + " !");
        }

        if (emailUtilisateur != null) {
            tvEmail.setText(emailUtilisateur);
            currentUserId = dbHelper.getUserIdByEmail(emailUtilisateur);
        }

        btnAjouterMatiere.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(HomeActivity.this, AddSubjectActivity.class);
                intent.putExtra("userId", currentUserId);
                startActivity(intent);
            }
        });

        btnDeconnexion.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(HomeActivity.this, LoginActivity.class));
                finish();
            }
        });

        btnToutesTaches.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, TaskActivity.class);
            intent.putExtra("userId", currentUserId);
            startActivity(intent);
        });

    }

    @Override
    protected void onResume() {
        super.onResume();
        chargerMatieres();
        chargerTaches();
    }

    private void chargerMatieres() {
        if (currentUserId == -1) return;

        ArrayList<Subject> matieres = dbHelper.getMatieresParUser(currentUserId);
        layoutListeMatieres.removeAllViews();

        if (matieres.isEmpty()) {
            layoutListeMatieres.addView(cardAucuneMatiere);
        } else {
            float density = getResources().getDisplayMetrics().density;
            LinearLayout row = null;

            for (int i = 0; i < matieres.size(); i++) {
                final Subject s = matieres.get(i);
                if (i % 2 == 0) {
                    row = new LinearLayout(this);
                    row.setOrientation(LinearLayout.HORIZONTAL);
                    LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                    );
                    rowParams.bottomMargin = Math.round(8 * density);
                    row.setLayoutParams(rowParams);
                    layoutListeMatieres.addView(row);
                }

                MaterialCardView card = new MaterialCardView(this);
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        1
                );
                int gap = Math.round(5 * density);
                params.setMargins(i % 2 == 0 ? 0 : gap, 0, i % 2 == 0 ? gap : 0, 0);
                card.setLayoutParams(params);
                card.setCardElevation(0);
                card.setRadius(18 * density);
                card.setStrokeWidth(0);
                card.setCardBackgroundColor(getColor(R.color.surface));

                LinearLayout content = new LinearLayout(this);
                content.setOrientation(LinearLayout.VERTICAL);
                content.setPadding(
                        Math.round(24 * density),
                        Math.round(18 * density),
                        Math.round(24 * density),
                        Math.round(18 * density)
                );

                TextView tvCode = new TextView(this);
                tvCode.setText(s.getCode());
                tvCode.setTextSize(12);
                tvCode.setTextColor(getColor(R.color.primary));
                tvCode.setTypeface(null, Typeface.BOLD);
                tvCode.setBackgroundResource(R.drawable.bg_course_code_chip);
                tvCode.setPadding(
                        Math.round(10 * density),
                        Math.round(5 * density),
                        Math.round(10 * density),
                        Math.round(5 * density)
                );
                content.addView(tvCode);

                TextView tvNom = new TextView(this);
                tvNom.setText(s.getName());
                tvNom.setTextSize(15);
                tvNom.setTextColor(getColor(R.color.text_primary));
                tvNom.setTypeface(null, Typeface.BOLD);
                LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );
                titleParams.topMargin = Math.round(10 * density);
                content.addView(tvNom, titleParams);

                TextView tvTeacher = new TextView(this);
                if (s.getTeacher() != null && !s.getTeacher().isEmpty()) {
                    tvTeacher.setText(s.getTeacher());
                    tvTeacher.setTextSize(13);
                    tvTeacher.setTextColor(getColor(R.color.text_secondary));
                    LinearLayout.LayoutParams teacherParams = new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                    );
                    teacherParams.topMargin = Math.round(5 * density);
                    content.addView(tvTeacher, teacherParams);
                }

                card.addView(content);
                card.setClickable(true);
                card.setFocusable(true);

                card.setOnClickListener(v -> {
                    Intent intent = new Intent(HomeActivity.this, AddSubjectActivity.class);
                    intent.putExtra("userId", currentUserId);
                    intent.putExtra("subjectId", s.getId());
                    startActivity(intent);
                });

                row.addView(card, params);
            }

            if (matieres.size() % 2 != 0 && row != null) {
                row.addView(new Space(this), new LinearLayout.LayoutParams(
                        0,
                        1,
                        1
                ));
            }
        }
    }

    private void chargerTaches() {
        if (currentUserId == -1) return;

        ArrayList<Task> tasks = dbHelper.getTachesParUser(currentUserId);
        if (tasks.isEmpty()) {
            tvTaskSummary.setText(R.string.aucune_tache);
        } else {
            tvTaskSummary.setText(getResources().getQuantityString(
                    R.plurals.task_count,
                    tasks.size(),
                    tasks.size()
            ));
        }
    }
}