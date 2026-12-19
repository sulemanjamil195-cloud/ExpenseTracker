package com.example.expensetracker;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;

// Home screen: Bottom Navigation with 3 fragments (Lab 6)
public class MainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNav;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        bottomNav = findViewById(R.id.bottomNav);

        // Email sent from the Login screen (Lab 5)
        String email = getIntent().getStringExtra("email");
        if (email != null) {
            Toast.makeText(this, "Welcome " + email, Toast.LENGTH_SHORT).show();
        }

        // Show the expense list first
        if (savedInstanceState == null) {
            loadFragment(new ExpenseListFragment());
        }

        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_expenses) {
                loadFragment(new ExpenseListFragment());
            } else if (id == R.id.nav_stats) {
                loadFragment(new StatsFragment());
            } else if (id == R.id.nav_profile) {
                loadFragment(new ProfileFragment());
            }
            return true;
        });
    }

    // Puts a fragment inside the container using the FragmentManager
    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .commit();
    }
}
