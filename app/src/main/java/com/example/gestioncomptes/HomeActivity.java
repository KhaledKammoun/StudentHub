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
        String nom = getIntent().getStringExtra("nom");
        String email = getIntent().getStringExtra("email");

        tvBienvenue.setText("Bienvenue, " + prenom + " !");
        tvEmail.setText(email);

        // Bouton Déconnexion
        btnDeconnexion.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(HomeActivity.this, LoginActivity.class);
                startActivity(intent);
                finish(); // Fermer Home pour ne pas y revenir
            }
        });
    }

    // Empêcher le retour arrière vers Login
    @Override
    public void onBackPressed() {
        // Ne rien faire : l'utilisateur doit se déconnecter
    }
}