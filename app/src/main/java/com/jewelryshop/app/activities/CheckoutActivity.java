package com.jewelryshop.app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.jewelryshop.app.R;
import com.jewelryshop.app.database.DatabaseHelper;
import com.jewelryshop.app.models.CartItem;
import com.jewelryshop.app.utils.SessionManager;

import java.util.List;

public class CheckoutActivity extends AppCompatActivity {

    private TextInputEditText etAddress, etPhone;
    private TextInputLayout tilAddress, tilPhone;
    private LinearLayout llOrderSummary;
    private TextView tvCheckoutTotal;
    private MaterialButton btnPlaceOrder;
    private ImageView ivBack;

    private DatabaseHelper db;
    private SessionManager session;
    private List<CartItem> cartItems;
    private double totalAmount;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_checkout);

        db = DatabaseHelper.getInstance(this);
        session = new SessionManager(this);

        initViews();
        loadOrderSummary();
    }

    private void initViews() {
        etAddress = findViewById(R.id.etAddress);
        etPhone = findViewById(R.id.etCheckoutPhone);
        tilAddress = findViewById(R.id.tilAddress);
        tilPhone = findViewById(R.id.tilCheckoutPhone);
        llOrderSummary = findViewById(R.id.llOrderSummary);
        tvCheckoutTotal = findViewById(R.id.tvCheckoutTotal);
        btnPlaceOrder = findViewById(R.id.btnPlaceOrder);
        ivBack = findViewById(R.id.ivCheckoutBack);

        ivBack.setOnClickListener(v -> {
            finish();
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
        });

        btnPlaceOrder.setOnClickListener(v -> placeOrder());
    }

    private void loadOrderSummary() {
        cartItems = db.getCartItems(session.getUserId());
        totalAmount = 0;
        llOrderSummary.removeAllViews();

        for (CartItem item : cartItems) {
            View itemView = LayoutInflater.from(this).inflate(R.layout.item_order_product, llOrderSummary, false);
            TextView tvName = itemView.findViewById(R.id.tvOrderItemName);
            TextView tvQty = itemView.findViewById(R.id.tvOrderItemQty);
            TextView tvPrice = itemView.findViewById(R.id.tvOrderItemPrice);

            tvName.setText(item.getProduct().getName());
            tvQty.setText(String.format("×%d", item.getQuantity()));
            tvPrice.setText(String.format("₹%,.0f", item.getItemTotal()));

            llOrderSummary.addView(itemView);
            totalAmount += item.getItemTotal();
        }

        View divider = new View(this);
        divider.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 1));
        divider.setBackgroundColor(getResources().getColor(R.color.divider));
        LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) divider.getLayoutParams();
        params.topMargin = 12; params.bottomMargin = 12;
        llOrderSummary.addView(divider);

        LinearLayout totalRow = new LinearLayout(this);
        totalRow.setOrientation(LinearLayout.HORIZONTAL);
        totalRow.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        TextView tvTotalLabel = new TextView(this);
        tvTotalLabel.setText(String.format("%d item(s)", cartItems.size()));
        tvTotalLabel.setTextColor(getResources().getColor(R.color.text_secondary));
        tvTotalLabel.setTextSize(13);
        tvTotalLabel.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        totalRow.addView(tvTotalLabel);

        TextView tvTotalVal = new TextView(this);
        tvTotalVal.setText(String.format("₹%,.0f", totalAmount));
        tvTotalVal.setTextColor(getResources().getColor(R.color.gold_primary));
        tvTotalVal.setTextSize(15);
        tvTotalVal.setTypeface(null, android.graphics.Typeface.BOLD);
        totalRow.addView(tvTotalVal);

        llOrderSummary.addView(totalRow);
        tvCheckoutTotal.setText(String.format("₹%,.0f", totalAmount));
    }

    private void placeOrder() {
        tilAddress.setError(null);
        tilPhone.setError(null);

        String address = etAddress.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();

        if (TextUtils.isEmpty(address)) { tilAddress.setError(getString(R.string.field_required)); return; }
        if (TextUtils.isEmpty(phone)) { tilPhone.setError(getString(R.string.field_required)); return; }
        if (phone.length() < 10) { tilPhone.setError(getString(R.string.invalid_phone)); return; }

        long orderId = db.placeOrder(session.getUserId(), address, phone);

        if (orderId != -1) {
            Intent intent = new Intent(this, OrderConfirmationActivity.class);
            intent.putExtra("order_id", orderId);
            intent.putExtra("order_total", totalAmount);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
            overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
        }
    }

    @Override
    public void onBackPressed() {
        finish();
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
    }
}
