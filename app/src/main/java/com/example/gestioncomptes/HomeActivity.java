package com.example.gestioncomptes;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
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

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                // Bloquer le retour arrière
            }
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
            for (final Subject s : matieres) {
                MaterialCardView card = new MaterialCardView(this);
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );
                float density = getResources().getDisplayMetrics().density;
                params.setMargins(0, 0, 0, Math.round(8 * density));
                card.setLayoutParams(params);
                card.setCardElevation(0);
                card.setRadius(18 * density);
                card.setStrokeColor(getColor(R.color.outline));
                card.setStrokeWidth(Math.round(density));
                card.setCardBackgroundColor(getColor(R.color.surface));

                LinearLayout content = new LinearLayout(this);
                content.setOrientation(LinearLayout.VERTICAL);
                content.setPadding(
                        Math.round(24 * density),
                        Math.round(20 * density),
                        Math.round(24 * density),
                        Math.round(20 * density)
                );

                TextView tvNom = new TextView(this);
                tvNom.setText(s.getName() + " (" + s.getCode() + ")");
                tvNom.setTextSize(16);
                tvNom.setTextColor(getColor(R.color.text_primary));
                tvNom.setTypeface(null, Typeface.BOLD);

                TextView tvTeacher = new TextView(this);
                if (s.getTeacher() != null && !s.getTeacher().isEmpty()) {
                    tvTeacher.setText(s.getTeacher());
                    tvTeacher.setTextSize(13);
                    tvTeacher.setTextColor(getColor(R.color.text_secondary));
                }

                content.addView(tvNom);
                if (s.getTeacher() != null && !s.getTeacher().isEmpty()) {
                    content.addView(tvTeacher);
                }

                card.addView(content);

                card.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        Intent intent = new Intent(HomeActivity.this, AddSubjectActivity.class);
                        intent.putExtra("userId", currentUserId);
                        intent.putExtra("subjectId", s.getId());
                        startActivity(intent);
                    }
                });

                layoutListeMatieres.addView(card);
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