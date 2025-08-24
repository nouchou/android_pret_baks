package com.example.myapplication;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;
import android.app.ProgressDialog;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.example.myapplication.config.ApiConfig;
import com.example.myapplication.model.Loan;
import com.example.myapplication.util.NetworkUtils;
import com.example.myapplication.util.VolleySingleton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class EditLoanActivity extends AppCompatActivity {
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
    private Button updateButton;

    private Loan currentLoan;
    private ProgressDialog progressDialog;
    private static final String REQUEST_TAG = "EDIT_LOAN_REQUEST";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_loan);

        // Configuration de la Toolbar
        @SuppressLint({"MissingInflatedId", "LocalSuppress"}) Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Modifier un prêt");
        }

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
        updateButton = findViewById(R.id.updateButton);

        // Initialisation du ProgressDialog
        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Mise à jour en cours...");
        progressDialog.setCancelable(false);

        // Récupérer le prêt à éditer
        currentLoan = (Loan) getIntent().getSerializableExtra("loan");
        if (currentLoan == null) {
            Toast.makeText(this, "Erreur: Aucun prêt à éditer", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Pré-remplir les champs avec les données du prêt
        numeroCompteEditText.setText(currentLoan.getNumeroCompte());
        nomClientEditText.setText(currentLoan.getNomClient());
        nomBanqueEditText.setText(currentLoan.getNomBanque());
        montantEditText.setText(String.valueOf(currentLoan.getMontant()));
        datePretEditText.setText(currentLoan.getDatePret());
        tauxPretEditText.setText(String.valueOf(currentLoan.getTauxPret()));

        // Configuration du DatePicker pour le champ date
        configureDatePicker();

        // Le numéro de compte ne devrait pas être modifiable car il sert d'identifiant
        numeroCompteEditText.setEnabled(false);

        updateButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (validateForm()) {
                    updateLoan();
                }
            }
        });
    }

    private void configureDatePicker() {
        datePretEditText.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Analyser la date existante
                String[] dateComponents = currentLoan.getDatePret().split("-");
                int year, month, day;

                try {
                    year = Integer.parseInt(dateComponents[0]);
                    month = Integer.parseInt(dateComponents[1]) - 1; // Les mois commencent à 0
                    day = Integer.parseInt(dateComponents[2]);
                } catch (Exception e) {
                    // En cas d'erreur, utiliser la date actuelle
                    java.util.Calendar cal = java.util.Calendar.getInstance();
                    year = cal.get(java.util.Calendar.YEAR);
                    month = cal.get(java.util.Calendar.MONTH);
                    day = cal.get(java.util.Calendar.DAY_OF_MONTH);
                }

                // Créer un DatePickerDialog
                android.app.DatePickerDialog datePickerDialog = new android.app.DatePickerDialog(
                        EditLoanActivity.this,
                        (view, selectedYear, selectedMonth, selectedDayOfMonth) -> {
                            // Format de la date (YYYY-MM-DD)
                            String date = String.format(Locale.getDefault(), "%d-%02d-%02d",
                                    selectedYear, selectedMonth + 1, selectedDayOfMonth);
                            datePretEditText.setText(date);
                        },
                        year, month, day
                );
                datePickerDialog.show();
            }
        });
    }

    private boolean validateForm() {
        boolean isValid = true;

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

    private void updateLoan() {
        // Vérifier la connexion réseau
        if (!NetworkUtils.isNetworkAvailable(this)) {
            Snackbar.make(updateButton, "Pas de connexion Internet", Snackbar.LENGTH_LONG)
                    .setAction("Réessayer", v -> updateLoan())
                    .show();
            return;
        }

        // Afficher le ProgressDialog
        progressDialog.show();

        final String numeroCompte = numeroCompteEditText.getText().toString().trim();
        final String nomClient = nomClientEditText.getText().toString().trim();
        final String nomBanque = nomBanqueEditText.getText().toString().trim();
        final String montant = montantEditText.getText().toString().trim();
        final String datePret = datePretEditText.getText().toString().trim();
        final String tauxPret = tauxPretEditText.getText().toString().trim();

        // Annuler les requêtes précédentes
        VolleySingleton.getInstance(this).cancelAllRequests(REQUEST_TAG);

        StringRequest stringRequest = new StringRequest(Request.Method.POST, ApiConfig.UPDATE_LOAN,
                response -> {
                    progressDialog.dismiss();
                    if (response.contains("success")) {
                        Toast.makeText(EditLoanActivity.this, "Prêt mis à jour avec succès", Toast.LENGTH_SHORT).show();
                        finish(); // Retourner à l'activité principale
                    } else {
                        Snackbar.make(updateButton, "Erreur lors de la mise à jour: " + response, Snackbar.LENGTH_LONG).show();
                    }
                },
                error -> {
                    progressDialog.dismiss();
                    Snackbar.make(updateButton, "Erreur réseau: " + error.getMessage(), Snackbar.LENGTH_LONG)
                            .setAction("Réessayer", v -> updateLoan())
                            .show();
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

        // Ajouter un tag pour pouvoir annuler la requête si nécessaire
        stringRequest.setTag(REQUEST_TAG);

        // Configuration du timeout
        stringRequest.setRetryPolicy(new DefaultRetryPolicy(
                15000, // 15 secondes de timeout
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        // Utiliser le singleton Volley pour gérer la file de requêtes
        VolleySingleton.getInstance(this).addToRequestQueue(stringRequest);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Annuler toutes les requêtes en cours
        VolleySingleton.getInstance(this).cancelAllRequests(REQUEST_TAG);
    }
}
