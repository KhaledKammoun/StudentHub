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

public class RegisterActivity extends AppCompatActivity {

    private EditText etNom, etPrenom, etEmail, etMdp, etConfMdp;
    private Button btnInscription;
    private TextView tvDejaCompte;

    private TextView tvMessageTop;
    private MaterialCardView cardTop;

    private TextView tvErrNom, tvErrPrenom, tvErrEmail, tvErrMdp, tvErrConfMdp;
    private MaterialCardView cardNom, cardPrenom, cardEmail, cardMdp, cardConfMdp;

    private static final int ROUGE = Color.parseColor("#C62828");
    private static final int VERT = Color.parseColor("#1B5E20");
    private static final int BLEU = Color.parseColor("#1976D2");
    private static final int BG_ROUGE = Color.parseColor("#FFEBEE");
    private static final int BG_BLEU = Color.parseColor("#E3F2FD");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        etNom = findViewById(R.id.etNom);
        etPrenom = findViewById(R.id.etPrenom);
        etEmail = findViewById(R.id.etEmail);
        etMdp = findViewById(R.id.etMdp);
        etConfMdp = findViewById(R.id.etConfMdp);
        btnInscription = findViewById(R.id.btnInscription);
        tvDejaCompte = findViewById(R.id.tvDejaCompte);

        tvMessageTop = findViewById(R.id.tvMessageTop);
        cardTop = findViewById(R.id.cardTop);

        tvErrNom = findViewById(R.id.tvErrNom);
        tvErrPrenom = findViewById(R.id.tvErrPrenom);
        tvErrEmail = findViewById(R.id.tvErrEmail);
        tvErrMdp = findViewById(R.id.tvErrMdp);
        tvErrConfMdp = findViewById(R.id.tvErrConfMdp);

        cardNom = findViewById(R.id.cardNom);
        cardPrenom = findViewById(R.id.cardPrenom);
        cardEmail = findViewById(R.id.cardEmail);
        cardMdp = findViewById(R.id.cardMdp);
        cardConfMdp = findViewById(R.id.cardConfMdp);

        cardTop.setVisibility(View.GONE);

        // TextWatcher UNIQUEMENT pour activer/désactiver le bouton (pas de validation)
        TextWatcher watcher = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) {
                verifierBouton();
            }
        };
        etNom.addTextChangedListener(watcher);
        etPrenom.addTextChangedListener(watcher);
        etEmail.addTextChangedListener(watcher);
        etMdp.addTextChangedListener(watcher);
        etConfMdp.addTextChangedListener(watcher);

        verifierBouton();

        btnInscription.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                tenterInscription();
            }
        });

        tvDejaCompte.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    // ==================== VALIDATION (appelée UNIQUEMENT au clic) ====================

    private boolean validerTousLesChamps() {
        boolean toutOk = true;

        // Nom
        String nom = etNom.getText().toString().trim();
        if (nom.length() < 2) {
            erreurChamp(cardNom, tvErrNom, "Le nom doit contenir au moins 2 caractères");
            toutOk = false;
        } else {
            okChamp(cardNom, tvErrNom);
        }

        // Prénom
        String prenom = etPrenom.getText().toString().trim();
        if (prenom.length() < 2) {
            erreurChamp(cardPrenom, tvErrPrenom, "Le prénom doit contenir au moins 2 caractères");
            toutOk = false;
        } else {
            okChamp(cardPrenom, tvErrPrenom);
        }

        // E-mail
        String email = etEmail.getText().toString().trim();
        if (!email.contains("@")) {
            erreurChamp(cardEmail, tvErrEmail, "L'e-mail doit contenir le symbole @");
            toutOk = false;
        } else if (!email.contains(".")) {
            erreurChamp(cardEmail, tvErrEmail, "L'e-mail doit contenir un point (ex: .com)");
            toutOk = false;
        } else if (email.indexOf("@") > email.lastIndexOf(".")) {
            erreurChamp(cardEmail, tvErrEmail, "Format invalide (ex: nom@domaine.com)");
            toutOk = false;
        } else {
            okChamp(cardEmail, tvErrEmail);
        }

        // Mot de passe fort
        String mdp = etMdp.getText().toString();
        if (mdp.length() < 6) {
            erreurChamp(cardMdp, tvErrMdp, "Minimum 6 caractères requis");
            toutOk = false;
        } else if (!contientMajuscule(mdp)) {
            erreurChamp(cardMdp, tvErrMdp, "Ajoutez au moins une majuscule (A-Z)");
            toutOk = false;
        } else if (!contientMinuscule(mdp)) {
            erreurChamp(cardMdp, tvErrMdp, "Ajoutez au moins une minuscule (a-z)");
            toutOk = false;
        } else if (!contientChiffre(mdp)) {
            erreurChamp(cardMdp, tvErrMdp, "Ajoutez au moins un chiffre (0-9)");
            toutOk = false;
        } else {
            okChamp(cardMdp, tvErrMdp);
        }

        // Confirmation
        String conf = etConfMdp.getText().toString();
        if (!conf.equals(mdp)) {
            erreurChamp(cardConfMdp, tvErrConfMdp, "Les mots de passe ne correspondent pas");
            toutOk = false;
        } else {
            okChamp(cardConfMdp, tvErrConfMdp);
        }

        return toutOk;
    }

    // ==================== MOT DE PASSE FORT ====================

    private boolean contientMajuscule(String s) {
        for (char c : s.toCharArray()) {
            if (Character.isUpperCase(c)) return true;
        }
        return false;
    }

    private boolean contientMinuscule(String s) {
        for (char c : s.toCharArray()) {
            if (Character.isLowerCase(c)) return true;
        }
        return false;
    }

    private boolean contientChiffre(String s) {
        for (char c : s.toCharArray()) {
            if (Character.isDigit(c)) return true;
        }
        return false;
    }

    // ==================== STYLES ====================

    private void erreurChamp(MaterialCardView card, TextView tvErr, String message) {
        card.setStrokeColor(ROUGE);
        card.setCardBackgroundColor(BG_ROUGE);
        tvErr.setText("⚠ " + message);
        tvErr.setTextColor(ROUGE);
        tvErr.setVisibility(View.VISIBLE);
    }

    private void okChamp(MaterialCardView card, TextView tvErr) {
        card.setStrokeColor(BLEU);
        card.setCardBackgroundColor(BG_BLEU);
        tvErr.setVisibility(View.GONE);
    }

    private void resetTousLesChamps() {
        okChamp(cardNom, tvErrNom);
        okChamp(cardPrenom, tvErrPrenom);
        okChamp(cardEmail, tvErrEmail);
        okChamp(cardMdp, tvErrMdp);
        okChamp(cardConfMdp, tvErrConfMdp);
        cardTop.setVisibility(View.GONE);
    }

    // ==================== BOUTON ====================

    private void verifierBouton() {
        boolean tousRemplis = !etNom.getText().toString().trim().isEmpty()
                && !etPrenom.getText().toString().trim().isEmpty()
                && !etEmail.getText().toString().trim().isEmpty()
                && !etMdp.getText().toString().isEmpty()
                && !etConfMdp.getText().toString().isEmpty();

        btnInscription.setEnabled(tousRemplis);
        if (tousRemplis) {
            btnInscription.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#2E7D32")));
            btnInscription.setAlpha(1f);
        } else {
            btnInscription.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#BDBDBD")));
            btnInscription.setAlpha(0.7f);
        }
    }

    // ==================== INSCRIPTION ====================

    private void tenterInscription() {
        // Reset visuel avant validation
        resetTousLesChamps();

        // Validation au clic uniquement
        boolean valide = validerTousLesChamps();

        if (!valide) {
            afficherTop("Veuillez corriger les erreurs ci-dessous.", true);
            return;
        }

        String email = etEmail.getText().toString().trim();

        if (UserData.chercherParEmail(email) != null) {
            erreurChamp(cardEmail, tvErrEmail, "Cet e-mail est déjà utilisé");
            afficherTop("Cet e-mail est déjà utilisé par un autre compte.", true);
            return;
        }

        // Succès
        String nom = etNom.getText().toString().trim();
        String prenom = etPrenom.getText().toString().trim();
        String mdp = etMdp.getText().toString();

        UserData.ajouter(new User(nom, prenom, email, mdp));

        Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
        intent.putExtra("msgInscription", "Compte créé avec succès ! Connectez-vous.");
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