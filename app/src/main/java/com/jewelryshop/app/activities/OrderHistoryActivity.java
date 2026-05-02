package com.jewelryshop.app.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.jewelryshop.app.R;
import com.jewelryshop.app.adapters.OrderAdapter;
import com.jewelryshop.app.database.DatabaseHelper;
import com.jewelryshop.app.models.Order;
import com.jewelryshop.app.utils.SessionManager;

import java.util.List;

public class OrderHistoryActivity extends AppCompatActivity {

    private RecyclerView rvOrders;
    private LinearLayout llOrderEmpty;
    private ImageView ivOrderBack;
    private OrderAdapter adapter;
    private DatabaseHelper db;
    private SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_history);

        db = DatabaseHelper.getInstance(this);
        session = new SessionManager(this);

        rvOrders = findViewById(R.id.rvOrders);
        llOrderEmpty = findViewById(R.id.llOrderEmpty);
        ivOrderBack = findViewById(R.id.ivOrderBack);

        rvOrders.setLayoutManager(new LinearLayoutManager(this));

        ivOrderBack.setOnClickListener(v -> {
            finish();
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
        });

        loadOrders();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadOrders();
    }

    private void loadOrders() {
        List<Order> orders = db.getOrdersByUser(session.getUserId());
        if (orders.isEmpty()) {
            rvOrders.setVisibility(View.GONE);
            llOrderEmpty.setVisibility(View.VISIBLE);
        } else {
            rvOrders.setVisibility(View.VISIBLE);
            llOrderEmpty.setVisibility(View.GONE);
            if (adapter == null) {
                adapter = new OrderAdapter(this, orders);
                rvOrders.setAdapter(adapter);
            } else {
                adapter.updateList(orders);
            }
        }
    }

    @Override
    public void onBackPressed() {
        finish();
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
    }
}
