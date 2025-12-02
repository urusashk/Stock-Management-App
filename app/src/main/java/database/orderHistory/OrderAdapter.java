package database.orderHistory;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.stockmanagementapp.R;
import java.util.List;

import database.orderHistory.OrderModel;

public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.OrderViewHolder> {

    private List<OrderModel> orderList;

    public OrderAdapter(List<OrderModel> orderList) {
        this.orderList = orderList;
    }
    public void updateList(List<OrderModel> newList) {
        orderList.clear();
        orderList.addAll(newList);
        notifyDataSetChanged();
    }
    @NonNull
    @Override
    public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        Log.d("RecyclerView", "Inflating order_history_item.xml");
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.order_history_item, parent, false);
        return new OrderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {
        OrderModel order = orderList.get(position);
        Log.d("RecyclerView", "Binding item at position: " + position + " with stock: " + order.getStockName());
        holder.tvStockName.setText(order.getStockName());
        holder.tvOrderType.setText(order.getOrderType());
        holder.tvOrderMode.setText(order.getOrderMode());
        holder.tvNfo.setText(order.getNfo());
        holder.tvExecutedPrice.setText(order.getExecutedPrice());
        holder.tvLtp.setText(order.getLtp());
        holder.tvLotSize.setText(order.getLotSize());
        holder.tvOrderStatus.setText(order.getOrderStatus());
    }

    @Override
    public int getItemCount() {
        return orderList.size();
    }

    public static class OrderViewHolder extends RecyclerView.ViewHolder {
        TextView tvStockName, tvOrderType, tvOrderMode, tvNfo, tvExecutedPrice, tvLtp, tvLotSize, tvOrderStatus;

        public OrderViewHolder(@NonNull View itemView) {
            super(itemView);
            tvStockName = itemView.findViewById(R.id.tv_stock_name);
            tvOrderType = itemView.findViewById(R.id.tv_order_type);
            tvOrderMode = itemView.findViewById(R.id.tv_order_mode);
            tvNfo = itemView.findViewById(R.id.tv_nfo);
            tvExecutedPrice = itemView.findViewById(R.id.tv_executed_price);
            tvLtp = itemView.findViewById(R.id.tv_ltp);
            tvLotSize = itemView.findViewById(R.id.tv_lot_size);
            tvOrderStatus = itemView.findViewById(R.id.tv_order_status);
        }
    }
}
