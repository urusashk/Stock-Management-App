package com.example.stockmanagementapp.ui.stocks_marketplace;

import androidx.lifecycle.ViewModelProvider;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.example.stockmanagementapp.R;

public class stocks_marketplace extends Fragment {

    private StocksMarketplaceViewModel mViewModel;

    public static stocks_marketplace newInstance() {
        return new stocks_marketplace();
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_stock_marketplace, container, false);
    }

    @Override
    public void onActivityCreated(@Nullable Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
        mViewModel = new ViewModelProvider(this).get(StocksMarketplaceViewModel.class);
        // TODO: Use the ViewModel

    }

}