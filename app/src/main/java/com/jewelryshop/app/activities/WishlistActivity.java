package com.jewelryshop.app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.jewelryshop.app.R;
import com.jewelryshop.app.adapters.ProductAdapter;
import com.jewelryshop.app.database.DatabaseHelper;
import com.jewelryshop.app.models.Product;
import com.jewelryshop.app.utils.SessionManager;

import java.util.List;

public class WishlistActivity extends AppCompatActivity implements ProductAdapter.OnProductClickListener {

    private RecyclerView rvWishlist;
    private LinearLayout llEmpty;
    private ImageView ivBack;
    private ProductAdapter adapter;
    private DatabaseHelper db;
    private SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_wishlist);

        db = DatabaseHelper.getInstance(this);
        session = new SessionManager(this);

        rvWishlist = findViewById(R.id.rvWishlist);
        llEmpty = findViewById(R.id.llWishlistEmpty);
        ivBack = findViewById(R.id.ivWishlistBack);

        rvWishlist.setLayoutManager(new GridLayoutManager(this, 2));

        ivBack.setOnClickListener(v -> {
            finish();
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
        });

        loadWishlist();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadWishlist();
    }

    private void loadWishlist() {
        List<Product> products = db.getWishlistProducts(session.getUserId());
        if (products.isEmpty()) {
            rvWishlist.setVisibility(View.GONE);
            llEmpty.setVisibility(View.VISIBLE);
        } else {
            rvWishlist.setVisibility(View.VISIBLE);
            llEmpty.setVisibility(View.GONE);
            if (adapter == null) {
                adapter = new ProductAdapter(this, products, this);
                rvWishlist.setAdapter(adapter);
            } else {
                adapter.updateList(products);
            }
        }
    }

    @Override
    public void onProductClick(Product product) {
        Intent intent = new Intent(this, ProductDetailActivity.class);
        intent.putExtra("product_id", product.getId());
        startActivity(intent);
        overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
    }

    @Override
    public void onBackPressed() {
        finish();
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
    }
}
