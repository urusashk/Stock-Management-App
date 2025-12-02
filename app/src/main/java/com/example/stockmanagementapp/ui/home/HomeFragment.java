package com.example.stockmanagementapp.ui.home;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.fragment.app.Fragment;

import com.example.stockmanagementapp.R;
import com.example.stockmanagementapp.profile;

import database.DatabaseHelper;

public class HomeFragment extends Fragment {
    private TextView balanceTextView;
    private DatabaseHelper databaseHelper;
    private int userId = 1; // Change this to the logged-in user's ID

    public HomeFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout first
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        // Reference UI elements
        balanceTextView = view.findViewById(R.id.available_balance_text);
        ImageView profileIcon = view.findViewById(R.id.profile_icon);

        // Initialize database helper
        databaseHelper = new DatabaseHelper(requireContext());

        // Fetch available balance and update UI
        double balance = databaseHelper.getAvailableBalance(userId);
        balanceTextView.setText("₹" + balance);

        // Set click listener on profile icon
        profileIcon.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), profile.class);
            startActivity(intent);
        });
        return view;
    }
}
