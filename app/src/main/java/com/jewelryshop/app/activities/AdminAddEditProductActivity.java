package com.jewelryshop.app.activities;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.jewelryshop.app.R;
import com.jewelryshop.app.database.DatabaseHelper;
import com.jewelryshop.app.models.Product;

public class AdminAddEditProductActivity extends AppCompatActivity {
    private TextInputEditText etName, etPrice, etDescription;
    private AutoCompleteTextView actvCategory;
    private MaterialButton btnSave;
    private DatabaseHelper db;
    private int editProductId = -1;
    private static final String[] CATEGORIES = {"Rings", "Necklaces", "Bracelets", "Earrings", "Pendants", "Chains"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_add_edit_product);
        db = DatabaseHelper.getInstance(this);
        etName = findViewById(R.id.etAdminProdName);
        etPrice = findViewById(R.id.etAdminProdPrice);
        etDescription = findViewById(R.id.etAdminProdDesc);
        actvCategory = findViewById(R.id.actvAdminProdCategory);
        btnSave = findViewById(R.id.btnAdminSaveProduct);
        ImageView ivBack = findViewById(R.id.ivAdminAddBack);
        ivBack.setOnClickListener(v -> finish());

        actvCategory.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, CATEGORIES));

        editProductId = getIntent().getIntExtra("product_id", -1);
        if (editProductId != -1) {
            Product p = db.getProductById(editProductId);
            if (p != null) {
                etName.setText(p.getName());
                etPrice.setText(String.valueOf((int) p.getFinalPrice()));
                etDescription.setText(p.getDescription());
                actvCategory.setText(p.getCategory(), false);
                btnSave.setText("Update Product");
                ((android.widget.TextView) findViewById(R.id.tvAdminAddTitle)).setText("Edit Product");
            }
        }

        btnSave.setOnClickListener(v -> saveProduct());
    }

    private void saveProduct() {
        String name = etName.getText().toString().trim();
        String category = actvCategory.getText().toString().trim();
        String priceStr = etPrice.getText().toString().trim();
        String desc = etDescription.getText().toString().trim();

        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(category) || TextUtils.isEmpty(priceStr)) {
            Toast.makeText(this, "Please fill all required fields", Toast.LENGTH_SHORT).show();
            return;
        }

        double price;
        try { price = Double.parseDouble(priceStr); } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid price", Toast.LENGTH_SHORT).show(); return;
        }

        if (editProductId != -1) {
            db.adminUpdateProduct(editProductId, name, category, price, desc);
            Toast.makeText(this, "Product updated", Toast.LENGTH_SHORT).show();
        } else {
            String imgName;
            switch (category) {
                case "Rings": imgName = "ring_product"; break;
                case "Necklaces": imgName = "necklace_product"; break;
                case "Bracelets": imgName = "bracelet_product"; break;
                case "Earrings": imgName = "earring_product"; break;
                case "Pendants": imgName = "pendant_product"; break;
                case "Chains": imgName = "chain_product"; break;
                default: imgName = "ring_product"; break;
            }
            db.adminAddProduct(name, category, price, desc, imgName);
            Toast.makeText(this, "Product added", Toast.LENGTH_SHORT).show();
        }
        finish();
    }
}
