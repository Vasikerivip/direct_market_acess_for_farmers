package com.example.capstone_project_2025;

import android.annotation.SuppressLint;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.NavigationUI;

public class MainActivity extends AppCompatActivity {

    BottomNavigationView bottomNav;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        bottomNav = findViewById(R.id.bottom_nav);

        // ✅ SAFER way to get NavController
        NavHostFragment navHostFragment =
                (NavHostFragment) getSupportFragmentManager().findFragmentById(R.id.nav_host);
        NavController navController = navHostFragment.getNavController();

        // ✅ Attach bottom navigation
        NavigationUI.setupWithNavController(bottomNav, navController);

        // ✅ Handle role navigation
        String role = getIntent().getStringExtra("role");

        if ("Buyer".equals(role)) {
            navController.navigate(R.id.nav_buyer);
            bottomNav.setSelectedItemId(R.id.nav_buyer);
        } else {
            navController.navigate(R.id.nav_farmer);
            bottomNav.setSelectedItemId(R.id.nav_farmer);
        }

    }
}
