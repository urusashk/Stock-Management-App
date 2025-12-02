package com.example.stockmanagementapp.ui.stocks_marketplace;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.stockmanagementapp.R;
import com.example.stockmanagementapp.ui.SharedViewModel;
import java.text.DecimalFormat;
import java.util.List;
import java.util.concurrent.Executors;
import database.Company;
import database.CompanyDatabaseHelper;
import database.DatabaseHelper;

public class StockAdapter extends RecyclerView.Adapter<StockAdapter.StockViewHolder> {

    private List<Company> companies;
    private final DatabaseHelper databaseHelper;
    private final CompanyDatabaseHelper companyDbHelper;
    private final SharedViewModel sharedViewModel;
    private final Context context;
    private final int userId = 1; // Replace with actual user ID

    public StockAdapter(List<Company> companies,
                        DatabaseHelper databaseHelper,
                        CompanyDatabaseHelper companyDbHelper,
                        SharedViewModel sharedViewModel,
                        Context context) {
        this.companies = companies;
        this.databaseHelper = databaseHelper;
        this.companyDbHelper = companyDbHelper;
        this.sharedViewModel = sharedViewModel;
        this.context = context;
    }

    @NonNull
    @Override
    public StockViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_stock, parent, false);
        return new StockViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull StockViewHolder holder, int position) {
        Company company = companies.get(position);
        holder.bind(company);

        holder.btnBuy.setOnClickListener(v -> {
            // Ensure we get the current balance
            Double currentBalance = sharedViewModel.getBalance().getValue();
            if (currentBalance == null) {
                currentBalance = 0.0;
            }

            double stockPrice = company.getSharePrice();
            int availableShares = company.getSharesQty();

            // Detailed logging
            Log.d("BuyStock", "Current Balance: " + currentBalance);
            Log.d("BuyStock", "Stock Price: " + stockPrice);
            Log.d("BuyStock", "Available Shares: " + availableShares);

            // Check if the user has enough balance and shares are available
            if (availableShares <= 0) {
                Toast.makeText(context, "No shares available!", Toast.LENGTH_SHORT).show();
                return;
            }

            if (currentBalance >= stockPrice) {
                Executors.newSingleThreadExecutor().execute(() -> {
                    // Use the more robust balance update method
                    boolean balanceUpdated = databaseHelper.updateBalance_Mehndi(userId, -stockPrice);
                    boolean sharesUpdated = companyDbHelper.updateShares(company.getCompanyId(), -1);
                    boolean userStockAdded = databaseHelper.addUserStock(userId, company.getCompanyId(), stockPrice);

                    if (balanceUpdated && sharesUpdated && userStockAdded) {
                        // Fetch the new balance directly from the database
                        double newBalance = databaseHelper.getAvailableBalance(userId);
                        int newShares = companyDbHelper.getCompanyById(company.getCompanyId()).getSharesQty();

                        ((android.app.Activity) context).runOnUiThread(() -> {
                            // Update the shared view model with the new balance
                            sharedViewModel.setBalance(newBalance);

                            // Update the local company data
                            company.setSharesQty(newShares);
                            notifyItemChanged(position);

                            Toast.makeText(context, "Stock Purchased Successfully!", Toast.LENGTH_SHORT).show();
                        });
                    } else {
                        ((android.app.Activity) context).runOnUiThread(() -> {
                            Toast.makeText(context, "Transaction Failed! Check balance or shares.", Toast.LENGTH_SHORT).show();

                            // Log specific failure reasons
                            Log.e("BuyStock", "Balance Updated: " + balanceUpdated);
                            Log.e("BuyStock", "Shares Updated: " + sharesUpdated);
                            Log.e("BuyStock", "User Stock Added: " + userStockAdded);
                        });
                    }
                });
            } else {
                Toast.makeText(context, "Insufficient funds!", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public int getItemCount() {
        return companies.size();
    }

    public void updateData(List<Company> newCompanies) {
        companies = newCompanies;
        notifyDataSetChanged();
    }

    static class StockViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvCompanyName;
        private final TextView tvPrice;
        private final TextView tvQuantity;
        private final Button btnBuy;

        public StockViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCompanyName = itemView.findViewById(R.id.tv_company_name);
            tvPrice = itemView.findViewById(R.id.tv_price);
            tvQuantity = itemView.findViewById(R.id.tv_quantity);
            btnBuy = itemView.findViewById(R.id.btn_buy);
        }

        public void bind(Company company) {
            tvCompanyName.setText(company.getCompanyName());
            DecimalFormat df = new DecimalFormat("$#,###.##");
            tvPrice.setText(df.format(company.getSharePrice()));
            tvQuantity.setText(String.format("Qty: %,d", company.getSharesQty()));
        }
    }
}
