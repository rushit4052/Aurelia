package com.jewelryshop.app.activities;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.snackbar.Snackbar;
import com.jewelryshop.app.R;
import com.jewelryshop.app.database.DatabaseHelper;
import com.jewelryshop.app.models.Product;
import com.jewelryshop.app.utils.SessionManager;

public class ProductDetailActivity extends AppCompatActivity {

    private ImageView ivProduct, ivBack, btnQtyMinus, btnQtyPlus, ivWishlist;
    private TextView tvName, tvPrice, tvCategory, tvWeight, tvPricePerGram, tvDescription, tvStockBadge, tvQuantity;
    private MaterialButton btnAddToCart, btnBuyNow;
    private DatabaseHelper db;
    private SessionManager session;
    private Product product;
    private int quantity = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_detail);

        db = DatabaseHelper.getInstance(this);
        session = new SessionManager(this);

        int productId = getIntent().getIntExtra("product_id", -1);
        if (productId == -1) { finish(); return; }

        product = db.getProductById(productId);
        if (product == null) { finish(); return; }

        // Track recently viewed
        db.addRecentlyViewed(session.getUserId(), product.getId());

        initViews();
        populateData();
    }

    private void initViews() {
        ivProduct = findViewById(R.id.ivProductDetail);
        ivBack = findViewById(R.id.ivBack);
        ivWishlist = findViewById(R.id.ivDetailWishlist);
        tvName = findViewById(R.id.tvDetailName);
        tvPrice = findViewById(R.id.tvDetailPrice);
        tvCategory = findViewById(R.id.tvDetailCategory);
        tvWeight = findViewById(R.id.tvDetailWeight);
        tvPricePerGram = findViewById(R.id.tvDetailPricePerGram);
        tvDescription = findViewById(R.id.tvDetailDescription);
        tvStockBadge = findViewById(R.id.tvStockBadge);
        tvQuantity = findViewById(R.id.tvQuantity);
        btnQtyMinus = findViewById(R.id.btnQtyMinus);
        btnQtyPlus = findViewById(R.id.btnQtyPlus);
        btnAddToCart = findViewById(R.id.btnAddToCart);
        btnBuyNow = findViewById(R.id.btnBuyNow);

        ivBack.setOnClickListener(v -> {
            finish();
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
        });

        // Wishlist toggle
        if (ivWishlist != null) {
            updateWishlistIcon();
            ivWishlist.setOnClickListener(v -> {
                db.toggleWishlist(session.getUserId(), product.getId());
                updateWishlistIcon();
                boolean isNowWished = db.isInWishlist(session.getUserId(), product.getId());
                Snackbar.make(v, isNowWished ? "Added to wishlist ❤" : "Removed from wishlist", Snackbar.LENGTH_SHORT).show();
            });
        }

        btnQtyMinus.setOnClickListener(v -> {
            if (quantity > 1) {
                quantity--;
                tvQuantity.setText(String.valueOf(quantity));
            }
        });

        btnQtyPlus.setOnClickListener(v -> {
            if (quantity < product.getStock()) {
                quantity++;
                tvQuantity.setText(String.valueOf(quantity));
            }
        });

        btnAddToCart.setOnClickListener(v -> addToCart(false));
        btnBuyNow.setOnClickListener(v -> addToCart(true));
    }

    private void updateWishlistIcon() {
        boolean isWished = db.isInWishlist(session.getUserId(), product.getId());
        ivWishlist.setImageResource(isWished ? R.drawable.ic_heart_filled : R.drawable.ic_heart_outline);
        ivWishlist.setColorFilter(isWished ? Color.parseColor("#DC2626") : Color.parseColor("#9CA3AF"));
    }

    private void populateData() {
        tvName.setText(product.getName());
        tvPrice.setText(String.format("₹%,.0f", product.getFinalPrice()));
        tvCategory.setText(product.getCategory().toUpperCase());
        tvWeight.setText(String.format("%.1f g", product.getWeight()));
        tvPricePerGram.setText(String.format("₹%,.0f", product.getPricePerGram()));
        tvDescription.setText(product.getDescription());

        int imgRes = product.getImageResourceId(this);
        if (imgRes != 0) ivProduct.setImageResource(imgRes);
        else ivProduct.setImageResource(R.drawable.ic_aurelia_logo);

        tvCategory.setTextColor(Color.parseColor("#C6A75E"));

        String stockStatus = product.getStockStatus();
        tvStockBadge.setText(stockStatus);
        switch (stockStatus) {
            case "In Stock": tvStockBadge.setTextColor(Color.parseColor("#22C55E")); break;
            case "Low Stock": tvStockBadge.setTextColor(Color.parseColor("#F59E0B")); break;
            case "Out of Stock":
                tvStockBadge.setTextColor(Color.parseColor("#EF4444"));
                btnAddToCart.setEnabled(false);
                btnBuyNow.setEnabled(false);
                btnAddToCart.setText("Out of Stock");
                btnBuyNow.setVisibility(android.view.View.GONE);
                break;
        }
    }

    private void addToCart(boolean buyNow) {
        int userId = session.getUserId();
        db.addToCartWithQuantity(userId, product.getId(), quantity);
        Snackbar.make(findViewById(android.R.id.content),
                quantity + "× " + product.getName() + " added to bag",
                Snackbar.LENGTH_SHORT).show();

        if (buyNow) {
            Intent intent = new Intent(this, CheckoutActivity.class);
            startActivity(intent);
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
        }
    }

    @Override
    public void onBackPressed() {
        finish();
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
    }
}
