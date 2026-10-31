
package com.example.gestioncomptes;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    private EditText etNb1;
    private EditText etNb2;
    private Button btnSubmit;
    private TextView tvResultat;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etNb1 = findViewById(R.id.nb1);
        etNb2 = findViewById(R.id.nb2);
        btnSubmit = findViewById(R.id.btn_submit);
        tvResultat = findViewById(R.id.tv_resultat);

        btnSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                comparerNombres();
            }
        });
    }

    private void comparerNombres() {
        String str1 = etNb1.getText().toString().trim();
        String str2 = etNb2.getText().toString().trim();

        etNb1.setError(null);
        etNb2.setError(null);
        tvResultat.setText("");

        if (str1.isEmpty() && str2.isEmpty()) {
            etNb1.setError("Champ obligatoire");
            etNb2.setError("Champ obligatoire");
            Toast.makeText(this, "Veuillez remplir les deux champs !",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (str1.isEmpty()) {
            etNb1.setError("Veuillez saisir le premier nombre");
            Toast.makeText(this, "Nombre 1 manquant",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (str2.isEmpty()) {
            etNb2.setError("Veuillez saisir le deuxième nombre");
            Toast.makeText(this, "Nombre 2 manquant",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            double n1 = Double.parseDouble(str1);
            double n2 = Double.parseDouble(str2);

            String resultat;

            if (n1 > n2) {
                resultat = "Le plus grand nombre est : " + str1;
            } else if (n2 > n1) {
                resultat = "Le plus grand nombre est : " + str2;
            } else {
                resultat = "Les deux nombres sont égaux";
            }

            tvResultat.setText(resultat);

            Toast.makeText(this, resultat, Toast.LENGTH_LONG).show();

        } catch (NumberFormatException e) {
            Toast.makeText(this, "Veuillez entrer des nombres valides",
                    Toast.LENGTH_SHORT).show();
        }
    }
}
