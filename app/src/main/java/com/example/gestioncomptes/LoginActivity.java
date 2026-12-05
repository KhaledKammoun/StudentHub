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

    private EditText etEmail, etMdp;
    private Button btnConnexion;
    private TextView tvCreerCompte;

    private TextView tvMessageTop;
    private MaterialCardView cardTop;

    private TextView tvErrEmail, tvErrMdp;
    private MaterialCardView cardEmail, cardMdp;

    private static final int ROUGE = Color.parseColor("#B42318");
    private static final int VERT = Color.parseColor("#157347");
    private static final int BLEU = Color.parseColor("#3659D9");
    private static final int BG_ROUGE = Color.parseColor("#FEF3F2");
    private static final int BG_BLEU = Color.parseColor("#F8FAFC");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        WindowInsetsHelper.apply(this);

        etEmail = findViewById(R.id.etEmail);
        etMdp = findViewById(R.id.etMdp);
        btnConnexion = findViewById(R.id.btnConnexion);
        tvCreerCompte = findViewById(R.id.tvCreerCompte);
        tvMessageTop = findViewById(R.id.tvMessageTop);
        cardTop = findViewById(R.id.cardTop);
        tvErrEmail = findViewById(R.id.tvErrEmail);
        tvErrMdp = findViewById(R.id.tvErrMdp);
        cardEmail = findViewById(R.id.cardEmail);
        cardMdp = findViewById(R.id.cardMdp);

        cardTop.setVisibility(View.GONE);

        TextWatcher watcher = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) { verifierBouton(); }
        };
        etEmail.addTextChangedListener(watcher);
        etMdp.addTextChangedListener(watcher);
        verifierBouton();

        // ✅ NOUVEAU : message de succès après inscription (en vert)
        String msg = getIntent().getStringExtra("msgInscription");
        if (msg != null) {
            cardTop.setVisibility(View.VISIBLE);
            tvMessageTop.setText("✓ " + msg);
            tvMessageTop.setTextColor(VERT);
            cardTop.setCardBackgroundColor(Color.parseColor("#EAF6EF"));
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
                && !etMdp.getText().toString().trim().isEmpty();
        btnConnexion.setEnabled(rempli);
        if (rempli) {
            btnConnexion.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#3659D9")));
            btnConnexion.setAlpha(1f);
        } else {
            btnConnexion.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#BDBDBD")));
            btnConnexion.setAlpha(0.7f);
        }
    }

    private void tenterConnexion() {
        cardEmail.setStrokeColor(BLEU);
        cardEmail.setCardBackgroundColor(BG_BLEU);
        tvErrEmail.setVisibility(View.GONE);
        cardMdp.setStrokeColor(BLEU);
        cardMdp.setCardBackgroundColor(BG_BLEU);
        tvErrMdp.setVisibility(View.GONE);
        cardTop.setVisibility(View.GONE);

        String email = etEmail.getText().toString().trim();
        String mdp = etMdp.getText().toString().trim();

        if (!email.contains("@") || !email.contains(".")) {
            erreurChamp(cardEmail, tvErrEmail, getString(R.string.err_email_invalide));
            afficherTop(getString(R.string.err_email_invalide), true);
            return;
        }

        DatabaseHelper dbHelper = new DatabaseHelper(LoginActivity.this);

        User user = dbHelper.chercherParEmail(email);

        if (user == null || !user.getPassword().equals(mdp)) {
            String err = getString(R.string.err_identifiants_incorrects);
            erreurChamp(cardEmail, tvErrEmail, err);
            erreurChamp(cardMdp, tvErrMdp, err);
            afficherTop(err, true);
            return;
        }

        int userId = dbHelper.getUserIdByEmail(user.getEmail());
        SessionManager.saveSession(this, userId, user.getEmail(), user.getPrenom(), user.getNom());

        Intent intent = new Intent(LoginActivity.this, HomeActivity.class);
        intent.putExtra("userId", userId);
        intent.putExtra("prenom", user.getPrenom());
        intent.putExtra("nom", user.getNom());
        intent.putExtra("email", user.getEmail());
        startActivity(intent);
        finish();
    }

    private void erreurChamp(MaterialCardView card, TextView tvErr, String msg) {
        card.setStrokeColor(ROUGE);
        card.setCardBackgroundColor(BG_ROUGE);
        tvErr.setText("⚠ " + msg);
        tvErr.setTextColor(ROUGE);
        tvErr.setVisibility(View.VISIBLE);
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
            cardTop.setCardBackgroundColor(Color.parseColor("#EAF6EF"));
            cardTop.setStrokeColor(VERT);
        }
    }
}