package com.example.expensetracker;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Locale;

// Detail screen: shows one expense, with Edit and Delete (Lab 8, Lab 12)
public class ExpenseDetailActivity extends AppCompatActivity {

    private TextView tvTitle, tvAmount, tvCategory, tvDate, tvNote;
    private Button btnEdit, btnDelete, btnBack;
    private FirebaseFirestore db;

    private String id, title, category, date, note;
    private double amount;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_expense_detail);

        db = FirebaseFirestore.getInstance();

        tvTitle = findViewById(R.id.tvTitle);
        tvAmount = findViewById(R.id.tvAmount);
        tvCategory = findViewById(R.id.tvCategory);
        tvDate = findViewById(R.id.tvDate);
        tvNote = findViewById(R.id.tvNote);
        btnEdit = findViewById(R.id.btnEdit);
        btnDelete = findViewById(R.id.btnDelete);
        btnBack = findViewById(R.id.btnBack);

        // Read the data sent from the list screen with getStringExtra (Lab 5 / Lab 8)
        Intent intent = getIntent();
        id = intent.getStringExtra("id");
        title = intent.getStringExtra("title");
        amount = intent.getDoubleExtra("amount", 0);
        category = intent.getStringExtra("category");
        date = intent.getStringExtra("date");
        note = intent.getStringExtra("note");
        showExpense();

        btnEdit.setOnClickListener(v -> openEditScreen());
        btnDelete.setOnClickListener(v -> confirmDelete());
        btnBack.setOnClickListener(v -> finish());
    }

    // Lifecycle (Lab 4): when we come back from the Edit screen, load the newest data
    @Override
    protected void onResume() {
        super.onResume();
        if (id == null) {
            return;
        }
        db.collection("expenses").document(id).get().addOnSuccessListener(doc -> {
            if (doc.exists()) {
                Expense e = doc.toObject(Expense.class);
                if (e != null) {
                    title = e.getTitle();
                    amount = e.getAmount();
                    category = e.getCategory();
                    date = e.getDate();
                    note = e.getNote();
                    showExpense();
                }
            }
        });
    }

    // Puts the data in the TextViews
    private void showExpense() {
        String currency = getSharedPreferences("settings", MODE_PRIVATE).getString("currency", "Rs");
        tvTitle.setText(title);
        tvAmount.setText(currency + " " + String.format(Locale.US, "%.2f", amount));
        tvCategory.setText("Category: " + category);
        tvDate.setText("Date: " + date);
        if (note == null || note.isEmpty()) {
            tvNote.setText("Note: -");
        } else {
            tvNote.setText("Note: " + note);
        }
    }

    // Opens the Edit screen and sends the current data
    private void openEditScreen() {
        Intent intent = new Intent(this, EditExpenseActivity.class);
        intent.putExtra("id", id);
        intent.putExtra("title", title);
        intent.putExtra("amount", amount);
        intent.putExtra("category", category);
        intent.putExtra("date", date);
        intent.putExtra("note", note);
        startActivity(intent);
    }

    // Asks "Are you sure?" before deleting
    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle("Delete expense")
                .setMessage("Are you sure you want to delete \"" + title + "\"?")
                .setPositiveButton("Delete", (dialog, which) -> deleteExpense())
                .setNegativeButton("Cancel", null)
                .show();
    }

    // DELETE: removes the document from Firestore
    private void deleteExpense() {
        db.collection("expenses").document(id).delete()
                .addOnSuccessListener(unused -> {
                    Toast.makeText(ExpenseDetailActivity.this, "Expense deleted", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(ExpenseDetailActivity.this, "Error: " + e.getMessage(),
                                Toast.LENGTH_LONG).show());
    }
}
