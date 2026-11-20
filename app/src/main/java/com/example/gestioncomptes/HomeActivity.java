package com.example.gestioncomptes;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.graphics.Color;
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
    private Button btnDeconnexion, btnAjouterMatiere;
    private LinearLayout layoutListeMatieres;
    private MaterialCardView cardAucuneMatiere;

    private DatabaseHelper dbHelper;
    private String emailUtilisateur;
    private int currentUserId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        dbHelper = new DatabaseHelper(this);

        tvBienvenue = findViewById(R.id.tvBienvenue);
        tvEmail = findViewById(R.id.tvEmail);
        btnDeconnexion = findViewById(R.id.btnDeconnexion);
        btnAjouterMatiere = findViewById(R.id.btnAjouterMatiere);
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
                params.setMargins(0, 0, 0, 16);
                card.setLayoutParams(params);
                card.setCardElevation(2);
                card.setRadius(12);
                card.setStrokeColor(Color.parseColor("#1976D2"));
                card.setStrokeWidth(2);
                card.setCardBackgroundColor(Color.parseColor("#FFFFFF"));

                LinearLayout content = new LinearLayout(this);
                content.setOrientation(LinearLayout.VERTICAL);
                content.setPadding(24, 20, 24, 20);

                TextView tvNom = new TextView(this);
                tvNom.setText(s.getName() + " (" + s.getCode() + ")");
                tvNom.setTextSize(16);
                tvNom.setTextColor(Color.parseColor("#0D47A1"));
                tvNom.setTypeface(null, Typeface.BOLD);

                TextView tvTeacher = new TextView(this);
                if (s.getTeacher() != null && !s.getTeacher().isEmpty()) {
                    tvTeacher.setText(s.getTeacher());
                    tvTeacher.setTextSize(13);
                    tvTeacher.setTextColor(Color.parseColor("#455A64"));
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
}