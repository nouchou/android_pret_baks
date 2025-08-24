package com.example.myapplication;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;
import android.app.ProgressDialog;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.example.myapplication.config.ApiConfig;
import com.example.myapplication.util.VolleySingleton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class AddLoanActivity extends AppCompatActivity {
    private TextInputLayout numeroCompteLayout;
    private TextInputLayout nomClientLayout;
    private TextInputLayout nomBanqueLayout;
    private TextInputLayout montantLayout;
    private TextInputLayout datePretLayout;
    private TextInputLayout tauxPretLayout;

    private TextInputEditText numeroCompteEditText;
    private TextInputEditText nomClientEditText;
    private TextInputEditText nomBanqueEditText;
    private TextInputEditText montantEditText;
    private TextInputEditText datePretEditText;
    private TextInputEditText tauxPretEditText;
    private Button saveButton;
    private ProgressDialog progressDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_loan);

        // Initialisation des composants UI
        numeroCompteLayout = findViewById(R.id.numeroCompteLayout);
        nomClientLayout = findViewById(R.id.nomClientLayout);
        nomBanqueLayout = findViewById(R.id.nomBanqueLayout);
        montantLayout = findViewById(R.id.montantLayout);
        datePretLayout = findViewById(R.id.datePretLayout);
        tauxPretLayout = findViewById(R.id.tauxPretLayout);

        numeroCompteEditText = findViewById(R.id.numeroCompteEditText);
        nomClientEditText = findViewById(R.id.nomClientEditText);
        nomBanqueEditText = findViewById(R.id.nomBanqueEditText);
        montantEditText = findViewById(R.id.montantEditText);
        datePretEditText = findViewById(R.id.datePretEditText);
        tauxPretEditText = findViewById(R.id.tauxPretEditText);
        saveButton = findViewById(R.id.saveButton);

        // Initialisation du ProgressDialog
        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Enregistrement en cours...");
        progressDialog.setCancelable(false);

        saveButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (validateForm()) {
                    saveLoan();
                }
            }
        });

        // Configurer le DatePicker pour le champ date
        configureDatePicker();
    }

    private void configureDatePicker() {
        datePretEditText.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Créer un DatePickerDialog
                android.app.DatePickerDialog datePickerDialog = new android.app.DatePickerDialog(
                        AddLoanActivity.this,
                        (view, year, month, dayOfMonth) -> {
                            // Format de la date (YYYY-MM-DD)
                            String date = String.format(Locale.getDefault(), "%d-%02d-%02d",
                                    year, month + 1, dayOfMonth);
                            datePretEditText.setText(date);
                        },
                        java.util.Calendar.getInstance().get(java.util.Calendar.YEAR),
                        java.util.Calendar.getInstance().get(java.util.Calendar.MONTH),
                        java.util.Calendar.getInstance().get(java.util.Calendar.DAY_OF_MONTH)
                );
                datePickerDialog.show();
            }
        });
    }

    private boolean validateForm() {
        boolean isValid = true;

        // Validation du numéro de compte
        String numeroCompte = numeroCompteEditText.getText().toString().trim();
        if (numeroCompte.isEmpty()) {
            numeroCompteLayout.setError("Le numéro de compte est requis");
            isValid = false;
        } else {
            numeroCompteLayout.setError(null);
        }

        // Validation du nom du client
        String nomClient = nomClientEditText.getText().toString().trim();
        if (nomClient.isEmpty()) {
            nomClientLayout.setError("Le nom du client est requis");
            isValid = false;
        } else {
            nomClientLayout.setError(null);
        }

        // Validation du nom de la banque
        String nomBanque = nomBanqueEditText.getText().toString().trim();
        if (nomBanque.isEmpty()) {
            nomBanqueLayout.setError("Le nom de la banque est requis");
            isValid = false;
        } else {
            nomBanqueLayout.setError(null);
        }

        // Validation du montant
        String montant = montantEditText.getText().toString().trim();
        if (montant.isEmpty()) {
            montantLayout.setError("Le montant est requis");
            isValid = false;
        } else {
            try {
                double montantValue = Double.parseDouble(montant);
                if (montantValue <= 0) {
                    montantLayout.setError("Le montant doit être supérieur à 0");
                    isValid = false;
                } else {
                    montantLayout.setError(null);
                }
            } catch (NumberFormatException e) {
                montantLayout.setError("Veuillez entrer un montant valide");
                isValid = false;
            }
        }

        // Validation de la date
        String datePret = datePretEditText.getText().toString().trim();
        if (datePret.isEmpty()) {
            datePretLayout.setError("La date du prêt est requise");
            isValid = false;
        } else {
            // Vérification simple du format de date
            if (!datePret.matches("\\d{4}-\\d{2}-\\d{2}")) {
                datePretLayout.setError("Format de date invalide (YYYY-MM-DD)");
                isValid = false;
            } else {
                datePretLayout.setError(null);
            }
        }

        // Validation du taux
        String tauxPret = tauxPretEditText.getText().toString().trim();
        if (tauxPret.isEmpty()) {
            tauxPretLayout.setError("Le taux du prêt est requis");
            isValid = false;
        } else {
            try {
                double tauxValue = Double.parseDouble(tauxPret);
                if (tauxValue < 0) {
                    tauxPretLayout.setError("Le taux ne peut pas être négatif");
                    isValid = false;
                } else {
                    tauxPretLayout.setError(null);
                }
            } catch (NumberFormatException e) {
                tauxPretLayout.setError("Veuillez entrer un taux valide");
                isValid = false;
            }
        }

        return isValid;
    }

    private void saveLoan() {
        // Afficher le ProgressDialog
        progressDialog.show();

        final String numeroCompte = numeroCompteEditText.getText().toString().trim();
        final String nomClient = nomClientEditText.getText().toString().trim();
        final String nomBanque = nomBanqueEditText.getText().toString().trim();
        final String montant = montantEditText.getText().toString().trim();
        final String datePret = datePretEditText.getText().toString().trim();
        final String tauxPret = tauxPretEditText.getText().toString().trim();

        StringRequest stringRequest = new StringRequest(Request.Method.POST, ApiConfig.ADD_LOAN,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        progressDialog.dismiss();
                        if (response.contains("success")) {
                            Toast.makeText(AddLoanActivity.this, "Prêt ajouté avec succès", Toast.LENGTH_SHORT).show();
                            finish(); // Retourner à l'activité principale
                        } else {
                            Toast.makeText(AddLoanActivity.this, "Erreur lors de l'ajout: " + response, Toast.LENGTH_LONG).show();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        progressDialog.dismiss();
                        Toast.makeText(AddLoanActivity.this, "Erreur réseau: " + error.getMessage(), Toast.LENGTH_LONG).show();
                    }
                }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("numero_compte", numeroCompte);
                params.put("nom_client", nomClient);
                params.put("nom_banque", nomBanque);
                params.put("montant", montant);
                params.put("date_pret", datePret);
                params.put("taux_pret", tauxPret);
                return params;
            }
        };

        // Configuration du timeout
        stringRequest.setRetryPolicy(new DefaultRetryPolicy(
                10000, // 10 secondes de timeout
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        // Utiliser le singleton Volley pour gérer la file de requêtes
        VolleySingleton.getInstance(this).addToRequestQueue(stringRequest);
    }
}