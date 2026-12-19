package com.example.expensetracker;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import java.util.HashMap;
import java.util.Map;

// UPDATE: same form as Add, but pre-filled with the existing data (Lab 12)
// It extends AddExpenseActivity, so it reuses the same layout and validation.
public class EditExpenseActivity extends AddExpenseActivity {

    private String expenseId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        tvScreenTitle.setText("Edit Expense");
        btnSave.setText("Update");

        // Fill the form with the data sent through the Intent (Lab 8)
        Intent intent = getIntent();
        expenseId = intent.getStringExtra("id");
        etTitle.setText(intent.getStringExtra("title"));
        etAmount.setText(String.valueOf(intent.getDoubleExtra("amount", 0)));
        etDate.setText(intent.getStringExtra("date"));
        etNote.setText(intent.getStringExtra("note"));

        String category = intent.getStringExtra("category");
        for (int i = 0; i < categories.length; i++) {
            if (categories[i].equals(category)) {
                spinnerCategory.setSelection(i);
            }
        }

        // The button now updates instead of adding
        btnSave.setOnClickListener(v -> updateExpense());
    }

    // Saves the changes in Firestore
    private void updateExpense() {
        if (!validateInput()) {
            return;
        }

        Map<String, Object> changes = new HashMap<>();
        changes.put("title", etTitle.getText().toString().trim());
        changes.put("amount", Double.parseDouble(etAmount.getText().toString().trim()));
        changes.put("category", spinnerCategory.getSelectedItem().toString());
        changes.put("date", etDate.getText().toString().trim());
        changes.put("note", etNote.getText().toString().trim());

        btnSave.setEnabled(false);
        db.collection("expenses").document(expenseId).update(changes)
                .addOnSuccessListener(unused -> {
                    Toast.makeText(EditExpenseActivity.this, "Expense updated", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    btnSave.setEnabled(true);
                    Toast.makeText(EditExpenseActivity.this, "Error: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
    }
}
