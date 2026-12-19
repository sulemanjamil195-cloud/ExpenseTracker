package com.example.expensetracker;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

// Splash screen with animation (Lab 5)
// Also checks if the user is already logged in (Lab 11)
public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        ImageView imgLogo = findViewById(R.id.imgLogo);
        TextView tvAppName = findViewById(R.id.tvAppName);

        // Animation: the logo fades in and grows, then the name fades in
        imgLogo.setAlpha(0f);
        imgLogo.setScaleX(0.5f);
        imgLogo.setScaleY(0.5f);
        imgLogo.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(1200).start();

        tvAppName.setAlpha(0f);
        tvAppName.animate().alpha(1f).setStartDelay(600).setDuration(1000).start();

        // After 2.5 seconds go to Main (if logged in) or Login
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
            Intent intent;
            if (user != null) {
                intent = new Intent(SplashActivity.this, MainActivity.class);
            } else {
                intent = new Intent(SplashActivity.this, LoginActivity.class);
            }
            startActivity(intent);
            finish();
        }, 2500);
    }
}
