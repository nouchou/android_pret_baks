package com.example.myapplication.model;

import java.io.Serializable;

public class Loan implements Serializable {
    private String numeroCompte;
    private String nomClient;
    private String nomBanque;
    private double montant;
    private String datePret;
    private double tauxPret;

    public Loan(String numeroCompte, String nomClient, String nomBanque, double montant, String datePret, double tauxPret) {
        this.numeroCompte = numeroCompte;
        this.nomClient = nomClient;
        this.nomBanque = nomBanque;
        this.montant = montant;
        this.datePret = datePret;
        this.tauxPret = tauxPret;
    }

    public String getNumeroCompte() {
        return numeroCompte;
    }

    public String getNomClient() {
        return nomClient;
    }

    public String getNomBanque() {
        return nomBanque;
    }

    public double getMontant() {
        return montant;
    }

    public String getDatePret() {
        return datePret;
    }

    public double getTauxPret() {
        return tauxPret;
    }

    public double getMontantAPayer() {
        // Calcul simple: montant + (montant * tauxPret / 100)
        return montant + (montant * tauxPret / 100);
    }

    // Utiliser pour la mise à jour du cache
    @Override
    public boolean equals(Object obj) {
        if (obj == null || getClass() != obj.getClass()) return false;
        Loan other = (Loan) obj;
        return numeroCompte.equals(other.numeroCompte);
    }

    @Override
    public int hashCode() {
        return numeroCompte.hashCode();
    }
}