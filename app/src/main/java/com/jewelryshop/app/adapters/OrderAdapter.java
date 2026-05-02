package com.jewelryshop.app.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.jewelryshop.app.R;
import com.jewelryshop.app.models.Order;

import java.util.List;

public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.ViewHolder> {

    private Context context;
    private List<Order> orders;

    public OrderAdapter(Context context, List<Order> orders) {
        this.context = context;
        this.orders = orders;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_order, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Order order = orders.get(position);

        holder.tvOrderId.setText(String.format("Order #%d", order.getId()));
        holder.tvOrderDate.setText(order.getDateTime());
        holder.tvOrderTotal.setText(String.format("₹%,.0f", order.getTotalAmount()));
        holder.tvOrderStatus.setText(order.getStatus());
        holder.tvItemCount.setText(String.format("%d item(s)", order.getOrderItems().size()));
        holder.tvAddress.setText(order.getAddress());

        // Build order items list
        holder.llOrderItems.removeAllViews();
        for (Order.OrderItem item : order.getOrderItems()) {
            View itemView = LayoutInflater.from(context).inflate(R.layout.item_order_product, holder.llOrderItems, false);
            TextView tvName = itemView.findViewById(R.id.tvOrderItemName);
            TextView tvQty = itemView.findViewById(R.id.tvOrderItemQty);
            TextView tvPrice = itemView.findViewById(R.id.tvOrderItemPrice);

            tvName.setText(item.getProductName());
            tvQty.setText(String.format("x%d", item.getQuantity()));
            tvPrice.setText(String.format("₹%,.0f", item.getItemTotal()));

            holder.llOrderItems.addView(itemView);
        }

        // Toggle items visibility
        boolean isExpanded = holder.llOrderItems.getVisibility() == View.VISIBLE;
        holder.cardView.setOnClickListener(v -> {
            boolean expanded = holder.llOrderItems.getVisibility() == View.VISIBLE;
            holder.llOrderItems.setVisibility(expanded ? View.GONE : View.VISIBLE);
            holder.tvExpandHint.setText(expanded ? "Tap to view items" : "Tap to collapse");
        });
    }

    @Override
    public int getItemCount() {
        return orders.size();
    }

    public void updateList(List<Order> newOrders) {
        this.orders = newOrders;
        notifyDataSetChanged();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        CardView cardView;
        TextView tvOrderId, tvOrderDate, tvOrderTotal, tvOrderStatus, tvItemCount, tvExpandHint, tvAddress;
        LinearLayout llOrderItems;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = itemView.findViewById(R.id.cardOrder);
            tvOrderId = itemView.findViewById(R.id.tvOrderId);
            tvOrderDate = itemView.findViewById(R.id.tvOrderDate);
            tvOrderTotal = itemView.findViewById(R.id.tvOrderTotal);
            tvOrderStatus = itemView.findViewById(R.id.tvOrderStatus);
            tvItemCount = itemView.findViewById(R.id.tvOrderItemCount);
            tvExpandHint = itemView.findViewById(R.id.tvExpandHint);
            tvAddress = itemView.findViewById(R.id.tvOrderAddress);
            llOrderItems = itemView.findViewById(R.id.llOrderItems);
        }
    }
}
