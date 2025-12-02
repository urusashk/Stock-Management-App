package com.example.stockmanagementapp;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import database.UserDatabaseHelper;

public class forgot_password extends AppCompatActivity {

    private EditText etEmail;
    private Button btnResetPassword;
    private TextView tvBackToLogin;
    private UserDatabaseHelper userDB; // Database Helper

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);
        getSupportActionBar().hide(); // Hide ActionBar

        // Initialize UI Elements
        etEmail = findViewById(R.id.et_email);
        btnResetPassword = findViewById(R.id.btn_reset_password);
        tvBackToLogin = findViewById(R.id.tv_back_to_login);
        userDB = new UserDatabaseHelper(this); // Initialize Database

        // Handle Reset Password Click
        btnResetPassword.setOnClickListener(v -> resetPassword());

        // Navigate Back to Login
        tvBackToLogin.setOnClickListener(v -> {
            Intent intent = new Intent(forgot_password.this, login.class);
            startActivity(intent);
            finish();
        });
    }

    private void resetPassword() {
        String email = etEmail.getText().toString().trim();

        // Validate email
        if (TextUtils.isEmpty(email)) {
            etEmail.setError("Enter your email");
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Enter a valid email");
            return;
        }

        // Check if email exists in the database
        if (!userDB.isEmailRegistered(email)) {
            Toast.makeText(forgot_password.this, "Email not found!", Toast.LENGTH_SHORT).show();
            return;
        }

        // Show dialog to enter new password
        showResetDialog(email);
    }

    private void showResetDialog(String email) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Reset Password");

        final EditText newPasswordInput = new EditText(this);
        newPasswordInput.setHint("Enter New Password");
        builder.setView(newPasswordInput);

        builder.setPositiveButton("Reset", (dialog, which) -> {
            String newPassword = newPasswordInput.getText().toString().trim();

            if (newPassword.isEmpty()) {
                Toast.makeText(forgot_password.this, "Password cannot be empty!", Toast.LENGTH_SHORT).show();
                return;
            }

            // Update password in database
            boolean isUpdated = userDB.updatePassword(email, newPassword);
            if (isUpdated) {
                Toast.makeText(forgot_password.this, "Password Reset Successfully!", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(forgot_password.this, login.class));
                finish();
            } else {
                Toast.makeText(forgot_password.this, "Password Reset Failed!", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());

        builder.show();
    }
}
