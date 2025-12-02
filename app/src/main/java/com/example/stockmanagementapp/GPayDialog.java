package com.example.stockmanagementapp;

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import database.DatabaseHelper;

public class GPayDialog extends Dialog {

    private DatabaseHelper databaseHelper;
    private EditText etGPayNumber, etAmount, etNote;
    private Button btnConfirm;
    private int userId = 1; // Replace with actual logged-in user ID

    public GPayDialog(Context context) {
        super(context);
        this.databaseHelper = new DatabaseHelper(context);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.dialog_gpay); // Ensure XML matches this layout

        // Initialize fields
        etGPayNumber = findViewById(R.id.et_gpay_number);
        etAmount = findViewById(R.id.et_amount);
        etNote = findViewById(R.id.et_note);
        btnConfirm = findViewById(R.id.btn_confirm);

        // Handle Confirm Payment Button
        btnConfirm.setOnClickListener(v -> processPayment());
    }

    private void processPayment() {
        String amountStr = etAmount.getText().toString().trim();

        if (amountStr.isEmpty()) {
            Toast.makeText(getContext(), "Enter a valid amount", Toast.LENGTH_SHORT).show();
            return;
        }

        double amount = Double.parseDouble(amountStr);

        if (amount <= 0) {
            Toast.makeText(getContext(), "Amount must be greater than zero", Toast.LENGTH_SHORT).show();
            return;
        }

        // Update balance in database
        boolean success = databaseHelper.updateBalance(userId, amount);

        if (success) {
            Toast.makeText(getContext(), "Balance updated successfully!", Toast.LENGTH_SHORT).show();
            dismiss(); // Close dialog
        } else {
            Toast.makeText(getContext(), "Failed to update balance", Toast.LENGTH_SHORT).show();
        }
    }

    public interface GPayDialogListener {
    }
}