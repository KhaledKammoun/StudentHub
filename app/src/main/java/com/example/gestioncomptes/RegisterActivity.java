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

    private static final int ROUGE = Color.parseColor("#B42318");
    private static final int VERT = Color.parseColor("#157347");
    private static final int BLEU = Color.parseColor("#3659D9");
    private static final int BG_ROUGE = Color.parseColor("#FEF3F2");
    private static final int BG_BLEU = Color.parseColor("#F8FAFC");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);
        WindowInsetsHelper.apply(this);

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

        TextWatcher watcher = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) { verifierBouton(); }
        };
        etNom.addTextChangedListener(watcher);
        etPrenom.addTextChangedListener(watcher);
        etEmail.addTextChangedListener(watcher);
        etMdp.addTextChangedListener(watcher);
        etConfMdp.addTextChangedListener(watcher);
        verifierBouton();

        btnInscription.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) { tenterInscription(); }
        });

        tvDejaCompte.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) { finish(); }
        });
    }

    private void verifierBouton() {
        boolean tousRemplis = !etNom.getText().toString().trim().isEmpty()
                && !etPrenom.getText().toString().trim().isEmpty()
                && !etEmail.getText().toString().trim().isEmpty()
                && !etMdp.getText().toString().isEmpty()
                && !etConfMdp.getText().toString().isEmpty();
        btnInscription.setEnabled(tousRemplis);
        if (tousRemplis) {
            btnInscription.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#3659D9")));
            btnInscription.setAlpha(1f);
        } else {
            btnInscription.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#BDBDBD")));
            btnInscription.setAlpha(0.7f);
        }
    }

    private void tenterInscription() {
        resetChamps();

        String nom = etNom.getText().toString().trim();
        String prenom = etPrenom.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String mdp = etMdp.getText().toString();
        String confMdp = etConfMdp.getText().toString();
        boolean aErreur = false;

        if (nom.length() < 2) {
            erreurChamp(cardNom, tvErrNom, getString(R.string.err_champs_vides));
            aErreur = true;
        }
        if (prenom.length() < 2) {
            erreurChamp(cardPrenom, tvErrPrenom, getString(R.string.err_champs_vides));
            aErreur = true;
        }
        if (!email.contains("@") || !email.contains(".")) {
            erreurChamp(cardEmail, tvErrEmail, getString(R.string.err_email_invalide));
            aErreur = true;
        }
        if (mdp.length() < 6) {
            erreurChamp(cardMdp, tvErrMdp, getString(R.string.err_mdp_court));
            aErreur = true;
        }
        if (!mdp.equals(confMdp)) {
            erreurChamp(cardConfMdp, tvErrConfMdp, getString(R.string.err_mdp_different));
            aErreur = true;
        }

        if (aErreur) {
            afficherTop(getString(R.string.err_champs_vides), true);
            return;
        }

        DatabaseHelper dbHelper = new DatabaseHelper(RegisterActivity.this);

        if (dbHelper.chercherParEmail(email) != null) {
            erreurChamp(cardEmail, tvErrEmail, getString(R.string.err_email_existant));
            afficherTop(getString(R.string.err_email_existant), true);
            return;
        }

        boolean succes = dbHelper.insererUtilisateur(nom, prenom, email, mdp);
        if (succes) {
            Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
            intent.putExtra("msgInscription", getString(R.string.msg_inscription_reussie));
            startActivity(intent);
            finish();
        } else {
            afficherTop(getString(R.string.err_email_existant), true);
        }
    }

    private void erreurChamp(MaterialCardView card, TextView tvErr, String msg) {
        card.setStrokeColor(ROUGE);
        card.setCardBackgroundColor(BG_ROUGE);
        tvErr.setText("⚠ " + msg);
        tvErr.setTextColor(ROUGE);
        tvErr.setVisibility(View.VISIBLE);
    }

    private void resetChamps() {
        MaterialCardView[] cards = {cardNom, cardPrenom, cardEmail, cardMdp, cardConfMdp};
        TextView[] errs = {tvErrNom, tvErrPrenom, tvErrEmail, tvErrMdp, tvErrConfMdp};
        for (int i = 0; i < cards.length; i++) {
            cards[i].setStrokeColor(BLEU);
            cards[i].setCardBackgroundColor(BG_BLEU);
            errs[i].setVisibility(View.GONE);
        }
        cardTop.setVisibility(View.GONE);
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