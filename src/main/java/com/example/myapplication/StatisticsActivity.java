package com.example.myapplication;

import android.annotation.SuppressLint;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.model.Loan;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.github.mikephil.charting.utils.ColorTemplate;
import com.google.android.material.tabs.TabLayout;

import java.text.NumberFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class StatisticsActivity extends AppCompatActivity {
    private TextView totalAmountTextView;
    private TextView minAmountTextView;
    private TextView maxAmountTextView;
    private TextView additionalStatsTextView;
    private TabLayout tabLayout;
    private BarChart barChart;
    private PieChart pieChart;
    private List<Loan> loanList;

    private static final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.FRANCE);

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_statistics);

        // Initialisation des composants UI
        totalAmountTextView = findViewById(R.id.totalAmountTextView);
        minAmountTextView = findViewById(R.id.minAmountTextView);
        maxAmountTextView = findViewById(R.id.maxAmountTextView);
        additionalStatsTextView = findViewById(R.id.additionalStatsTextView);
        tabLayout = findViewById(R.id.tabLayout);
        barChart = findViewById(R.id.barChart);
        pieChart = findViewById(R.id.pieChart);

        // Récupération de la liste des prêts
        loanList = (List<Loan>) getIntent().getSerializableExtra("loanList");
        if (loanList == null) {
            loanList = new ArrayList<>();
        }

        // Mise à jour des statistiques
        updateStatistics();

        // Configuration des graphiques
        setupBarChart();
        setupPieChart();

        // Configuration du TabLayout
        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                if (tab.getPosition() == 0) {
                    barChart.setVisibility(View.VISIBLE);
                    pieChart.setVisibility(View.GONE);
                } else {
                    barChart.setVisibility(View.GONE);
                    pieChart.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {
            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {
            }
        });
    }

    private void updateStatistics() {
        if (loanList.isEmpty()) {
            totalAmountTextView.setText("Montant total à payer: 0 Ar");
            minAmountTextView.setText("Montant minimal à payer: 0 Ar");
            maxAmountTextView.setText("Montant maximal à payer: 0 Ar");
            additionalStatsTextView.setText("");
            return;
        }

        NumberFormat numberFormat = NumberFormat.getNumberInstance(Locale.FRANCE);
        numberFormat.setMaximumFractionDigits(0);
        double totalAmount = 0;
        double minAmount = Double.MAX_VALUE;
        double maxAmount = Double.MIN_VALUE;
        List<Loan> sortedLoans = new ArrayList<>(loanList);

        // Calcul des montants
        for (Loan loan : loanList) {
            double amount = loan.getMontantAPayer();
            totalAmount += amount;
            minAmount = Math.min(minAmount, amount);
            maxAmount = Math.max(maxAmount, amount);
        }

        // Trie des prêts par montant décroissant
        Collections.sort(sortedLoans, (l1, l2) ->
                Double.compare(l2.getMontantAPayer(), l1.getMontantAPayer()));

        // Collecte des informations supplémentaires
        Map<String, Double> bankTotals = new HashMap<>();
        Map<String, Integer> bankLoanCounts = new HashMap<>();
        int loanCount = loanList.size();
        Date oldestLoanDate = null;
        Date newestLoanDate = null;

        for (Loan loan : loanList) {
            // Calcul des totaux par banque
            String bankName = loan.getNomBanque();
            bankTotals.put(bankName,
                    bankTotals.getOrDefault(bankName, 0.0) + loan.getMontantAPayer());

            // Comptage des prêts par banque
            bankLoanCounts.put(bankName,
                    bankLoanCounts.getOrDefault(bankName, 0) + 1);

            // Détermination de la date du prêt le plus ancien et le plus récent
            try {
                Date loanDate = dateFormat.parse(loan.getDatePret());
                if (oldestLoanDate == null || loanDate.before(oldestLoanDate)) {
                    oldestLoanDate = loanDate;
                }
                if (newestLoanDate == null || loanDate.after(newestLoanDate)) {
                    newestLoanDate = loanDate;
                }
            } catch (ParseException e) {
                // Ignorer les dates invalides
            }
        }

        // Banque avec le montant total le plus élevé
        String topBankByAmount = Collections.max(bankTotals.entrySet(), Map.Entry.comparingByValue()).getKey();
        String topBankByCount = Collections.max(bankLoanCounts.entrySet(), Map.Entry.comparingByValue()).getKey();

        // Construction des statistiques supplémentaires
        StringBuilder additionalStatsBuilder = new StringBuilder();
        additionalStatsBuilder.append("Statistiques détaillées :\n\n");
        additionalStatsBuilder.append("Nombre total de prêts : ").append(loanCount).append("\n");
        additionalStatsBuilder.append("Banque avec le montant total le plus élevé : ").append(topBankByAmount).append("\n");
        additionalStatsBuilder.append("Banque avec le plus grand nombre de prêts : ").append(topBankByCount).append("\n");

        if (oldestLoanDate != null && newestLoanDate != null) {
            additionalStatsBuilder.append("Période des prêts : ")
                    .append(dateFormat.format(oldestLoanDate))
                    .append(" au ")
                    .append(dateFormat.format(newestLoanDate))
                    .append("\n\n");
        }

        additionalStatsBuilder.append("Top 3 prêts :\n");
        for (int i = 0; i < Math.min(3, sortedLoans.size()); i++) {
            Loan loan = sortedLoans.get(i);
            additionalStatsBuilder.append((i+1)).append(". ")
                    .append(loan.getNomClient())
                    .append(" (")
                    .append(numberFormat.format(loan.getMontantAPayer()))
                    .append(" Ar")
                    .append(")\n");

        }

        // Mise à jour des statistiques principales
        totalAmountTextView.setText("Montant total à payer: " + numberFormat.format(totalAmount) + " Ar");
        minAmountTextView.setText("Montant minimal à payer: " + numberFormat.format(minAmount) + " Ar");
        maxAmountTextView.setText("Montant maximal à payer: " + numberFormat.format(maxAmount) + " Ar");

        // Mise à jour des statistiques additionnelles
        additionalStatsTextView.setText(additionalStatsBuilder.toString());
    }

    private void setupBarChart() {
        ArrayList<BarEntry> entries = new ArrayList<>();
        ArrayList<String> labels = new ArrayList<>();

        for (int i = 0; i < loanList.size(); i++) {
            Loan loan = loanList.get(i);
            entries.add(new BarEntry(i, (float) loan.getMontantAPayer()));
            labels.add(loan.getNomClient());
        }

        BarDataSet dataSet = new BarDataSet(entries, "Montant à payer par client");
        dataSet.setColors(ColorTemplate.MATERIAL_COLORS);
        dataSet.setValueTextColor(Color.BLACK);
        dataSet.setValueTextSize(14f);

        BarData barData = new BarData(dataSet);
        barChart.setData(barData);
        barChart.getDescription().setEnabled(false);
        barChart.setFitBars(true);

        XAxis xAxis = barChart.getXAxis();
        xAxis.setValueFormatter(new IndexAxisValueFormatter(labels));
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(1f);
        xAxis.setLabelRotationAngle(45);

        barChart.animateY(1500);
        barChart.invalidate();
    }

    private void setupPieChart() {
        ArrayList<PieEntry> entries = new ArrayList<>();
        double totalAmount = 0;

        for (Loan loan : loanList) {
            totalAmount += loan.getMontantAPayer();
        }

        for (Loan loan : loanList) {
            float percentage = (float) ((loan.getMontantAPayer() / totalAmount) * 100);
            entries.add(new PieEntry(percentage, loan.getNomClient()));
        }

        PieDataSet dataSet = new PieDataSet(entries, "Répartition des montants à payer");
        dataSet.setColors(ColorTemplate.COLORFUL_COLORS);
        dataSet.setValueTextColor(Color.BLACK);
        dataSet.setValueTextSize(12f);

        PieData pieData = new PieData(dataSet);
        pieChart.setData(pieData);
        pieChart.getDescription().setEnabled(false);
        pieChart.setCenterText("Montants à payer");
        pieChart.setCenterTextSize(16f);
        pieChart.setEntryLabelTextSize(12f);

        pieChart.animateY(1500);
        pieChart.invalidate();
    }
}