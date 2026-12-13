package com.example.gestioncomptes;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.database.sqlite.SQLiteException;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.text.InputType;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;

import com.google.android.material.textfield.TextInputLayout;

import java.security.GeneralSecurityException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class RegisterActivity extends AppCompatActivity {

    private final ExecutorService authExecutor = Executors.newSingleThreadExecutor();

    private EditText etNom;
    private EditText etPrenom;
    private EditText etEmail;
    private EditText etMdp;
    private EditText etConfMdp;
    private Button btnInscription;
    private TextView tvDejaCompte;
    private TextView tvPasswordStrength;
    private TextView tvPasswordMatch;
    private TextInputLayout fieldNom;
    private TextInputLayout fieldPrenom;
    private TextInputLayout fieldEmail;
    private TextInputLayout fieldMdp;
    private TextInputLayout fieldConfMdp;
    private ProgressBar progressInscription;
    private ProgressBar progressPasswordStrength;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);
        WindowInsetsHelper.apply(this);

        fieldNom = findViewById(R.id.fieldNom);
        fieldPrenom = findViewById(R.id.fieldPrenom);
        fieldEmail = findViewById(R.id.fieldEmail);
        fieldMdp = findViewById(R.id.fieldMdp);
        fieldConfMdp = findViewById(R.id.fieldConfMdp);
        etNom = fieldNom.getEditText();
        etPrenom = fieldPrenom.getEditText();
        etEmail = fieldEmail.getEditText();
        etMdp = fieldMdp.getEditText();
        etConfMdp = fieldConfMdp.getEditText();
        btnInscription = findViewById(R.id.btnInscription);
        tvDejaCompte = findViewById(R.id.tvDejaCompte);
        tvPasswordStrength = findViewById(R.id.tvPasswordStrength);
        tvPasswordMatch = findViewById(R.id.tvPasswordMatch);
        progressInscription = findViewById(R.id.progressInscription);
        progressPasswordStrength = findViewById(R.id.progressPasswordStrength);

        configureField(fieldNom, R.string.label_nom, R.string.hint_nom, 0);
        configureField(fieldPrenom, R.string.label_prenom, R.string.hint_prenom, 0);
        configureField(fieldEmail, R.string.label_email, R.string.hint_email_inscription,
                R.drawable.ic_email);
        configureField(fieldMdp, R.string.label_mdp, R.string.hint_mdp, R.drawable.ic_lock);
        configureField(fieldConfMdp, R.string.label_conf_mdp, R.string.hint_conf_mdp,
                R.drawable.ic_lock);
        fieldMdp.setEndIconMode(TextInputLayout.END_ICON_PASSWORD_TOGGLE);
        fieldConfMdp.setEndIconMode(TextInputLayout.END_ICON_PASSWORD_TOGGLE);
        etNom.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PERSON_NAME);
        etPrenom.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PERSON_NAME);
        etEmail.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        etMdp.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        etConfMdp.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        TopBarHelper.setup(this, getString(R.string.titre_inscription));

        etNom.addTextChangedListener(watcher(() -> clearFieldError(fieldNom)));
        etPrenom.addTextChangedListener(watcher(() -> clearFieldError(fieldPrenom)));
        etEmail.addTextChangedListener(watcher(() -> clearFieldError(fieldEmail)));
        etMdp.addTextChangedListener(watcher(() -> {
            clearFieldError(fieldMdp);
            updatePasswordStrength();
            updatePasswordMatch();
        }));
        etConfMdp.addTextChangedListener(watcher(this::updatePasswordMatch));

        btnInscription.setOnClickListener(v -> tenterInscription());
        tvDejaCompte.setOnClickListener(v -> finish());
    }

    private void configureField(
            TextInputLayout field,
            int label,
            int hint,
            int startIcon
    ) {
        field.setHint(label);
            field.setPlaceholderText(getString(hint));
            field.getEditText().setHint(null);
        if (startIcon != 0) {
            field.setStartIconDrawable(startIcon);
        }
        InputStyleHelper.bind(field);
    }

    private TextWatcher watcher(Runnable onTextChanged) {
        return new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                onTextChanged.run();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        };
    }

    private void tenterInscription() {
        resetChamps();

        String nom = etNom.getText().toString().trim();
        String prenom = etPrenom.getText().toString().trim();
        String email = DatabaseHelper.normalizeEmail(etEmail.getText().toString());
        String password = etMdp.getText().toString();
        String confirmation = etConfMdp.getText().toString();
        boolean hasError = false;

        if (!FormValidation.isRequired(nom)) {
            showFieldError(fieldNom, getString(R.string.err_nom_requis));
            hasError = true;
        } else if (!FormValidation.hasMinimumLength(nom, 2)) {
            showFieldError(fieldNom, getString(R.string.err_nom_court));
            hasError = true;
        }
        if (!FormValidation.isRequired(prenom)) {
            showFieldError(fieldPrenom, getString(R.string.err_prenom_requis));
            hasError = true;
        } else if (!FormValidation.hasMinimumLength(prenom, 2)) {
            showFieldError(fieldPrenom, getString(R.string.err_prenom_court));
            hasError = true;
        }
        if (!FormValidation.isRequired(email)) {
            showFieldError(fieldEmail, getString(R.string.err_email_requis));
            hasError = true;
        } else if (!FormValidation.isValidEmail(email)) {
            showFieldError(fieldEmail, getString(R.string.err_email_invalide));
            hasError = true;
        }
        if (!FormValidation.hasMinimumLength(password, 6)) {
            showFieldError(fieldMdp, getString(R.string.err_mdp_court));
            hasError = true;
        }
        if (!FormValidation.isRequired(confirmation)) {
            showFieldError(fieldConfMdp, getString(R.string.err_conf_mdp_requis));
            hasError = true;
        } else if (!FormValidation.passwordsMatch(password, confirmation)) {
            showFieldError(fieldConfMdp, getString(R.string.err_mdp_different));
            hasError = true;
        }
        if (hasError) {
            return;
        }

        setLoading(true);
        authExecutor.execute(() -> {
            int result = 0;
            DatabaseHelper dbHelper = DatabaseHelper.getInstance(getApplicationContext());
            try {
                if (dbHelper.chercherParEmail(email) != null) {
                    result = 1;
                } else {
                    String passwordHash = PasswordHasher.hash(password);
                    if (!dbHelper.insererUtilisateurHache(nom, prenom, email, passwordHash)) {
                        result = 2;
                    }
                }
            } catch (GeneralSecurityException | SQLiteException exception) {
                Log.e("RegisterActivity", "Account creation request failed", exception);
                result = 2;
            }

            int creationResult = result;
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                setLoading(false);
                if (creationResult == 1) {
                    showFieldError(fieldEmail, getString(R.string.err_email_existant));
                } else if (creationResult == 2) {
                    FeedbackHelper.show(this, getString(R.string.err_enregistrement));
                } else {
                    Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
                    intent.putExtra("msgInscription", getString(R.string.msg_inscription_reussie));
                    startActivity(intent);
                    finish();
                }
            });
        });
    }

    private void updatePasswordStrength() {
        String password = etMdp.getText().toString();
        if (password.isEmpty()) {
            progressPasswordStrength.setProgress(0);
            tvPasswordStrength.setVisibility(View.GONE);
            return;
        }

        int score = 0;
        if (password.length() >= 6) score++;
        if (password.length() >= 10) score++;
        if (password.matches(".*[a-z].*")) score++;
        if (password.matches(".*[A-Z].*")) score++;
        if (password.matches(".*[0-9].*")) score++;
        if (password.matches(".*[^A-Za-z0-9].*")) score++;

        int progress;
        int color;
        String strength;
        if (score <= 2) {
            progress = 25;
            color = R.color.danger;
            strength = getString(R.string.password_strength_weak);
        } else if (score <= 4) {
            progress = 60;
            color = R.color.warning;
            strength = getString(R.string.password_strength_medium);
        } else {
            progress = 100;
            color = R.color.success;
            strength = getString(R.string.password_strength_strong);
        }
        progressPasswordStrength.setProgress(progress);
        progressPasswordStrength.setProgressTintList(
                ColorStateList.valueOf(getColor(color))
        );
        tvPasswordStrength.setText(getString(R.string.password_strength_format, strength));
        tvPasswordStrength.setTextColor(getColor(color));
        tvPasswordStrength.setVisibility(View.VISIBLE);
    }

    private void updatePasswordMatch() {
        String password = etMdp.getText().toString();
        String confirmation = etConfMdp.getText().toString();
        tvPasswordMatch.setVisibility(View.GONE);

        if (confirmation.isEmpty()) {
            clearFieldError(fieldConfMdp);
        } else if (password.equals(confirmation)) {
            clearFieldError(fieldConfMdp);
            tvPasswordMatch.setText(R.string.password_match_success);
            tvPasswordMatch.setVisibility(View.VISIBLE);
        } else {
            showFieldError(fieldConfMdp, getString(R.string.err_mdp_different));
        }
    }

    private void setLoading(boolean loading) {
        btnInscription.setEnabled(!loading);
        progressInscription.setVisibility(loading ? View.VISIBLE : View.GONE);
    }

    private void showFieldError(TextInputLayout field, String message) {
        InputStyleHelper.showError(field, message);
    }

    private void clearFieldError(TextInputLayout field) {
        InputStyleHelper.clearError(field);
    }

    private void resetChamps() {
        clearFieldError(fieldNom);
        clearFieldError(fieldPrenom);
        clearFieldError(fieldEmail);
        clearFieldError(fieldMdp);
        clearFieldError(fieldConfMdp);
        tvPasswordMatch.setVisibility(View.GONE);
    }

    @Override
    protected void onDestroy() {
        authExecutor.shutdownNow();
        super.onDestroy();
    }
}
