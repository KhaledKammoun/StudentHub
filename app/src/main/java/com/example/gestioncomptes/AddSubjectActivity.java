package com.example.gestioncomptes;

import androidx.appcompat.app.AppCompatActivity;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.card.MaterialCardView;

public class AddSubjectActivity extends AppCompatActivity {

    private EditText etNomMatiere, etCodeMatiere, etEnseignant, etDescription;
    private Button btnEnregistrer;
    private TextView tvTitre, tvAnnuler;
    private MaterialCardView cardTop, cardNom, cardCode;
    private TextView tvMessageTop, tvErrNom, tvErrCode;

    private static final int ROUGE = Color.parseColor("#B42318");
    private static final int BG_ROUGE = Color.parseColor("#FEF3F2");
    private static final int BLEU = Color.parseColor("#3659D9");
    private static final int BG_BLEU = Color.parseColor("#F8FAFC");

    private DatabaseHelper dbHelper;
    private int userId;
    private int subjectId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_subject);
        WindowInsetsHelper.apply(this);

        dbHelper = new DatabaseHelper(this);

        tvTitre = findViewById(R.id.tvTitreMatiere);
        etNomMatiere = findViewById(R.id.etNomMatiere);
        etCodeMatiere = findViewById(R.id.etCodeMatiere);
        etEnseignant = findViewById(R.id.etEnseignant);
        etDescription = findViewById(R.id.etDescription);
        btnEnregistrer = findViewById(R.id.btnEnregistrerMatiere);
        tvAnnuler = findViewById(R.id.tvAnnuler);
        cardTop = findViewById(R.id.cardTop);
        tvMessageTop = findViewById(R.id.tvMessageTop);
        cardNom = findViewById(R.id.cardNom);
        cardCode = findViewById(R.id.cardCode);
        tvErrNom = findViewById(R.id.tvErrNom);
        tvErrCode = findViewById(R.id.tvErrCode);
        findViewById(R.id.btnRetourMatiere).setOnClickListener(v -> finish());

        userId = getIntent().getIntExtra("userId", -1);
        if (userId <= 0) {
            Toast.makeText(this, R.string.err_session_utilisateur, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        subjectId = getIntent().getIntExtra("subjectId", -1);

        if (subjectId != -1) {
            tvTitre.setText(R.string.titre_modifier_matiere);

            Subject s = dbHelper.getMatiereParId(subjectId, userId);
            if (s == null || s.getUserId() != userId) {
                Toast.makeText(this, R.string.err_matiere_introuvable, Toast.LENGTH_SHORT).show();
                finish();
                return;
            }

            etNomMatiere.setText(s.getName());
            etCodeMatiere.setText(s.getCode());
            etEnseignant.setText(s.getTeacher());
            etDescription.setText(s.getDescription());
        }

        btnEnregistrer.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                enregistrer();
            }
        });

        tvAnnuler.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    private void enregistrer() {
        resetChamps();

        String nom = etNomMatiere.getText().toString().trim();
        String code = etCodeMatiere.getText().toString().trim();
        String enseignant = etEnseignant.getText().toString().trim();
        String desc = etDescription.getText().toString().trim();

        boolean aErreur = false;

        if (nom.isEmpty()) {
            erreurChamp(cardNom, tvErrNom, getString(R.string.err_nom_matiere));
            aErreur = true;
        }
        if (code.isEmpty()) {
            erreurChamp(cardCode, tvErrCode, getString(R.string.err_code_matiere));
            aErreur = true;
        }

        if (aErreur) {
            afficherTop(getString(R.string.err_champs_vides));
            return;
        }

        if (userId <= 0) {
            afficherTop(getString(R.string.err_session_utilisateur));
            return;
        }

        boolean succes;
        int messageSucces;

        if (subjectId == -1) {
            Subject nouvelle = new Subject(nom, code, enseignant, desc, userId);
            succes = dbHelper.insererMatiere(nouvelle);
            messageSucces = R.string.msg_matiere_ajoutee;
        } else {
            Subject modifiee = new Subject(subjectId, nom, code, enseignant, desc, userId);
            succes = dbHelper.modifierMatiere(modifiee);
            messageSucces = R.string.msg_matiere_modifiee;
        }

        if (succes) {
            Toast.makeText(this, messageSucces, Toast.LENGTH_SHORT).show();
            finish();
        } else {
            afficherTop(getString(R.string.err_enregistrement));
        }
    }

    private void resetChamps() {
        cardNom.setStrokeColor(BLEU);
        cardNom.setCardBackgroundColor(BG_BLEU);
        tvErrNom.setVisibility(View.GONE);

        cardCode.setStrokeColor(BLEU);
        cardCode.setCardBackgroundColor(BG_BLEU);
        tvErrCode.setVisibility(View.GONE);

        cardTop.setVisibility(View.GONE);
    }

    private void erreurChamp(MaterialCardView card, TextView tvErr, String msg) {
        card.setStrokeColor(ROUGE);
        card.setCardBackgroundColor(BG_ROUGE);
        tvErr.setText("⚠ " + msg);
        tvErr.setVisibility(View.VISIBLE);
    }

    private void afficherTop(String message) {
        tvMessageTop.setText("✗ " + message);
        cardTop.setVisibility(View.VISIBLE);
    }
}