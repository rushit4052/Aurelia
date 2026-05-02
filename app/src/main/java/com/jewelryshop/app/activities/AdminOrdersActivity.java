package com.jewelryshop.app.activities;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.jewelryshop.app.R;
import com.jewelryshop.app.database.DatabaseHelper;
import com.jewelryshop.app.models.Order;
import java.util.List;

public class AdminOrdersActivity extends AppCompatActivity {
    private RecyclerView rv;
    private DatabaseHelper db;
    private TextView tvEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_orders);
        db = DatabaseHelper.getInstance(this);
        rv = findViewById(R.id.rvAdminOrders);
        tvEmpty = findViewById(R.id.tvAdminOrdersEmpty);
        rv.setLayoutManager(new LinearLayoutManager(this));
        findViewById(R.id.ivAdminOrdersBack).setOnClickListener(v -> finish());
    }

    @Override protected void onResume() { super.onResume(); loadOrders(); }

    private void loadOrders() {
        List<Order> orders = db.getAllOrders();
        tvEmpty.setVisibility(orders.isEmpty() ? View.VISIBLE : View.GONE);
        rv.setAdapter(new AdminOrderAdapter(orders));
    }

    class AdminOrderAdapter extends RecyclerView.Adapter<AdminOrderAdapter.VH> {
        List<Order> items;
        AdminOrderAdapter(List<Order> items) { this.items = items; }
        @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup p, int t) {
            return new VH(LayoutInflater.from(p.getContext()).inflate(R.layout.item_admin_order, p, false));
        }
        @Override public void onBindViewHolder(@NonNull VH h, int pos) {
            Order o = items.get(pos);
            h.tvId.setText("Order #" + o.getId());
            h.tvDate.setText(o.getDateTime());
            h.tvTotal.setText(String.format("₹%,.0f", o.getTotalAmount()));
            h.tvStatus.setText(o.getStatus());
            h.tvAddress.setText(o.getAddress());
            h.tvItems.setText(o.getOrderItems().size() + " item(s)");

            int statusColor;
            switch (o.getStatus()) {
                case "Delivered": statusColor = getResources().getColor(R.color.status_in_stock); break;
                case "Cancelled": statusColor = getResources().getColor(R.color.accent_red); break;
                default: statusColor = getResources().getColor(R.color.status_placed); break;
            }
            h.tvStatus.setTextColor(statusColor);

            // Status update buttons
            h.tvMarkDelivered.setOnClickListener(v -> { db.updateOrderStatus(o.getId(), "Delivered"); loadOrders(); });
            h.tvMarkCancelled.setOnClickListener(v -> { db.updateOrderStatus(o.getId(), "Cancelled"); loadOrders(); });

            // Show/hide action buttons based on current status
            boolean isPlaced = "Placed".equals(o.getStatus());
            h.llActions.setVisibility(isPlaced ? View.VISIBLE : View.GONE);
        }
        @Override public int getItemCount() { return items.size(); }
        class VH extends RecyclerView.ViewHolder {
            TextView tvId, tvDate, tvTotal, tvStatus, tvAddress, tvItems, tvMarkDelivered, tvMarkCancelled;
            LinearLayout llActions;
            VH(View v) { super(v); tvId=v.findViewById(R.id.tvAdminOrderId); tvDate=v.findViewById(R.id.tvAdminOrderDate);
                tvTotal=v.findViewById(R.id.tvAdminOrderTotal); tvStatus=v.findViewById(R.id.tvAdminOrderStatus);
                tvAddress=v.findViewById(R.id.tvAdminOrderAddress); tvItems=v.findViewById(R.id.tvAdminOrderItems);
                tvMarkDelivered=v.findViewById(R.id.tvMarkDelivered); tvMarkCancelled=v.findViewById(R.id.tvMarkCancelled);
                llActions=v.findViewById(R.id.llAdminOrderActions); }
        }
    }
}
