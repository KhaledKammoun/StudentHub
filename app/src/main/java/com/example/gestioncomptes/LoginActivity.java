package com.example.gestioncomptes;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import com.google.android.material.card.MaterialCardView;

public class LoginActivity extends AppCompatActivity {

    private EditText etEmail, etMotDePasse;
    private Button btnConnexion;
    private TextView tvCreerCompte;

    private TextView tvMessageTop;
    private MaterialCardView cardTop;

    private TextView tvErrEmail, tvErrMdp;
    private MaterialCardView cardEmail, cardMdp;

    private static final int ROUGE = Color.parseColor("#C62828");
    private static final int VERT = Color.parseColor("#1B5E20");
    private static final int BLEU = Color.parseColor("#1976D2");
    private static final int BG_ROUGE = Color.parseColor("#FFEBEE");
    private static final int BG_BLEU = Color.parseColor("#E3F2FD");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etEmail = findViewById(R.id.etEmail);
        etMotDePasse = findViewById(R.id.etMotDePasse);
        btnConnexion = findViewById(R.id.btnConnexion);
        tvCreerCompte = findViewById(R.id.tvCreerCompte);
        tvMessageTop = findViewById(R.id.tvMessageTop);
        cardTop = findViewById(R.id.cardTop);
        tvErrEmail = findViewById(R.id.tvErrEmail);
        tvErrMdp = findViewById(R.id.tvErrMdp);
        cardEmail = findViewById(R.id.cardEmail);
        cardMdp = findViewById(R.id.cardMdp);

        cardTop.setVisibility(View.GONE);

        // TextWatcher UNIQUEMENT pour le bouton
        TextWatcher watcher = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) {
                verifierBouton();
            }
        };
        etEmail.addTextChangedListener(watcher);
        etMotDePasse.addTextChangedListener(watcher);
        verifierBouton();

        // Message de succès depuis inscription
        String msgInscription = getIntent().getStringExtra("msgInscription");
        if (msgInscription != null) {
            cardTop.setVisibility(View.VISIBLE);
            tvMessageTop.setText("✓ " + msgInscription);
            tvMessageTop.setTextColor(VERT);
            cardTop.setCardBackgroundColor(Color.parseColor("#E8F5E9"));
            cardTop.setStrokeColor(VERT);
        }

        btnConnexion.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                tenterConnexion();
            }
        });

        tvCreerCompte.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
            }
        });
    }

    private void verifierBouton() {
        boolean rempli = !etEmail.getText().toString().trim().isEmpty()
                && !etMotDePasse.getText().toString().trim().isEmpty();

        btnConnexion.setEnabled(rempli);
        if (rempli) {
            btnConnexion.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#2E7D32")));
            btnConnexion.setAlpha(1f);
        } else {
            btnConnexion.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#BDBDBD")));
            btnConnexion.setAlpha(0.7f);
        }
    }

    private void resetChamps() {
        cardEmail.setStrokeColor(BLEU);
        cardEmail.setCardBackgroundColor(BG_BLEU);
        tvErrEmail.setVisibility(View.GONE);

        cardMdp.setStrokeColor(BLEU);
        cardMdp.setCardBackgroundColor(BG_BLEU);
        tvErrMdp.setVisibility(View.GONE);

        cardTop.setVisibility(View.GONE);
    }

    private void erreurChamp(MaterialCardView card, TextView tvErr, String msg) {
        card.setStrokeColor(ROUGE);
        card.setCardBackgroundColor(BG_ROUGE);
        tvErr.setText("⚠ " + msg);
        tvErr.setTextColor(ROUGE);
        tvErr.setVisibility(View.VISIBLE);
    }

    private void tenterConnexion() {
        // Reset visuel avant validation
        resetChamps();

        String email = etEmail.getText().toString().trim();
        String mdp = etMotDePasse.getText().toString().trim();
        boolean aErreur = false;

        // Validation email au click
        if (!email.contains("@")) {
            erreurChamp(cardEmail, tvErrEmail, "L'e-mail doit contenir @");
            aErreur = true;
        } else if (!email.contains(".")) {
            erreurChamp(cardEmail, tvErrEmail, "L'e-mail doit contenir un point");
            aErreur = true;
        }

        if (aErreur) {
            afficherTop("Veuillez corriger les erreurs ci-dessous.", true);
            return;
        }

        // Logique de connexion
        User user = UserData.chercherParEmail(email);

        if (user == null) {
            erreurChamp(cardEmail, tvErrEmail, "Aucun compte trouvé");
            afficherTop("Aucun compte trouvé avec cet e-mail.", true);
            return;
        }

        if (!user.getMotDePasse().equals(mdp)) {
            erreurChamp(cardMdp, tvErrMdp, "Mot de passe incorrect");
            afficherTop("Mot de passe incorrect.", true);
            return;
        }

        // Succès
        Intent intent = new Intent(LoginActivity.this, HomeActivity.class);
        intent.putExtra("prenom", user.getPrenom());
        intent.putExtra("nom", user.getNom());
        intent.putExtra("email", user.getEmail());
        startActivity(intent);
        finish();
    }

    private void afficherTop(String message, boolean estErreur) {
        cardTop.setVisibility(View.VISIBLE);
        tvMessageTop.setText((estErreur ? "✗ " : "✓ ") + message);
        if (estErreur) {
            tvMessageTop.setTextColor(ROUGE);
            cardTop.setCardBackgroundColor(BG_ROUGE);
            cardTop.setStrokeColor(ROUGE);
        } else {
            tvMessageTop.setTextColor(VERT);
            cardTop.setCardBackgroundColor(Color.parseColor("#E8F5E9"));
            cardTop.setStrokeColor(VERT);
        }
    }
}