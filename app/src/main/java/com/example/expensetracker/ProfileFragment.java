package com.example.expensetracker;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;

import java.util.HashMap;
import java.util.Map;

// Profile + settings screen
// - user profile stored in Firestore (Lab 11)
// - settings stored in SharedPreferences (Lab 8)
// - online image loaded with Glide (Lab 4)
public class ProfileFragment extends Fragment {

    private ImageView imgBanner;
    private TextView tvName, tvEmail;
    private EditText etName, etCurrency, etBudget;
    private Button btnUpdateName, btnSaveSettings, btnFeedback, btnLogout;

    private FirebaseFirestore db;
    private FirebaseUser user;
    private SharedPreferences prefs;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        imgBanner = view.findViewById(R.id.imgBanner);
        tvName = view.findViewById(R.id.tvName);
        tvEmail = view.findViewById(R.id.tvEmail);
        etName = view.findViewById(R.id.etName);
        etCurrency = view.findViewById(R.id.etCurrency);
        etBudget = view.findViewById(R.id.etBudget);
        btnUpdateName = view.findViewById(R.id.btnUpdateName);
        btnSaveSettings = view.findViewById(R.id.btnSaveSettings);
        btnFeedback = view.findViewById(R.id.btnFeedback);
        btnLogout = view.findViewById(R.id.btnLogout);

        db = FirebaseFirestore.getInstance();
        user = FirebaseAuth.getInstance().getCurrentUser();
        prefs = requireContext().getSharedPreferences("settings", Context.MODE_PRIVATE);

        // Online image with Glide (shows the local logo while loading or if it fails)
        Glide.with(this)
                .load("https://picsum.photos/seed/expense/800/400")
                .placeholder(R.drawable.ic_logo)
                .error(R.drawable.ic_logo)
                .centerCrop()
                .into(imgBanner);

        loadProfile();
        loadSettings();

        btnUpdateName.setOnClickListener(v -> updateName());
        btnSaveSettings.setOnClickListener(v -> saveSettings());
        btnFeedback.setOnClickListener(v ->
                startActivity(new Intent(getActivity(), FeedbackActivity.class)));
        btnLogout.setOnClickListener(v -> logout());
    }

    // Reads the profile from Firestore
    private void loadProfile() {
        if (user == null) {
            return;
        }
        tvEmail.setText(user.getEmail());

        db.collection("users").document(user.getUid()).get()
                .addOnSuccessListener(doc -> {
                    if (!isAdded()) {
                        return;
                    }
                    String name = doc.getString("name");
                    if (name != null) {
                        tvName.setText(name);
                        etName.setText(name);
                    }
                });
    }

    // Updates the name in Firestore
    private void updateName() {
        String name = etName.getText().toString().trim();
        if (name.isEmpty()) {
            etName.setError("Name is required");
            return;
        }
        if (user == null) {
            return;
        }

        Map<String, Object> data = new HashMap<>();
        data.put("name", name);
        db.collection("users").document(user.getUid()).set(data, SetOptions.merge())
                .addOnSuccessListener(unused -> {
                    tvName.setText(name);
                    Toast.makeText(getContext(), "Name updated", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(getContext(), "Error: " + e.getMessage(),
                                Toast.LENGTH_LONG).show());
    }

    // Shows the saved settings in the boxes
    private void loadSettings() {
        etCurrency.setText(prefs.getString("currency", "Rs"));
        float budget = prefs.getFloat("budget", 0f);
        if (budget > 0) {
            etBudget.setText(String.valueOf(budget));
        }
    }

    // Saves the settings in SharedPreferences
    private void saveSettings() {
        String currency = etCurrency.getText().toString().trim();
        String budgetText = etBudget.getText().toString().trim();

        if (currency.isEmpty()) {
            etCurrency.setError("Currency is required");
            return;
        }

        float budget = 0f;
        if (!budgetText.isEmpty()) {
            try {
                budget = Float.parseFloat(budgetText);
            } catch (NumberFormatException e) {
                etBudget.setError("Enter a valid number");
                return;
            }
        }

        prefs.edit().putString("currency", currency).putFloat("budget", budget).apply();
        Toast.makeText(getContext(), "Settings saved", Toast.LENGTH_SHORT).show();
    }

    // Logs out and goes back to the Login screen
    private void logout() {
        FirebaseAuth.getInstance().signOut();
        requireContext().getSharedPreferences("session", Context.MODE_PRIVATE).edit().clear().apply();

        Intent intent = new Intent(getActivity(), LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }
}
