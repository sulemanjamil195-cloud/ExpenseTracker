package com.example.expensetracker;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

// CREATE: add form with validation that saves a new expense in Firestore (Lab 12)
public class AddExpenseActivity extends AppCompatActivity {

    protected EditText etTitle, etAmount, etDate, etNote;
    protected Spinner spinnerCategory;
    protected Button btnSave, btnCancel;
    protected TextView tvScreenTitle;
    protected FirebaseFirestore db;

    protected String[] categories = {"Food", "Transport", "Shopping", "Bills",
            "Health", "Education", "Other"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_expense);

        db = FirebaseFirestore.getInstance();

        tvScreenTitle = findViewById(R.id.tvScreenTitle);
        etTitle = findViewById(R.id.etTitle);
        etAmount = findViewById(R.id.etAmount);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        etDate = findViewById(R.id.etDate);
        etNote = findViewById(R.id.etNote);
        btnSave = findViewById(R.id.btnSave);
        btnCancel = findViewById(R.id.btnCancel);

        spinnerCategory.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, categories));

        // Today's date by default
        etDate.setText(new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date()));
        etDate.setOnClickListener(v -> showDatePicker());

        btnSave.setOnClickListener(v -> saveExpense());
        btnCancel.setOnClickListener(v -> finish());
    }

    // Opens a calendar to choose the date
    protected void showDatePicker() {
        Calendar cal = Calendar.getInstance();
        DatePickerDialog dialog = new DatePickerDialog(this,
                (picker, year, month, day) ->
                        etDate.setText(String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, day)),
                cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH));
        dialog.show();
    }

    // Checks the form. Returns true if everything is correct.
    protected boolean validateInput() {
        if (etTitle.getText().toString().trim().isEmpty()) {
            etTitle.setError("Title is required");
            return false;
        }

        String amountText = etAmount.getText().toString().trim();
        if (amountText.isEmpty()) {
            etAmount.setError("Amount is required");
            return false;
        }
        try {
            double amount = Double.parseDouble(amountText);
            if (amount <= 0) {
                etAmount.setError("Amount must be greater than 0");
                return false;
            }
        } catch (NumberFormatException e) {
            etAmount.setError("Enter a valid amount");
            return false;
        }
        return true;
    }

    // Saves a new expense in Firestore
    protected void saveExpense() {
        if (!validateInput()) {
            return;
        }

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            Toast.makeText(this, "Please log in again", Toast.LENGTH_SHORT).show();
            return;
        }

        Expense expense = new Expense(
                etTitle.getText().toString().trim(),
                Double.parseDouble(etAmount.getText().toString().trim()),
                spinnerCategory.getSelectedItem().toString(),
                etDate.getText().toString().trim(),
                etNote.getText().toString().trim(),
                user.getUid());

        btnSave.setEnabled(false);
        db.collection("expenses").add(expense)
                .addOnSuccessListener(doc -> {
                    Toast.makeText(AddExpenseActivity.this, "Expense added", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    btnSave.setEnabled(true);
                    Toast.makeText(AddExpenseActivity.this, "Error: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
    }
}
