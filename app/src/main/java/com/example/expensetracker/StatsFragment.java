package com.example.expensetracker;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

// Stats screen: this month's total, budget progress and spending by category
public class StatsFragment extends Fragment {

    private TextView tvTotal, tvCount, tvBudget, tvBudgetStatus, tvCategories;
    private ProgressBar progressBudget;
    private FirebaseFirestore db;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_stats, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        tvTotal = view.findViewById(R.id.tvTotal);
        tvCount = view.findViewById(R.id.tvCount);
        tvBudget = view.findViewById(R.id.tvBudget);
        tvBudgetStatus = view.findViewById(R.id.tvBudgetStatus);
        tvCategories = view.findViewById(R.id.tvCategories);
        progressBudget = view.findViewById(R.id.progressBudget);
        db = FirebaseFirestore.getInstance();
    }

    // Reload the numbers every time the screen is shown (lifecycle, Lab 4)
    @Override
    public void onResume() {
        super.onResume();
        loadStats();
    }

    private void loadStats() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            return;
        }

        // Settings saved in the Profile screen (SharedPreferences)
        SharedPreferences prefs = requireContext().getSharedPreferences("settings", Context.MODE_PRIVATE);
        String currency = prefs.getString("currency", "Rs");
        float budget = prefs.getFloat("budget", 0f);

        db.collection("expenses")
                .whereEqualTo("userId", user.getUid())
                .get()
                .addOnSuccessListener(snapshots -> {
                    if (!isAdded()) {
                        return;
                    }

                    // Only count expenses from the current month, e.g. "2026-12"
                    String month = new SimpleDateFormat("yyyy-MM", Locale.US).format(new Date());
                    double total = 0;
                    int count = 0;
                    Map<String, Double> byCategory = new TreeMap<>();

                    for (DocumentSnapshot doc : snapshots.getDocuments()) {
                        Expense e = doc.toObject(Expense.class);
                        if (e == null || e.getDate() == null || !e.getDate().startsWith(month)) {
                            continue;
                        }
                        total += e.getAmount();
                        count++;
                        Double old = byCategory.get(e.getCategory());
                        byCategory.put(e.getCategory(), (old == null ? 0 : old) + e.getAmount());
                    }

                    tvTotal.setText("Total spent: " + currency + " " + money(total));
                    tvCount.setText(count + " expense(s) in " + month);

                    // Budget progress
                    if (budget > 0) {
                        tvBudget.setText("Monthly budget: " + currency + " " + money(budget));
                        int percent = (int) Math.min(100, (total / budget) * 100);
                        progressBudget.setProgress(percent);
                        if (total > budget) {
                            tvBudgetStatus.setText("Warning: over budget by "
                                    + currency + " " + money(total - budget));
                        } else {
                            tvBudgetStatus.setText("Remaining: "
                                    + currency + " " + money(budget - total));
                        }
                    } else {
                        tvBudget.setText("No monthly budget set");
                        progressBudget.setProgress(0);
                        tvBudgetStatus.setText("Set a budget in the Profile screen.");
                    }

                    // Spending by category
                    if (byCategory.isEmpty()) {
                        tvCategories.setText("No expenses this month.");
                    } else {
                        StringBuilder text = new StringBuilder();
                        for (Map.Entry<String, Double> entry : byCategory.entrySet()) {
                            text.append("•  ").append(entry.getKey()).append(":  ")
                                    .append(currency).append(" ").append(money(entry.getValue()))
                                    .append("\n");
                        }
                        tvCategories.setText(text.toString().trim());
                    }
                })
                .addOnFailureListener(e -> {
                    if (isAdded()) {
                        Toast.makeText(getContext(), "Error: " + e.getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    // Formats a number with 2 decimals
    private String money(double value) {
        return String.format(Locale.US, "%.2f", value);
    }
}
