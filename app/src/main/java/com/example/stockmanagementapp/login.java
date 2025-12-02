package com.example.stockmanagementapp;

import android.content.Intent;
import android.graphics.SurfaceTexture;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.view.Surface;
import android.view.TextureView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.io.IOException;

import database.UserDatabaseHelper;

public class login extends AppCompatActivity {

    private TextureView videoBackground;
    private MediaPlayer mediaPlayer;
    private database.UserDatabaseHelper userDB;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getSupportActionBar().hide(); // Hide ActionBar
        setContentView(R.layout.activity_login);

        // Initialize Database Helper
        userDB = new UserDatabaseHelper(this);

        // Initialize TextureView for Background Video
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

        // Initialize UI Elements
        EditText etUsername = findViewById(R.id.et_username);
        EditText etPassword = findViewById(R.id.et_password);
        Button btnLogin = findViewById(R.id.btn_login);
        TextView tvSignup = findViewById(R.id.tv_signup);
        TextView tvForgotPassword = findViewById(R.id.tv_forgot_password);

        // Navigate to Signup Page
        tvSignup.setOnClickListener(v -> {
            Intent intent = new Intent(login.this, signup.class);
            startActivity(intent);
        });

        // Handle Forgot Password
        tvForgotPassword.setOnClickListener(v -> {
            Intent intent = new Intent(login.this, forgot_password.class);
            startActivity(intent);
        });

        // Handle Login Button Click
        btnLogin.setOnClickListener(v -> {
            String username = etUsername.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            // Validation: Check for empty fields
            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(login.this, "Please enter both username and password", Toast.LENGTH_SHORT).show();
                return;
            }

            // Validation: Username must be at least 4 characters
            if (username.length() < 4) {
                Toast.makeText(login.this, "Username must be at least 4 characters long", Toast.LENGTH_SHORT).show();
                return;
            }

            // Validation: Restrict username to alphanumeric characters
            if (!username.matches("[a-zA-Z0-9]+")) {
                Toast.makeText(login.this, "Username can only contain letters and numbers", Toast.LENGTH_SHORT).show();
                return;
            }

            // Validation: Password must be at least 6 characters long
            if (password.length() < 3) {
                Toast.makeText(login.this, "Password must be at least 6 characters long", Toast.LENGTH_SHORT).show();
                return;
            }

            // Check User Credentials from Database
            if (userDB.checkUser(username, password)) {
                Toast.makeText(login.this, "Login Successful!", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(login.this, MainActivity.class); // Redirect to Dashboard
                startActivity(intent);
                finish(); // Close Login Activity
            } else {
                Toast.makeText(login.this, "Invalid Username or Password", Toast.LENGTH_SHORT).show();
            }
        });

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
