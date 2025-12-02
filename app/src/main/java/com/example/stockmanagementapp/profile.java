package com.example.stockmanagementapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import database.User;
import database.UserDatabaseHelper;

public class profile extends AppCompatActivity {

    private TextView userName, userUsername, userEmail, userPhone;
    private UserDatabaseHelper userDB;
    private String loggedInUsername;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getSupportActionBar().hide(); // Hide ActionBar
        setContentView(R.layout.activity_profile);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize UI Elements
        userName = findViewById(R.id.user_name);
        userUsername = findViewById(R.id.user_username);
        userEmail = findViewById(R.id.user_email);
        userPhone = findViewById(R.id.user_phone);
        userDB = new UserDatabaseHelper(this); // Initialize Database Helper

        // Get logged-in user from SharedPreferences
        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        loggedInUsername = prefs.getString("loggedInUser", null);

        if (loggedInUsername == null) {
            Toast.makeText(this, "User not logged in!", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, login.class)); // Redirect to login page
            finish();
            return;
        }

        // Load User Profile
        loadUserProfile(loggedInUsername);

        // Edit Profile Button Click
        Button editProfileButton = findViewById(R.id.btn_edit_profile);
        editProfileButton.setOnClickListener(v -> {
            Intent intent = new Intent(profile.this, edit_profile.class);
            startActivity(intent);
        });

        // Back Button Click
        ImageButton btnBack = findViewById(R.id.btn_back);
        btnBack.setOnClickListener(v -> {
            finish();  // Closes the profile activity
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Reload user data when returning from edit_profile
        loadUserProfile(loggedInUsername);
    }

    private void loadUserProfile(String username) {
        User user = userDB.getUserDetails(username);

        if (user != null) {
            userName.setText(user.getFullname());
            userUsername.setText(user.getUsername());
            userEmail.setText(user.getEmail());
            userPhone.setText(user.getPhone());
        } else {
            Toast.makeText(this, "Failed to load user data", Toast.LENGTH_SHORT).show();
        }
    }
}
