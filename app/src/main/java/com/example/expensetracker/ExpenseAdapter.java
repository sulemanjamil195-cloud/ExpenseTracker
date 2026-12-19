package com.example.expensetracker;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Locale;

// Adapter for the RecyclerView (Lab 7): model + adapter + ViewHolder
public class ExpenseAdapter extends RecyclerView.Adapter<ExpenseAdapter.ViewHolder> {

    // Item click callback
    public interface OnItemClickListener {
        void onItemClick(Expense expense);
    }

    private final ArrayList<Expense> expenses;
    private final String currency;
    private final OnItemClickListener listener;

    public ExpenseAdapter(ArrayList<Expense> expenses, String currency, OnItemClickListener listener) {
        this.expenses = expenses;
        this.currency = currency;
        this.listener = listener;
    }

    // Creates one CardView row
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_expense, parent, false);
        return new ViewHolder(view);
    }

    // Puts the data of one expense in the row
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Expense expense = expenses.get(position);
        holder.tvTitle.setText(expense.getTitle());
        holder.tvInfo.setText(expense.getCategory() + "  •  " + expense.getDate());
        holder.tvAmount.setText(currency + " " + String.format(Locale.US, "%.2f", expense.getAmount()));
        holder.itemView.setOnClickListener(v -> listener.onItemClick(expense));
    }

    @Override
    public int getItemCount() {
        return expenses.size();
    }

    // Holds the views of one row
    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvInfo, tvAmount;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvInfo = itemView.findViewById(R.id.tvInfo);
            tvAmount = itemView.findViewById(R.id.tvAmount);
        }
    }
}
