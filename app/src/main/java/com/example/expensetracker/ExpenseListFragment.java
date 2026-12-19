package com.example.expensetracker;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.ArrayList;
import java.util.Collections;

// READ: shows the expenses in a RecyclerView (Lab 7)
// Live updates with addSnapshotListener (Lab 10), search + sort (Lab 12)
public class ExpenseListFragment extends Fragment {

    private RecyclerView recyclerExpenses;
    private TextView tvEmpty;
    private EditText etSearch;
    private Spinner spinnerSort;
    private FloatingActionButton fabAdd;

    private ExpenseAdapter adapter;
    private final ArrayList<Expense> allExpenses = new ArrayList<>();   // everything from Firestore
    private final ArrayList<Expense> shownExpenses = new ArrayList<>(); // after search + sort

    private FirebaseFirestore db;
    private ListenerRegistration listener;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_expense_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        recyclerExpenses = view.findViewById(R.id.recyclerExpenses);
        tvEmpty = view.findViewById(R.id.tvEmpty);
        etSearch = view.findViewById(R.id.etSearch);
        spinnerSort = view.findViewById(R.id.spinnerSort);
        fabAdd = view.findViewById(R.id.fabAdd);
        db = FirebaseFirestore.getInstance();

        // Currency symbol saved in the Profile screen (SharedPreferences)
        SharedPreferences prefs = requireContext().getSharedPreferences("settings", Context.MODE_PRIVATE);
        String currency = prefs.getString("currency", "Rs");

        adapter = new ExpenseAdapter(shownExpenses, currency, expense -> openDetail(expense));
        recyclerExpenses.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerExpenses.setAdapter(adapter);

        String[] sortOptions = {"Newest first", "Oldest first", "Highest amount", "Lowest amount"};
        spinnerSort.setAdapter(new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_dropdown_item, sortOptions));
        spinnerSort.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View v, int position, long id) {
                applyFilter();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                applyFilter();
            }
        });

        fabAdd.setOnClickListener(v ->
                startActivity(new Intent(getActivity(), AddExpenseActivity.class)));

        loadExpenses();
    }

    // Gets only the logged-in user's expenses and keeps the list updated live
    private void loadExpenses() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            return;
        }

        listener = db.collection("expenses")
                .whereEqualTo("userId", user.getUid())
                .addSnapshotListener((snapshots, error) -> {
                    if (error != null) {
                        Toast.makeText(getContext(), "Error: " + error.getMessage(),
                                Toast.LENGTH_LONG).show();
                        return;
                    }
                    if (snapshots == null) {
                        return;
                    }
                    allExpenses.clear();
                    for (DocumentSnapshot doc : snapshots.getDocuments()) {
                        Expense expense = doc.toObject(Expense.class);
                        if (expense != null) {
                            expense.setId(doc.getId());
                            allExpenses.add(expense);
                        }
                    }
                    applyFilter();
                });
    }

    // Applies the search text and the sort option, then refreshes the list
    private void applyFilter() {
        String search = etSearch.getText().toString().trim().toLowerCase();

        shownExpenses.clear();
        for (Expense e : allExpenses) {
            String title = e.getTitle() == null ? "" : e.getTitle().toLowerCase();
            String category = e.getCategory() == null ? "" : e.getCategory().toLowerCase();
            if (title.contains(search) || category.contains(search)) {
                shownExpenses.add(e);
            }
        }

        int sortPosition = spinnerSort.getSelectedItemPosition();
        Collections.sort(shownExpenses, (a, b) -> {
            if (sortPosition == 0) {
                return b.getDate().compareTo(a.getDate());       // newest first
            } else if (sortPosition == 1) {
                return a.getDate().compareTo(b.getDate());       // oldest first
            } else if (sortPosition == 2) {
                return Double.compare(b.getAmount(), a.getAmount()); // highest amount
            } else {
                return Double.compare(a.getAmount(), b.getAmount()); // lowest amount
            }
        });

        adapter.notifyDataSetChanged();

        // Message when the list is empty
        if (shownExpenses.isEmpty()) {
            tvEmpty.setVisibility(View.VISIBLE);
        } else {
            tvEmpty.setVisibility(View.GONE);
        }
    }

    // Sends the selected expense to the detail screen with Intent extras (Lab 8)
    private void openDetail(Expense expense) {
        Intent intent = new Intent(getActivity(), ExpenseDetailActivity.class);
        intent.putExtra("id", expense.getId());
        intent.putExtra("title", expense.getTitle());
        intent.putExtra("amount", expense.getAmount());
        intent.putExtra("category", expense.getCategory());
        intent.putExtra("date", expense.getDate());
        intent.putExtra("note", expense.getNote());
        startActivity(intent);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (listener != null) {
            listener.remove();   // stop listening when the screen is gone
        }
    }
}
