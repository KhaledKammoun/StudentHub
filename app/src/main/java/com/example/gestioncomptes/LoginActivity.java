package com.example.gestioncomptes;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.database.sqlite.SQLiteException;
import android.os.Bundle;
import android.util.Log;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;

import com.google.android.material.textfield.TextInputLayout;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class LoginActivity extends AppCompatActivity {

    private final ExecutorService authExecutor = Executors.newSingleThreadExecutor();

    private EditText etEmail;
    private EditText etMdp;
    private Button btnConnexion;
    private TextView tvCreerCompte;
    private TextInputLayout fieldEmail;
    private TextInputLayout fieldMdp;
    private ProgressBar progressConnexion;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        WindowInsetsHelper.apply(this);

        if (SessionManager.getUserId(this) > 0) {
            startActivity(new Intent(this, HomeActivity.class));
            finish();
            return;
        }

        fieldEmail = findViewById(R.id.fieldEmail);
        fieldMdp = findViewById(R.id.fieldMdp);
        etEmail = fieldEmail.getEditText();
        etMdp = fieldMdp.getEditText();
        btnConnexion = findViewById(R.id.btnConnexion);
        tvCreerCompte = findViewById(R.id.tvCreerCompte);
        progressConnexion = findViewById(R.id.progressConnexion);
        fieldEmail.setHint(R.string.label_email);
        fieldEmail.setStartIconDrawable(R.drawable.ic_email);
        fieldMdp.setHint(R.string.label_mdp);
        fieldMdp.setStartIconDrawable(R.drawable.ic_lock);
        fieldMdp.setEndIconMode(TextInputLayout.END_ICON_PASSWORD_TOGGLE);
        fieldEmail.setPlaceholderText(getString(R.string.hint_email));
        fieldMdp.setPlaceholderText(getString(R.string.hint_mdp));
        etEmail.setHint(null);
        etMdp.setHint(null);
        InputStyleHelper.bind(fieldEmail);
        InputStyleHelper.bind(fieldMdp);
        TopBarHelper.setupTopLevel(this, getString(R.string.titre_connexion));
        boolean debugBuild =
                (getApplicationInfo().flags & ApplicationInfo.FLAG_DEBUGGABLE) != 0;
        TextView testAccount = findViewById(R.id.tvTestAccount);
        int testAccountResource = getResources().getIdentifier(
                "compte_test", "string", getPackageName()
        );
        if (debugBuild && testAccountResource != 0) {
            testAccount.setText(testAccountResource);
            testAccount.setVisibility(View.VISIBLE);
        } else {
            testAccount.setVisibility(View.GONE);
        }

        etEmail.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                clearFieldError(fieldEmail);
                clearFieldError(fieldMdp);
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {
            }
        });
        etMdp.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                clearFieldError(fieldEmail);
                clearFieldError(fieldMdp);
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {
            }
        });

        btnConnexion.setOnClickListener(v -> tenterConnexion());
        tvCreerCompte.setOnClickListener(v ->
                startActivity(new Intent(LoginActivity.this, RegisterActivity.class))
        );

        String message = getIntent().getStringExtra("msgInscription");
        if (message != null) {
            FeedbackHelper.show(this, message);
        }
    }

    private void tenterConnexion() {
        clearFieldError(fieldEmail);
        clearFieldError(fieldMdp);

        String email = etEmail.getText().toString().trim();
        String password = etMdp.getText().toString().trim();
        boolean hasError = false;

        if (email.isEmpty()) {
            showFieldError(fieldEmail, getString(R.string.err_email_requis));
            hasError = true;
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            showFieldError(fieldEmail, getString(R.string.err_email_invalide));
            hasError = true;
        }
        if (password.isEmpty()) {
            showFieldError(fieldMdp, getString(R.string.err_mdp_requis));
            hasError = true;
        }
        if (hasError) {
            return;
        }

        setLoading(true);
        authExecutor.execute(() -> {
            User user = null;
            int userId = -1;
            boolean databaseError = false;
            DatabaseHelper dbHelper = DatabaseHelper.getInstance(getApplicationContext());
            try {
                user = dbHelper.chercherParEmail(email);
                if (user != null && password.equals(user.getPassword())) {
                    userId = dbHelper.getUserIdByEmail(user.getEmail());
                } else {
                    user = null;
                }
            } catch (SQLiteException exception) {
                Log.e("LoginActivity", "Authentication request failed", exception);
                databaseError = true;
            }

            User authenticatedUser = user;
            int authenticatedUserId = userId;
            boolean hasDatabaseError = databaseError;
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                setLoading(false);
                if (hasDatabaseError) {
                    FeedbackHelper.show(this, getString(R.string.err_auth_indisponible));
                } else if (authenticatedUser == null || authenticatedUserId <= 0) {
                    showFieldError(fieldMdp, getString(R.string.err_identifiants_incorrects));
                } else {
                    SessionManager.saveSession(
                            this,
                            authenticatedUserId,
                            authenticatedUser.getEmail(),
                            authenticatedUser.getPrenom(),
                            authenticatedUser.getNom()
                    );

                    Intent intent = new Intent(LoginActivity.this, HomeActivity.class);
                    startActivity(intent);
                    finish();
                }
            });
        });
    }

    private void setLoading(boolean loading) {
        btnConnexion.setEnabled(!loading);
        progressConnexion.setVisibility(loading ? View.VISIBLE : View.GONE);
    }

    private void showFieldError(TextInputLayout field, String message) {
        InputStyleHelper.showError(field, message);
    }

    private void clearFieldError(TextInputLayout field) {
        InputStyleHelper.clearError(field);
    }

    @Override
    protected void onDestroy() {
        authExecutor.shutdownNow();
        super.onDestroy();
    }
}
