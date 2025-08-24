package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import com.example.myapplication.adapte.LoanAdapter;
import com.example.myapplication.config.ApiConfig;
import com.example.myapplication.model.Loan;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {
    private static final String TAG = "MainActivity";
    private static final int NETWORK_TIMEOUT_MS = 10000; // 10 seconds
    private static final int MAX_RETRIES = 2;

    private RecyclerView loanRecyclerView;
    private TextView totalAmountTextView;
    private TextView minAmountTextView;
    private TextView maxAmountTextView;
    private FloatingActionButton addLoanButton;
    private Button viewStatsButton;
    private SwipeRefreshLayout swipeRefreshLayout;
    private View emptyView;
    private ProgressBar progressBar;

    private List<Loan> loanList;
    private LoanAdapter adapter;
    private RequestQueue requestQueue;
    private Executor backgroundExecutor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize background executor for offloading tasks
        backgroundExecutor = Executors.newFixedThreadPool(2);

        // Initialize Volley RequestQueue
        requestQueue = Volley.newRequestQueue(this);

        // Initialize UI components
        initializeUIComponents();

        // Setup UI event listeners
        setupEventListeners();

        // Load loans
        loadLoans();
    }

    private void initializeUIComponents() {
        loanRecyclerView = findViewById(R.id.loanRecyclerView);
        totalAmountTextView = findViewById(R.id.totalAmountTextView);
        minAmountTextView = findViewById(R.id.minAmountTextView);
        maxAmountTextView = findViewById(R.id.maxAmountTextView);
        addLoanButton = findViewById(R.id.addLoanButton);
        viewStatsButton = findViewById(R.id.viewStatsButton);
        swipeRefreshLayout = findViewById(R.id.swipeRefreshLayout);
        emptyView = findViewById(R.id.emptyView);
        progressBar = findViewById(R.id.progressBar);

        // Initialize loan list and adapter
        loanList = new ArrayList<>();
        adapter = new LoanAdapter(this, loanList);

        // Setup RecyclerView
        loanRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        loanRecyclerView.setAdapter(adapter);
    }

    private void setupEventListeners() {
        // Add loan button
        addLoanButton.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddLoanActivity.class);
            startActivity(intent);
        });

        // View stats button
        viewStatsButton.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, StatisticsActivity.class);
            intent.putExtra("loanList", new ArrayList<>(loanList));
            startActivity(intent);
        });

        // Swipe to refresh
        swipeRefreshLayout.setOnRefreshListener(this::loadLoans);

        // Set item click listener in the adapter
        adapter.setOnItemClickListener((loan, position) -> {
            Intent intent = new Intent(MainActivity.this, EditLoanActivity.class);
            intent.putExtra("loan", loan);
            startActivity(intent);
        });

        // Set long click listener for delete option
        adapter.setOnItemLongClickListener((loan, position) -> {
            showDeleteConfirmationDialog(position);
            return true;
        });
    }

    public void loadLoans() {
        // Show progress
        progressBar.setVisibility(View.VISIBLE);

        // Start refresh animation if it's not already refreshing
        if (!swipeRefreshLayout.isRefreshing()) {
            swipeRefreshLayout.setRefreshing(true);
        }

        // Custom JsonArrayRequest with error handling
        JsonArrayRequest jsonArrayRequest = new JsonArrayRequest(
                Request.Method.GET,
                ApiConfig.GET_ALL_LOANS,
                null,
                this::processLoanResponse,
                this::handleLoanError
        );

        // Set retry and timeout policy
        jsonArrayRequest.setRetryPolicy(new DefaultRetryPolicy(
                NETWORK_TIMEOUT_MS,
                MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT
        ));

        // Add request to queue
        requestQueue.add(jsonArrayRequest);
    }

    private void processLoanResponse(JSONArray response) {
        backgroundExecutor.execute(() -> {
            List<Loan> newLoanList = new ArrayList<>();

            try {
                for (int i = 0; i < response.length(); i++) {
                    JSONObject loanObject = response.getJSONObject(i);
                    Loan loan = new Loan(
                            loanObject.getString("numero_compte"),
                            loanObject.getString("nom_client"),
                            loanObject.getString("nom_banque"),
                            loanObject.getDouble("montant"),
                            loanObject.getString("date_pret"),
                            loanObject.getDouble("taux_pret")
                    );
                    newLoanList.add(loan);
                }

                // Sort loans (optional)
                newLoanList.sort(Comparator.comparing(Loan::getNomClient));

                // Update UI on main thread
                runOnUiThread(() -> {
                    loanList.clear();
                    loanList.addAll(newLoanList);
                    adapter.notifyDataSetChanged();
                    updateStatistics();

                    // Hide progress
                    progressBar.setVisibility(View.GONE);
                    swipeRefreshLayout.setRefreshing(false);

                    // Show empty view if list is empty
                    if (loanList.isEmpty()) {
                        emptyView.setVisibility(View.VISIBLE);
                        loanRecyclerView.setVisibility(View.GONE);
                    } else {
                        emptyView.setVisibility(View.GONE);
                        loanRecyclerView.setVisibility(View.VISIBLE);
                    }
                });

            } catch (JSONException e) {
                Log.e(TAG, "Error parsing loan data", e);
                runOnUiThread(() -> {
                    Toast.makeText(MainActivity.this,
                            "Erreur de traitement des données",
                            Toast.LENGTH_SHORT).show();
                    progressBar.setVisibility(View.GONE);
                    swipeRefreshLayout.setRefreshing(false);
                });
            }
        });
    }

    private void showDeleteConfirmationDialog(int position) {
        Loan loanToDelete = loanList.get(position);
        new AlertDialog.Builder(this)
                .setTitle("Confirmer la suppression")
                .setMessage("Voulez-vous vraiment supprimer ce prêt ?")
                .setPositiveButton("Supprimer", (dialog, which) -> deleteLoan(loanToDelete))
                .setNegativeButton("Annuler", null)
                .show();
    }

    private void deleteLoan(Loan loan) {
        progressBar.setVisibility(View.VISIBLE);

        StringRequest deleteRequest = new StringRequest(Request.Method.POST, ApiConfig.DELETE_LOAN,
                response -> {
                    progressBar.setVisibility(View.GONE);
                    if (response.contains("success")) {
                        loanList.remove(loan);
                        adapter.notifyDataSetChanged();
                        updateStatistics();

                        // Show empty view if list is empty
                        if (loanList.isEmpty()) {
                            emptyView.setVisibility(View.VISIBLE);
                            loanRecyclerView.setVisibility(View.GONE);
                        }

                        Toast.makeText(this, "Prêt supprimé avec succès", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "Erreur lors de la suppression: " + response, Toast.LENGTH_LONG).show();
                    }
                },
                error -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, "Erreur réseau: " + error.getMessage(), Toast.LENGTH_LONG).show();
                }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("numero_compte", loan.getNumeroCompte());
                return params;
            }
        };

        requestQueue.add(deleteRequest);
    }

    private void handleLoanError(VolleyError error) {
        runOnUiThread(() -> {
            progressBar.setVisibility(View.GONE);
            swipeRefreshLayout.setRefreshing(false);

            // Show empty view in case of error
            if (loanList.isEmpty()) {
                emptyView.setVisibility(View.VISIBLE);
                loanRecyclerView.setVisibility(View.GONE);
            }

            String errorMsg = "Erreur de connexion";

            if (error.networkResponse != null) {
                errorMsg += ": " + error.networkResponse.statusCode;
            }

            Toast.makeText(MainActivity.this, errorMsg, Toast.LENGTH_SHORT).show();
            Log.e(TAG, "Loan loading error", error);
        });
    }

    private void updateStatistics() {
        if (loanList.isEmpty()) {
            totalAmountTextView.setText("Montant total à payer: 0 Ar");
            minAmountTextView.setText("Montant minimal à payer: 0 Ar");
            maxAmountTextView.setText("Montant maximal à payer: 0 Ar");
            return;
        }

        backgroundExecutor.execute(() -> {
            NumberFormat numberFormat = NumberFormat.getNumberInstance(Locale.FRANCE);
            numberFormat.setMaximumFractionDigits(0);
            double totalAmount = 0;
            double minAmount = Double.MAX_VALUE;
            double maxAmount = Double.MIN_VALUE;

            for (Loan loan : loanList) {
                double amount = loan.getMontantAPayer();
                totalAmount += amount;
                minAmount = Math.min(minAmount, amount);
                maxAmount = Math.max(maxAmount, amount);
            }

            final double finalTotalAmount = totalAmount;
            final double finalMinAmount = minAmount;
            final double finalMaxAmount = maxAmount;

            runOnUiThread(() -> {
                totalAmountTextView.setText("Montant total à payer: " + numberFormat.format(finalTotalAmount)+ "Ar");
                minAmountTextView.setText("Montant minimal à payer: " + numberFormat.format(finalMinAmount)+ "Ar");
                maxAmountTextView.setText("Montant maximal à payer: " + numberFormat.format(finalMaxAmount)+ "Ar");
            });
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadLoans(); // Reload loans when returning to this activity
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Cancel all pending requests
        if (requestQueue != null) {
            requestQueue.cancelAll(TAG);
        }
    }
}