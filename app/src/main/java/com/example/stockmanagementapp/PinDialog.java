package com.example.stockmanagementapp;

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.widget.Button;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class PinDialog extends Dialog {

    public interface PinDialogListener {
        void onPinEntered(String pin);
    }

    private final PinDialogListener listener;

    public PinDialog(Context context, PinDialogListener listener) {
        super(context);
        this.listener = listener;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.dialog_pin);

        TextInputEditText etPin = findViewById(R.id.et_pin);
        TextInputLayout tilPin = findViewById(R.id.til_pin);
        Button btnSubmit = findViewById(R.id.btn_submit_pin);

        btnSubmit.setOnClickListener(v -> {
            String pin = etPin.getText().toString().trim();
            if (pin.length() == 4) {
                listener.onPinEntered(pin);
                dismiss();
            } else {
                tilPin.setError("Invalid 4-digit PIN");
            }
        });
    }
}
