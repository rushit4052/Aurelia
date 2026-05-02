package com.jewelryshop.app.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.jewelryshop.app.R;
import com.jewelryshop.app.activities.ProductDetailActivity;
import com.jewelryshop.app.adapters.ProductAdapter;
import com.jewelryshop.app.database.DatabaseHelper;
import com.jewelryshop.app.models.Product;
import java.util.List;

public class CategoriesFragment extends Fragment implements ProductAdapter.OnProductClickListener {
    private LinearLayout llCategoryCards, llFilteredProducts;
    private RecyclerView rvFiltered;
    private TextView tvFilteredTitle;
    private ImageView ivCatBack;
    private ProductAdapter adapter;
    private DatabaseHelper db;

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_categories, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        db = DatabaseHelper.getInstance(requireContext());
        llCategoryCards = view.findViewById(R.id.llCategoryCards);
        llFilteredProducts = view.findViewById(R.id.llFilteredProducts);
        rvFiltered = view.findViewById(R.id.rvFilteredProducts);
        tvFilteredTitle = view.findViewById(R.id.tvFilteredTitle);
        ivCatBack = view.findViewById(R.id.ivCatBack);
        ivCatBack.setOnClickListener(v -> showCategoryCards());
        setupCategoryGrid();
    }

    private void setupCategoryGrid() {
        llCategoryCards.removeAllViews();
        String[] cats = {"Rings", "Necklaces", "Bracelets", "Earrings", "Pendants", "Chains"};
        String[] emojis = {"💍", "📿", "⭕", "✦", "◇", "🔗"};

        // Create rows of 2
        for (int i = 0; i < cats.length; i += 2) {
            LinearLayout row = new LinearLayout(requireContext());
            row.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams rowP = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            rowP.topMargin = i == 0 ? 0 : 12;
            row.setLayoutParams(rowP);

            for (int j = 0; j < 2 && (i + j) < cats.length; j++) {
                final String cat = cats[i + j];
                String emoji = emojis[i + j];
                int count = db.getProductsByCategory(cat).size();

                LinearLayout card = new LinearLayout(requireContext());
                card.setOrientation(LinearLayout.VERTICAL);
                card.setBackgroundResource(R.drawable.bg_category_pill);
                card.setPadding(32, 28, 32, 28);
                card.setClickable(true);
                card.setFocusable(true);
                LinearLayout.LayoutParams cardP = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1);
                if (j == 0) cardP.setMarginEnd(6); else cardP.setMarginStart(6);
                card.setLayoutParams(cardP);

                TextView tvE = new TextView(requireContext());
                tvE.setText(emoji);
                tvE.setTextSize(28);
                card.addView(tvE);

                TextView tvN = new TextView(requireContext());
                tvN.setText(cat);
                tvN.setTextColor(getResources().getColor(R.color.text_primary));
                tvN.setTextSize(16);
                tvN.setPadding(0, 12, 0, 0);
                card.addView(tvN);

                TextView tvC = new TextView(requireContext());
                tvC.setText(count + " pieces");
                tvC.setTextColor(getResources().getColor(R.color.text_secondary));
                tvC.setTextSize(12);
                tvC.setPadding(0, 4, 0, 0);
                card.addView(tvC);

                card.setOnClickListener(v -> showFiltered(cat));
                row.addView(card);
            }
            llCategoryCards.addView(row);
        }
    }

    private void showFiltered(String category) {
        tvFilteredTitle.setText(category);
        List<Product> products = db.getProductsByCategory(category);
        if (adapter == null) {
            adapter = new ProductAdapter(requireContext(), products, this);
            rvFiltered.setLayoutManager(new GridLayoutManager(requireContext(), 2));
            rvFiltered.setAdapter(adapter);
        } else adapter.updateList(products);
        llCategoryCards.setVisibility(View.GONE);
        llFilteredProducts.setVisibility(View.VISIBLE);
    }

    private void showCategoryCards() {
        llFilteredProducts.setVisibility(View.GONE);
        llCategoryCards.setVisibility(View.VISIBLE);
    }

    @Override public void onProductClick(Product product) {
        startActivity(new Intent(requireContext(), ProductDetailActivity.class).putExtra("product_id", product.getId()));
        requireActivity().overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
    }

    public boolean onBackPressed() {
        if (llFilteredProducts.getVisibility() == View.VISIBLE) { showCategoryCards(); return true; }
        return false;
    }
}
