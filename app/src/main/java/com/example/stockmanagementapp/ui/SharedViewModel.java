package com.example.stockmanagementapp.ui;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

public class SharedViewModel extends ViewModel {
    private final MutableLiveData<Double> balance = new MutableLiveData<>();

    // Constructor to set an initial balance
    public SharedViewModel() {
        // Set an initial balance, for example 10000
        balance.setValue(10000.0);
    }

    public void setBalance(double newBalance) {
        balance.setValue(newBalance);
    }

    public LiveData<Double> getBalance() {
        // Ensure a default value if not set
        if (balance.getValue() == null) {
            balance.setValue(0.0);
        }
        return balance;
    }
}