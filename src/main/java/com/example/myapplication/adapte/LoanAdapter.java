package com.example.myapplication.adapte;

import android.app.ProgressDialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.example.myapplication.R;
import com.example.myapplication.config.ApiConfig;
import com.example.myapplication.model.Loan;
import com.example.myapplication.util.VolleySingleton;
import com.google.android.material.snackbar.Snackbar;

import java.text.NumberFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class LoanAdapter extends RecyclerView.Adapter<LoanAdapter.LoanViewHolder> {
    private Context context;
    private List<Loan> loanList;
    private OnItemClickListener clickListener;
    private OnItemLongClickListener longClickListener;
    private OnLoanInteractionListener loanInteractionListener;

    // Interface pour les clics normaux
    public interface OnItemClickListener {
        void onItemClick(Loan loan, int position);
    }

    // Interface pour les clics longs
    public interface OnItemLongClickListener {
        boolean onItemLongClick(Loan loan, int position);
    }

    // Interface existante pour l'interaction avec les prêts
    public interface OnLoanInteractionListener {
        void onLoanEdit(Loan loan);
        void onLoanDelete(Loan loan, int position);
    }

    // Constructeur avec 3 paramètres (pour la compatibilité avec le code existant)
    public LoanAdapter(Context context, List<Loan> loanList, OnLoanInteractionListener listener) {
        this.context = context;
        this.loanList = loanList;
        this.loanInteractionListener = listener;
    }

    // Constructeur avec 2 paramètres (pour MainActivity)
    public LoanAdapter(Context context, List<Loan> loanList) {
        this.context = context;
        this.loanList = loanList;
    }

    // Setters pour les listeners
    public void setOnItemClickListener(OnItemClickListener listener) {
        this.clickListener = listener;
    }

    public void setOnItemLongClickListener(OnItemLongClickListener listener) {
        this.longClickListener = listener;
    }

    @NonNull
    @Override
    public LoanViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.loan_item, parent, false);
        return new LoanViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull LoanViewHolder holder, int position) {
        Loan currentLoan = loanList.get(position);
        NumberFormat numberFormat = NumberFormat.getNumberInstance(Locale.FRANCE);
        numberFormat.setMaximumFractionDigits(0);

        holder.nomClientTextView.setText(currentLoan.getNomClient());
        holder.nomBanqueTextView.setText("Banque: " + currentLoan.getNomBanque());
        holder.montantTextView.setText("Montant: " + numberFormat.format(currentLoan.getMontant()) + " Ar");
        holder.datePretTextView.setText("Date: " + currentLoan.getDatePret());
        holder.montantAPayerTextView.setText("À payer: " + numberFormat.format(currentLoan.getMontantAPayer()) + " Ar");

        // Effet de matériau et feedback tactile
        holder.cardView.setCardElevation(8f);
        holder.cardView.setRadius(12f);

        // Ajouter une transition lors du clic
        holder.cardView.setOnClickListener(v -> {
            // Animation d'élévation lors du clic
            holder.cardView.animate().translationZ(15f).setDuration(100).start();

            // Revenir à l'état normal après un court délai
            holder.cardView.postDelayed(() -> {
                holder.cardView.animate().translationZ(1f).setDuration(100).start();
            }, 100);

            // Appeler le listener de clic
            if (clickListener != null) {
                clickListener.onItemClick(currentLoan, holder.getAdapterPosition());
            }
        });

        // Configurer le listener de clic long
        holder.cardView.setOnLongClickListener(v -> {
            if (longClickListener != null) {
                return longClickListener.onItemLongClick(currentLoan, holder.getAdapterPosition());
            }
            return false;
        });

        holder.editButton.setOnClickListener(v -> {
            if (loanInteractionListener != null) {
                loanInteractionListener.onLoanEdit(currentLoan);
            } else if (clickListener != null) {
                clickListener.onItemClick(currentLoan, holder.getAdapterPosition());
            }
        });

        // Gestionnaire de clic pour le bouton de suppression
        holder.deleteButton.setOnClickListener(v -> {
            int currentPosition = holder.getAdapterPosition();
            if (currentPosition != RecyclerView.NO_POSITION) {
                confirmDelete(currentLoan, currentPosition, holder.itemView);
            }
        });
    }

    @Override
    public int getItemCount() {
        return loanList.size();
    }

    public static class LoanViewHolder extends RecyclerView.ViewHolder {
        TextView nomClientTextView;
        TextView nomBanqueTextView;
        TextView montantTextView;
        TextView datePretTextView;
        TextView montantAPayerTextView;
        Button editButton;
        Button deleteButton;
        CardView cardView;

        public LoanViewHolder(@NonNull View itemView) {
            super(itemView);
            nomClientTextView = itemView.findViewById(R.id.nomClientTextView);
            nomBanqueTextView = itemView.findViewById(R.id.nomBanqueTextView);
            montantTextView = itemView.findViewById(R.id.montantTextView);
            datePretTextView = itemView.findViewById(R.id.datePretTextView);
            montantAPayerTextView = itemView.findViewById(R.id.montantAPayerTextView);
            editButton = itemView.findViewById(R.id.editButton);
            deleteButton = itemView.findViewById(R.id.deleteButton);
            cardView = itemView.findViewById(R.id.cardView);
        }
    }

    private void confirmDelete(final Loan loan, final int position, View itemView) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle("Confirmation de suppression");
        builder.setMessage("Êtes-vous sûr de vouloir supprimer ce prêt ?");
        builder.setPositiveButton("Oui", (dialog, which) -> {
            deleteLoan(loan, position, itemView);
        });
        builder.setNegativeButton("Non", null);
        builder.show();
    }

    private void deleteLoan(final Loan loan, final int position, View itemView) {
        // Montrer un ProgressDialog pendant la suppression
        final ProgressDialog progressDialog = new ProgressDialog(context);
        progressDialog.setMessage("Suppression en cours...");
        progressDialog.setCancelable(false);
        progressDialog.show();

        // Sauvegarde avant suppression pour restauration éventuelle
        final Loan deletedLoan = loan;

        // Supprimer l'élément immédiatement de la liste pour une réponse UI immédiate
        loanList.remove(position);
        notifyItemRemoved(position);
        notifyItemRangeChanged(position, loanList.size());

        StringRequest stringRequest = new StringRequest(
                Request.Method.POST,
                ApiConfig.DELETE_LOAN,
                response -> {
                    // Fermer le dialogue de progression
                    if (progressDialog.isShowing()) {
                        progressDialog.dismiss();
                    }

                    if (response.contains("success")) {
                        // Afficher un message de succès en utilisant l'itemView
                        try {
                            showMessage(itemView, "Prêt supprimé avec succès");
                        } catch (Exception e) {
                            // Fallback en cas d'erreur avec Snackbar
                            Toast.makeText(context, "Prêt supprimé avec succès", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        // En cas d'erreur, remettre l'élément dans la liste
                        restoreDeletedItem(deletedLoan, position);

                        // Afficher un message d'erreur
                        String errorMsg = "Erreur lors de la suppression: " + response;
                        try {
                            showMessage(itemView, errorMsg);
                        } catch (Exception e) {
                            Toast.makeText(context, errorMsg, Toast.LENGTH_LONG).show();
                        }
                    }

                    // Informer le listener
                    if (loanInteractionListener != null) {
                        loanInteractionListener.onLoanDelete(loan, position);
                    }
                },
                error -> {
                    // Fermer le dialogue de progression
                    if (progressDialog.isShowing()) {
                        progressDialog.dismiss();
                    }

                    // En cas d'erreur, remettre l'élément dans la liste
                    restoreDeletedItem(deletedLoan, position);

                    // Afficher un message d'erreur
                    String errorMsg = "Erreur réseau: " + (error.getMessage() != null ? error.getMessage() : "connexion échouée");
                    try {
                        showMessage(itemView, errorMsg);
                    } catch (Exception e) {
                        Toast.makeText(context, errorMsg, Toast.LENGTH_LONG).show();
                    }
                }
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("numero_compte", loan.getNumeroCompte());
                return params;
            }
        };

        // Ajouter la requête à la file d'attente
        VolleySingleton.getInstance(context).addToRequestQueue(stringRequest);
    }

    // Méthode utilitaire pour remettre un élément supprimé dans la liste
    private void restoreDeletedItem(Loan loan, int position) {
        try {
            if (position >= 0 && position <= loanList.size()) {
                loanList.add(position, loan);
                notifyItemInserted(position);
                notifyItemRangeChanged(position, loanList.size());
            }
        } catch (Exception e) {
            // En cas d'erreur grave, ajouter à la fin
            loanList.add(loan);
            notifyItemInserted(loanList.size() - 1);
        }
    }

    // Méthode utilitaire pour afficher les messages
    private void showMessage(View view, String message) {
        if (view != null) {
            Snackbar.make(view, message,
                    message.contains("Erreur") ? Snackbar.LENGTH_LONG : Snackbar.LENGTH_SHORT).show();
        } else {
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show();
        }
    }
}