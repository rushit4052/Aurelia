package com.jewelryshop.app.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.snackbar.Snackbar;
import com.jewelryshop.app.R;
import com.jewelryshop.app.activities.ProductDetailActivity;
import com.jewelryshop.app.adapters.ProductAdapter;
import com.jewelryshop.app.database.DatabaseHelper;
import com.jewelryshop.app.models.Product;
import com.jewelryshop.app.utils.SessionManager;
import java.util.List;

public class HomeFragment extends Fragment implements ProductAdapter.OnProductClickListener {
    private RecyclerView rvProducts, rvRecentlyViewed, rvNewArrivals;
    private EditText etSearch;
    private LinearLayout llCategories, llEmpty, llRecentlyViewedSection, llNewArrivalsSection;
    private TextView tvGreeting, tvSeeAll;
    private ImageView ivSort;
    private ProductAdapter adapter, recentAdapter, newArrivalAdapter;
    private DatabaseHelper db;
    private SessionManager session;
    private String currentSort = "popular";

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        db = DatabaseHelper.getInstance(requireContext());
        session = new SessionManager(requireContext());
        rvProducts = view.findViewById(R.id.rvHomeProducts);
        rvRecentlyViewed = view.findViewById(R.id.rvRecentlyViewed);
        rvNewArrivals = view.findViewById(R.id.rvNewArrivals);
        llRecentlyViewedSection = view.findViewById(R.id.llRecentlyViewedSection);
        llNewArrivalsSection = view.findViewById(R.id.llNewArrivalsSection);
        etSearch = view.findViewById(R.id.etHomeSearch);
        llCategories = view.findViewById(R.id.llCategories);
        llEmpty = view.findViewById(R.id.llHomeEmpty);
        tvGreeting = view.findViewById(R.id.tvGreeting);
        tvSeeAll = view.findViewById(R.id.tvSeeAll);
        ivSort = view.findViewById(R.id.ivSort);
        tvGreeting.setText("Welcome, " + session.getUserName());
        setupCategories();
        setupRecyclerView();
        setupSearch();
        setupSort();
        tvSeeAll.setOnClickListener(v -> { etSearch.setText(""); loadProducts(""); });
    }

    @Override public void onResume() {
        super.onResume();
        loadProducts(etSearch.getText().toString().trim());
        loadRecentlyViewed();
        loadNewArrivals();
    }

    private void setupCategories() {
        String[] categories = {"All", "Rings", "Necklaces", "Bracelets", "Earrings", "Pendants", "Chains"};
        String[] emojis = {"✨", "💍", "📿", "⭕", "✦", "◇", "🔗"};
        for (int i = 0; i < categories.length; i++) {
            final String cat = categories[i];
            View pill = LayoutInflater.from(requireContext()).inflate(R.layout.item_category_pill, llCategories, false);
            TextView tvEmoji = pill.findViewById(R.id.tvCatEmoji);
            TextView tvName = pill.findViewById(R.id.tvCatName);
            tvEmoji.setText(emojis[i]);
            tvName.setText(cat);
            tvName.setTextColor(getResources().getColor(R.color.gold_primary));
            pill.setOnClickListener(v -> { if (cat.equals("All")) loadProducts(""); else loadProductsByCategory(cat); });
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            if (i > 0) p.setMarginStart(10);
            pill.setLayoutParams(p);
            llCategories.addView(pill);
        }
    }

    private void setupRecyclerView() {
        List<Product> products = db.getBestSellers();
        adapter = new ProductAdapter(requireContext(), products, this);
        rvProducts.setLayoutManager(new GridLayoutManager(requireContext(), 2));
        rvProducts.setNestedScrollingEnabled(false);
        rvProducts.setAdapter(adapter);
        updateEmptyState(products);
    }

    private void setupSearch() {
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) { loadProducts(s.toString().trim()); }
        });
    }

    private void setupSort() {
        if (ivSort != null) ivSort.setOnClickListener(v -> {
            switch (currentSort) { case "popular": currentSort = "price_asc"; break; case "price_asc": currentSort = "price_desc"; break; case "price_desc": currentSort = "name_asc"; break; default: currentSort = "popular"; }
            loadProducts(etSearch.getText().toString().trim());
            String l; switch(currentSort) { case "price_asc": l="Price: Low → High"; break; case "price_desc": l="Price: High → Low"; break; case "name_asc": l="Name: A → Z"; break; default: l="Popular"; }
            if (getView() != null) Snackbar.make(getView(), "Sort: " + l, Snackbar.LENGTH_SHORT).show();
        });
    }

    private void loadProducts(String query) {
        List<Product> products = query.isEmpty() ? db.getProductsSorted(currentSort) : db.searchProducts(query);
        adapter.updateList(products);
        updateEmptyState(products);
    }

    private void loadProductsByCategory(String category) {
        adapter.updateList(db.getProductsByCategorySorted(category, currentSort));
        updateEmptyState(db.getProductsByCategorySorted(category, currentSort));
    }

    private void loadRecentlyViewed() {
        List<Product> recent = db.getRecentlyViewed(session.getUserId(), 6);
        if (recent.isEmpty()) { llRecentlyViewedSection.setVisibility(View.GONE); return; }
        llRecentlyViewedSection.setVisibility(View.VISIBLE);
        if (recentAdapter == null) { recentAdapter = new ProductAdapter(requireContext(), recent, this); rvRecentlyViewed.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)); rvRecentlyViewed.setAdapter(recentAdapter); }
        else recentAdapter.updateList(recent);
    }

    private void loadNewArrivals() {
        List<Product> arrivals = db.getNewArrivals();
        if (arrivals.isEmpty()) { llNewArrivalsSection.setVisibility(View.GONE); return; }
        llNewArrivalsSection.setVisibility(View.VISIBLE);
        if (newArrivalAdapter == null) { newArrivalAdapter = new ProductAdapter(requireContext(), arrivals, this); rvNewArrivals.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)); rvNewArrivals.setAdapter(newArrivalAdapter); }
        else newArrivalAdapter.updateList(arrivals);
    }

    private void updateEmptyState(List<Product> products) {
        rvProducts.setVisibility(products.isEmpty() ? View.GONE : View.VISIBLE);
        llEmpty.setVisibility(products.isEmpty() ? View.VISIBLE : View.GONE);
    }

    @Override public void onProductClick(Product product) {
        startActivity(new Intent(requireContext(), ProductDetailActivity.class).putExtra("product_id", product.getId()));
        requireActivity().overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
    }
}
