package com.example.stockmanagementapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import database.User;
import database.UserDatabaseHelper;

public class edit_profile extends AppCompatActivity {

    private EditText etFullName, etUsername, etEmail, etPhone, etPassword, etConfirmPassword;
    private UserDatabaseHelper userDB;
    private String loggedInUsername;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);
        getSupportActionBar().hide(); // Hide ActionBar

        // Initialize UI Elements
        etFullName = findViewById(R.id.edit_name);
        etUsername = findViewById(R.id.edit_username);
        etEmail = findViewById(R.id.edit_email);
        etPhone = findViewById(R.id.edit_phone);
        etPassword = findViewById(R.id.edit_password);
        etConfirmPassword = findViewById(R.id.edit_confirm_pass);
        Button saveButton = findViewById(R.id.btn_save_changes);
        ImageButton backButton = findViewById(R.id.btn_back);

        userDB = new UserDatabaseHelper(this);

        // Get logged-in username from SharedPreferences
        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        loggedInUsername = prefs.getString("loggedInUser", null);

        if (loggedInUsername != null) {
            loadUserDetails(loggedInUsername);
        } else {
            Toast.makeText(this, "User not logged in!", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, login.class));
            finish();
        }

        // Back Button Click
        backButton.setOnClickListener(v -> finish());

        // Save Changes Button Click
        saveButton.setOnClickListener(v -> updateUserProfile());
    }

    private void loadUserDetails(String username) {
        User user = userDB.getUserDetails(username);

        if (user != null) {
            etFullName.setText(user.getFullname());
            etUsername.setText(user.getUsername());
            etEmail.setText(user.getEmail());
            etPhone.setText(user.getPhone());
        }
    }

    private void updateUserProfile() {
        String newFullName = etFullName.getText().toString().trim();
        String newUsername = etUsername.getText().toString().trim();
        String newEmail = etEmail.getText().toString().trim();
        String newPhone = etPhone.getText().toString().trim();
        String newPassword = etPassword.getText().toString().trim();
        String confirmPassword = etConfirmPassword.getText().toString().trim();

        // Validate inputs
        if (TextUtils.isEmpty(newFullName) || TextUtils.isEmpty(newUsername) || TextUtils.isEmpty(newEmail) || TextUtils.isEmpty(newPhone)) {
            Toast.makeText(this, "All fields except password are required!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!TextUtils.isEmpty(newPassword) && !newPassword.equals(confirmPassword)) {
            Toast.makeText(this, "Passwords do not match!", Toast.LENGTH_SHORT).show();
            return;
        }

        // Update database
        boolean isUpdated = userDB.updateUserProfile(loggedInUsername, newFullName, newUsername, newEmail, newPhone, newPassword);

        if (isUpdated) {
            Toast.makeText(this, "Profile Updated Successfully!", Toast.LENGTH_SHORT).show();

            // Update stored username in SharedPreferences (if changed)
            SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
            SharedPreferences.Editor editor = prefs.edit();
            editor.putString("loggedInUser", newUsername); // Update username
            editor.apply();

            // Redirect to Profile Activity
            Intent intent = new Intent(edit_profile.this, profile.class);
            startActivity(intent);
            finish();
        } else {
            Toast.makeText(this, "Update Failed!", Toast.LENGTH_SHORT).show();
        }
    }
}
