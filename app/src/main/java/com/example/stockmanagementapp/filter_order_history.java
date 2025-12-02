package com.example.stockmanagementapp;

import android.app.DatePickerDialog;
import android.content.Context;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatDialog;

import com.example.stockmanagementapp.R;

import java.util.Calendar;

public class filter_order_history extends AppCompatDialog {

    private Context context;
    private TextView tvSelectedDate;
    private ImageView ivCalendar;
    private SeekBar priceRangeSlider;
    private Button btnReset, btnApply;

    public filter_order_history(@NonNull Context context) {
        super(context);
        this.context = context;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.filter_order_history);

        // Initialize Views
        tvSelectedDate = findViewById(R.id.tv_selected_date);
        ivCalendar = findViewById(R.id.iv_calendar);
        priceRangeSlider = findViewById(R.id.price_range_slider);
        btnReset = findViewById(R.id.btn_reset);
        btnApply = findViewById(R.id.btn_apply);

        // Handle Date Picker
        ivCalendar.setOnClickListener(v -> showDatePicker());

        // Handle SeekBar (Price Range)
        priceRangeSlider.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                tvSelectedDate.setText("₹" + progress); // Show selected price
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        // Handle Reset Button
        btnReset.setOnClickListener(v -> resetFilters());

        // Handle Apply Button
        btnApply.setOnClickListener(v -> applyFilters());
    }

    // Open Date Picker Dialog
    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(context,
                (view, selectedYear, selectedMonth, selectedDay) -> {
                    String selectedDate = selectedDay + "/" + (selectedMonth + 1) + "/" + selectedYear;
                    tvSelectedDate.setText(selectedDate);
                }, year, month, day);

        datePickerDialog.show();
    }

    // Reset Filters
    private void resetFilters() {
        tvSelectedDate.setText("Select Date");
        priceRangeSlider.setProgress(0);
    }

    // Apply Filters (Logic can be added here)
    private void applyFilters() {
        dismiss();
    }
}
