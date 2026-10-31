package com.example.gestioncomptes;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

public class HomeActivity extends AppCompatActivity {

    private TextView tvBienvenue, tvEmail;
    private Button btnDeconnexion;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        tvBienvenue = findViewById(R.id.tvBienvenue);
        tvEmail = findViewById(R.id.tvEmail);
        btnDeconnexion = findViewById(R.id.btnDeconnexion);

        // Récupérer les données envoyées par LoginActivity
        String prenom = getIntent().getStringExtra("prenom");
        String email = getIntent().getStringExtra("email");

        // getString(R.string.bienvenue) = "Bienvenue" en FR, "Welcome" en EN
        tvBienvenue.setText(getString(R.string.bienvenue) + ", " + prenom + " !");
        tvEmail.setText(email);

        btnDeconnexion.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(HomeActivity.this, LoginActivity.class));
                finish();
            }
        });
    }

    @Override
    public void onBackPressed() {
        // Bloquer le retour arrière
    }
}