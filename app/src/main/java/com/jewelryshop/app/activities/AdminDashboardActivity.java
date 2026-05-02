package com.jewelryshop.app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.jewelryshop.app.R;
import com.jewelryshop.app.database.DatabaseHelper;

public class AdminDashboardActivity extends AppCompatActivity {
    private TextView tvProductCount, tvOrderCount, tvUserCount, tvPendingCount, tvCompletedCount, tvRevenue;
    private DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);
        db = DatabaseHelper.getInstance(this);
        tvProductCount = findViewById(R.id.tvAdminProductCount);
        tvOrderCount = findViewById(R.id.tvAdminOrderCount);
        tvUserCount = findViewById(R.id.tvAdminUserCount);
        tvPendingCount = findViewById(R.id.tvAdminPendingCount);
        tvCompletedCount = findViewById(R.id.tvAdminCompletedCount);
        tvRevenue = findViewById(R.id.tvAdminRevenue);

        findViewById(R.id.llAdminProducts).setOnClickListener(v ->
            startActivity(new Intent(this, AdminProductsActivity.class)));
        findViewById(R.id.llAdminOrders).setOnClickListener(v ->
            startActivity(new Intent(this, AdminOrdersActivity.class)));
        findViewById(R.id.llAdminUsers).setOnClickListener(v ->
            startActivity(new Intent(this, AdminUsersActivity.class)));
        findViewById(R.id.btnAdminLogout).setOnClickListener(v ->
            new AlertDialog.Builder(this).setTitle("Logout")
                .setMessage("Exit admin panel?")
                .setPositiveButton("Logout", (d, w) -> {
                    startActivity(new Intent(this, LoginActivity.class)
                        .setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
                    finish();
                }).setNegativeButton("Cancel", null).show());
    }

    @Override
    protected void onResume() {
        super.onResume();
        tvProductCount.setText(String.valueOf(db.getTotalProductCount()));
        tvOrderCount.setText(String.valueOf(db.getTotalOrderCount()));
        tvUserCount.setText(String.valueOf(db.getTotalUserCount()));
        tvPendingCount.setText(String.valueOf(db.getPendingOrderCount()));
        tvCompletedCount.setText(String.valueOf(db.getCompletedOrderCount()));
        tvRevenue.setText(String.format("₹%,.0f", db.getTotalRevenue()));
    }
}
