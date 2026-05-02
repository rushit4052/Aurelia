package com.jewelryshop.app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.jewelryshop.app.R;
import com.jewelryshop.app.database.DatabaseHelper;
import com.jewelryshop.app.models.Product;
import java.util.List;

public class AdminProductsActivity extends AppCompatActivity {
    private RecyclerView rv;
    private DatabaseHelper db;
    private AdminProductAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_products);
        db = DatabaseHelper.getInstance(this);
        rv = findViewById(R.id.rvAdminProducts);
        rv.setLayoutManager(new LinearLayoutManager(this));
        findViewById(R.id.ivAdminProdBack).setOnClickListener(v -> finish());
        findViewById(R.id.fabAddProduct).setOnClickListener(v ->
            startActivity(new Intent(this, AdminAddEditProductActivity.class)));
    }

    @Override protected void onResume() { super.onResume(); loadProducts(); }

    private void loadProducts() {
        List<Product> products = db.getAllProducts();
        adapter = new AdminProductAdapter(products);
        rv.setAdapter(adapter);
    }

    class AdminProductAdapter extends RecyclerView.Adapter<AdminProductAdapter.VH> {
        List<Product> items;
        AdminProductAdapter(List<Product> items) { this.items = items; }
        @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup p, int t) {
            return new VH(LayoutInflater.from(p.getContext()).inflate(R.layout.item_admin_product, p, false));
        }
        @Override public void onBindViewHolder(@NonNull VH h, int pos) {
            Product p = items.get(pos);
            h.tvName.setText(p.getName());
            h.tvCategory.setText(p.getCategory());
            h.tvPrice.setText(String.format("₹%,.0f", p.getFinalPrice()));
            h.tvStock.setText("Stock: " + p.getStock());
            int img = p.getImageResourceId(AdminProductsActivity.this);
            if (img != 0) h.ivImg.setImageResource(img);
            else h.ivImg.setImageResource(R.drawable.ic_aurelia_logo);
            h.tvEdit.setOnClickListener(v -> {
                Intent i = new Intent(AdminProductsActivity.this, AdminAddEditProductActivity.class);
                i.putExtra("product_id", p.getId());
                startActivity(i);
            });
            h.tvDelete.setOnClickListener(v -> new AlertDialog.Builder(AdminProductsActivity.this)
                .setTitle("Delete Product").setMessage("Delete \"" + p.getName() + "\"?")
                .setPositiveButton("Delete", (d, w) -> { db.adminDeleteProduct(p.getId()); loadProducts(); })
                .setNegativeButton("Cancel", null).show());
        }
        @Override public int getItemCount() { return items.size(); }
        class VH extends RecyclerView.ViewHolder {
            ImageView ivImg; TextView tvName, tvCategory, tvPrice, tvStock, tvEdit, tvDelete;
            VH(View v) { super(v); ivImg=v.findViewById(R.id.ivAdminProdImg); tvName=v.findViewById(R.id.tvAdminProdName);
                tvCategory=v.findViewById(R.id.tvAdminProdCat); tvPrice=v.findViewById(R.id.tvAdminProdPrice);
                tvStock=v.findViewById(R.id.tvAdminProdStock); tvEdit=v.findViewById(R.id.tvAdminProdEdit);
                tvDelete=v.findViewById(R.id.tvAdminProdDelete); }
        }
    }
}
