package com.example.stockmanagementapp.ui.financial_overview;

import androidx.lifecycle.ViewModelProvider;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.example.stockmanagementapp.R;
import database.DatabaseHelper;

public class financial_overview extends Fragment {

    private FinancialOverviewViewModel mViewModel;
    private Button btnAddMoney;
    private TextView tvAvailableBalance;
    private DatabaseHelper databaseHelper;
    private int userId = 1; // Replace with actual logged-in user ID

    public static financial_overview newInstance() {
        return new financial_overview();
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_financial_overview, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        mViewModel = new ViewModelProvider(this).get(FinancialOverviewViewModel.class);

        // Initialize views
        btnAddMoney = view.findViewById(R.id.btn_add_money);
        tvAvailableBalance = view.findViewById(R.id.tv_available_balance); // Ensure TextView ID exists

        // Initialize DatabaseHelper
        databaseHelper = new DatabaseHelper(requireContext());

        // Fetch balance from database
        double balance = databaseHelper.getAvailableBalance(userId);

        // Update TextView with balance
        tvAvailableBalance.setText("₹ " + String.format("%,.2f", balance)); // Formats with commas

        // Set click listener for button
        if (btnAddMoney != null) {
            btnAddMoney.setOnClickListener(v -> {
                Toast.makeText(requireContext(), "Add Money Feature Coming Soon!", Toast.LENGTH_SHORT).show();
            });
        }
    }
}
