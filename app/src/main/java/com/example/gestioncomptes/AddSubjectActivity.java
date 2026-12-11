package com.example.gestioncomptes;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.textfield.TextInputLayout;

public class AddSubjectActivity extends AppCompatActivity {

    private EditText etNomMatiere, etCodeMatiere, etEnseignant, etDescription;
    private Button btnEnregistrer;
    private TextView tvAnnuler;
    private TextInputLayout fieldNom, fieldCode, fieldEnseignant, fieldDescription;

    private DatabaseHelper dbHelper;
    private int userId;
    private int subjectId = -1;
    private int courseColorIndex;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_subject);
        WindowInsetsHelper.apply(this);

        dbHelper = DatabaseHelper.getInstance(this);

        fieldNom = findViewById(R.id.fieldNomMatiere);
        fieldCode = findViewById(R.id.fieldCodeMatiere);
        fieldEnseignant = findViewById(R.id.fieldEnseignant);
        fieldDescription = findViewById(R.id.fieldDescription);
        etNomMatiere = fieldNom.getEditText();
        etCodeMatiere = fieldCode.getEditText();
        etEnseignant = fieldEnseignant.getEditText();
        etDescription = fieldDescription.getEditText();
        btnEnregistrer = findViewById(R.id.btnEnregistrerMatiere);
        tvAnnuler = findViewById(R.id.tvAnnuler);
        configureField(fieldNom, R.string.form_subject_name_required, R.string.hint_nom_matiere);
        configureField(fieldCode, R.string.form_subject_code_required, R.string.hint_code_matiere);
        configureField(fieldEnseignant, R.string.form_subject_teacher_optional,
                R.string.hint_enseignant);
        configureField(fieldDescription, R.string.form_description_optional,
                R.string.hint_description);
        clearErrorWhenEdited(etNomMatiere, fieldNom);
        clearErrorWhenEdited(etCodeMatiere, fieldCode);
        etNomMatiere.setInputType(android.text.InputType.TYPE_CLASS_TEXT
                | android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        etCodeMatiere.setInputType(android.text.InputType.TYPE_CLASS_TEXT
                | android.text.InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS);
        etEnseignant.setInputType(android.text.InputType.TYPE_CLASS_TEXT
                | android.text.InputType.TYPE_TEXT_VARIATION_PERSON_NAME
                | android.text.InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        etDescription.setInputType(android.text.InputType.TYPE_CLASS_TEXT
                | android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE
                | android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        etDescription.setSingleLine(false);
        etDescription.setGravity(android.view.Gravity.TOP | android.view.Gravity.START);
        etDescription.setMinHeight(getResources().getDimensionPixelSize(R.dimen.input_height_compact));
        TopBarHelper.setup(this, getString(R.string.titre_ajouter_matiere));

        userId = SessionManager.getUserId(this);
        if (userId <= 0) {
            Toast.makeText(this, R.string.err_session_utilisateur, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        courseColorIndex = dbHelper.getMatieresParUser(userId).size()
                % CourseColorUtils.PALETTE_SIZE;
        LinearLayout colorPicker = findViewById(R.id.courseColorPicker);
        CourseColorPicker.populate(this, colorPicker, courseColorIndex, selected ->
                courseColorIndex = selected);

        subjectId = getIntent().getIntExtra("subjectId", -1);

        if (subjectId != -1) {
            TopBarHelper.setTitle(this, getString(R.string.titre_modifier_matiere));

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
            courseColorIndex = s.getColorIndex();
            CourseColorPicker.populate(this, colorPicker, courseColorIndex, selected ->
                    courseColorIndex = selected);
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

    private void configureField(TextInputLayout field, int label, int hint) {
        field.setHint(label);
        field.setPlaceholderText(getString(hint));
        field.getEditText().setHint(null);
        InputStyleHelper.bind(field);
    }

    private void clearErrorWhenEdited(EditText input, TextInputLayout field) {
        input.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                InputStyleHelper.clearError(field);
            }

            @Override
            public void afterTextChanged(Editable s) {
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
            InputStyleHelper.showError(fieldNom, getString(R.string.err_nom_matiere));
            aErreur = true;
        }
        if (code.isEmpty()) {
            InputStyleHelper.showError(fieldCode, getString(R.string.err_code_matiere));
            aErreur = true;
        }

        if (aErreur) {
            return;
        }

        if (userId <= 0) {
            afficherTop(getString(R.string.err_session_utilisateur));
            return;
        }

        boolean succes;
        int messageSucces;

        if (subjectId == -1) {
            Subject nouvelle = new Subject(-1, nom, code, enseignant, desc, userId, 0, courseColorIndex);
            succes = dbHelper.insererMatiere(nouvelle);
            messageSucces = R.string.msg_matiere_ajoutee;
        } else {
            Subject modifiee = new Subject(
                    subjectId, nom, code, enseignant, desc, userId, 0, courseColorIndex
            );
            succes = dbHelper.modifierMatiere(modifiee);
            messageSucces = R.string.msg_matiere_modifiee;
        }

        if (succes) {
            Intent result = new Intent().putExtra(FeedbackHelper.EXTRA_MESSAGE, getString(messageSucces));
            setResult(RESULT_OK, result);
            finish();
        } else {
            afficherTop(getString(R.string.err_enregistrement));
        }
    }

    private void resetChamps() {
        InputStyleHelper.clearError(fieldNom);
        InputStyleHelper.clearError(fieldCode);
    }

    private void afficherTop(String message) {
        FeedbackHelper.show(this, message);
    }
}