package com.example.expensetracker;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ServerValue;

import java.util.HashMap;
import java.util.Map;

// Feedback screen: saves feedback in the Firebase Realtime Database (Lab 9)
public class FeedbackActivity extends AppCompatActivity {

    private EditText etMessage;
    private Button btnSend, btnBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_feedback);

        etMessage = findViewById(R.id.etMessage);
        btnSend = findViewById(R.id.btnSend);
        btnBack = findViewById(R.id.btnBack);

        btnSend.setOnClickListener(v -> sendFeedback());
        btnBack.setOnClickListener(v -> finish());
    }

    // Pushes one feedback entry under the "feedback" node
    private void sendFeedback() {
        String message = etMessage.getText().toString().trim();
        if (message.isEmpty()) {
            etMessage.setError("Please write your feedback");
            return;
        }

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        String userId = (user == null) ? "unknown" : user.getUid();

        Map<String, Object> feedback = new HashMap<>();
        feedback.put("userId", userId);
        feedback.put("message", message);
        feedback.put("timestamp", ServerValue.TIMESTAMP);

        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("feedback");
        btnSend.setEnabled(false);
        ref.push().setValue(feedback)
                .addOnSuccessListener(unused -> {
                    Toast.makeText(FeedbackActivity.this, "Thank you for your feedback!",
                            Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    btnSend.setEnabled(true);
                    Toast.makeText(FeedbackActivity.this, "Error: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
    }
}
