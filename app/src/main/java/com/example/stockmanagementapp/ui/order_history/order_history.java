package com.example.stockmanagementapp.ui.order_history;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.stockmanagementapp.R;
import java.util.ArrayList;
import java.util.List;

import database.DatabaseHelper;
import database.orderHistory.OrderAdapter;
import database.orderHistory.OrderModel;

public class order_history extends Fragment {

    private RecyclerView recyclerView;
    private OrderAdapter orderAdapter;
    private List<OrderModel> orderList;
    private DatabaseHelper dbHelper;
    private SQLiteDatabase database;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_order_history, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        recyclerView = view.findViewById(R.id.recycler_view_orders);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        dbHelper = new DatabaseHelper(getContext());
        database = dbHelper.getReadableDatabase();

        orderList = new ArrayList<>();
        orderAdapter = new OrderAdapter(orderList);
        recyclerView.setAdapter(orderAdapter);

        loadOrderHistory();

        EditText searchEditText = view.findViewById(R.id.et_search);
        searchEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterOrders(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }
    private void filterOrders(String query) {
        List<OrderModel> filteredList = new ArrayList<>();
        for (OrderModel order : orderList) {
            if (order.getStockName().toLowerCase().contains(query.toLowerCase())) {
                filteredList.add(order);
            }
        }
        orderAdapter.updateList(filteredList);
    }
    private void loadOrderHistory() {
        orderList.clear();  // Clear list before adding new data

        String query = "SELECT DISTINCT s.stock_name, oh.order_type, oh.order_mode, 'NFO' as nfo, " +
                "oh.price as executed_price, s.ltp, " +
                "oh.qty || '/14 Lots (1 Lot = 50)' as lot_size, us.status " +
                "FROM OrderHistory oh " +
                "LEFT JOIN UserStocks us ON oh.stock_id = us.stock_id " +
                "LEFT JOIN Stocks s ON oh.stock_id = s.stock_id";

        Cursor cursor = database.rawQuery(query, null);

        if (cursor != null) {
            while (cursor.moveToNext()) {
                String stockName = cursor.getString(0);
                String orderType = cursor.getString(1);
                String orderMode = cursor.getString(2);
                String nfo = cursor.getString(3);
                String executedPrice = "₹" + cursor.getString(4);
                String ltp = "₹" + cursor.getString(5);
                String lotSize = cursor.getString(6);
                String orderStatus = cursor.getString(7);

                OrderModel order = new OrderModel(stockName, orderType, orderMode, nfo, executedPrice, ltp, lotSize, orderStatus);

                if (!orderList.contains(order)) {  // Prevent duplicates
                    orderList.add(order);
                }
            }
            cursor.close();
        }
        orderAdapter.notifyDataSetChanged();
    }

}
