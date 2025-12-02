package com.example.stockmanagementapp;

import android.content.Intent;
import android.graphics.SurfaceTexture;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.util.Patterns;
import android.view.Surface;
import android.view.TextureView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import java.io.IOException;
import java.util.regex.Pattern;

import database.UserDatabaseHelper;

public class signup extends AppCompatActivity {

    private TextureView videoBackground;
    private MediaPlayer mediaPlayer;
    private UserDatabaseHelper userDB;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Hide the status bar and make it fullscreen
        getSupportActionBar().hide(); // Hides the ActionBar

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_signup);

        // Initialize TextureView
        videoBackground = findViewById(R.id.video_background);
        videoBackground.setSurfaceTextureListener(new TextureView.SurfaceTextureListener() {
            @Override
            public void onSurfaceTextureAvailable(SurfaceTexture surfaceTexture, int width, int height) {
                playVideo(new Surface(surfaceTexture));
            }

            @Override
            public void onSurfaceTextureSizeChanged(SurfaceTexture surfaceTexture, int width, int height) {}

            @Override
            public boolean onSurfaceTextureDestroyed(SurfaceTexture surfaceTexture) {
                return false;
            }

            @Override
            public void onSurfaceTextureUpdated(SurfaceTexture surfaceTexture) {}
        });

        // Initialize Database Helper
        userDB = new UserDatabaseHelper(this);

        // Initialize UI Elements
        EditText etFullName = findViewById(R.id.et_fullname);
        EditText etPhone = findViewById(R.id.et_phone);
        EditText etEmail = findViewById(R.id.et_email);
        EditText etUsername = findViewById(R.id.et_username);
        EditText etPassword = findViewById(R.id.et_password);
        EditText etConfirmPassword = findViewById(R.id.et_confirm_password);
        Button btnSignup = findViewById(R.id.btn_signup);
        TextView tvLogin = findViewById(R.id.tv_login);

        // Navigate to Login Page
        tvLogin.setOnClickListener(v -> {
            Intent intent = new Intent(signup.this, login.class);
            startActivity(intent);
        });

        // Handle Sign-Up
        btnSignup.setOnClickListener(v -> {
            String fullname = etFullName.getText().toString().trim();
            String phone = etPhone.getText().toString().trim();
            String email = etEmail.getText().toString().trim();
            String username = etUsername.getText().toString().trim();
            String password = etPassword.getText().toString().trim();
            String confirmPassword = etConfirmPassword.getText().toString().trim();

            // Validations
            if (!validateFullName(fullname)) {
                etFullName.setError("Full name must be at least 3 characters and contain only letters.");
                return;
            }

            if (!validatePhone(phone)) {
                etPhone.setError("Enter a valid 10-digit phone number.");
                return;
            }

            if (!validateEmail(email)) {
                etEmail.setError("Enter a valid email address.");
                return;
            }

            if (!validateUsername(username)) {
                etUsername.setError("Username must be at least 5 characters and contain only letters and numbers.");
                return;
            }

            if (!validatePassword(password)) {
                etPassword.setError("Password must be at least 6 characters and include a letter, number, and special character.");
                return;
            }

            if (!password.equals(confirmPassword)) {
                etConfirmPassword.setError("Passwords do not match.");
                return;
            }

            if (userDB.isUserExists(username)) {
                Toast.makeText(signup.this, "Username already exists", Toast.LENGTH_SHORT).show();
            } else {
                boolean isInserted = userDB.insertUser(fullname, phone, email, username, password);
                if (isInserted) {
                    Toast.makeText(signup.this, "User Registered Successfully", Toast.LENGTH_SHORT).show();
                    startActivity(new Intent(signup.this, login.class)); // Redirect to Login
                    finish();
                } else {
                    Toast.makeText(signup.this, "Registration Failed", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    // Full Name Validation
    private boolean validateFullName(String fullname) {
        return fullname.matches("^[a-zA-Z ]{3,}$"); // Only letters and space, at least 3 characters
    }

    // Phone Validation
    private boolean validatePhone(String phone) {
        return phone.matches("^[0-9]{10}$"); // Must be exactly 10 digits
    }

    // Email Validation
    private boolean validateEmail(String email) {
        return Patterns.EMAIL_ADDRESS.matcher(email).matches(); // Uses Android's built-in email pattern matcher
    }

    // Username Validation
    private boolean validateUsername(String username) {
        return username.matches("^[a-zA-Z0-9]{5,}$"); // Alphanumeric, at least 5 characters
    }

    // Password Validation
    private boolean validatePassword(String password) {
        Pattern PASSWORD_PATTERN = Pattern.compile(
                "^(?=.*[a-zA-Z])(?=.*[0-9])(?=.*[@#$%^&+=!]).{6,}$"
        );
        return PASSWORD_PATTERN.matcher(password).matches(); // At least 6 characters, with a letter, number, and special character
    }

    private void playVideo(Surface surface) {
        try {
            mediaPlayer = new MediaPlayer();
            Uri videoUri = Uri.parse("android.resource://" + getPackageName() + "/" + R.raw.stocks);
            mediaPlayer.setDataSource(this, videoUri);
            mediaPlayer.setSurface(surface);
            mediaPlayer.setLooping(true);
            mediaPlayer.prepare();
            mediaPlayer.start();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }
        userDB.close(); // Close database connection
    }
}
