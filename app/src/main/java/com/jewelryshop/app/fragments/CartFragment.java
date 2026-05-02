package com.jewelryshop.app.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.jewelryshop.app.R;
import com.jewelryshop.app.activities.CheckoutActivity;
import com.jewelryshop.app.adapters.CartAdapter;
import com.jewelryshop.app.database.DatabaseHelper;
import com.jewelryshop.app.models.CartItem;
import com.jewelryshop.app.utils.SessionManager;

import java.util.List;

public class CartFragment extends Fragment implements CartAdapter.CartActionListener {

    private RecyclerView rvCartItems;
    private LinearLayout llCartEmpty, llCartSummary;
    private TextView tvCartTotal;
    private MaterialButton btnCheckout;
    private CartAdapter adapter;
    private DatabaseHelper db;
    private SessionManager session;
    private List<CartItem> cartItems;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_cart, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        db = DatabaseHelper.getInstance(requireContext());
        session = new SessionManager(requireContext());

        rvCartItems = view.findViewById(R.id.rvCartItems);
        llCartEmpty = view.findViewById(R.id.llCartEmpty);
        llCartSummary = view.findViewById(R.id.llCartSummary);
        tvCartTotal = view.findViewById(R.id.tvCartTotal);
        btnCheckout = view.findViewById(R.id.btnCheckout);

        rvCartItems.setLayoutManager(new LinearLayoutManager(requireContext()));

        btnCheckout.setOnClickListener(v -> {
            startActivity(new Intent(requireContext(), CheckoutActivity.class));
            requireActivity().overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
        });

        loadCart();
    }

    @Override
    public void onResume() {
        super.onResume();
        loadCart();
    }

    private void loadCart() {
        cartItems = db.getCartItems(session.getUserId());

        if (cartItems.isEmpty()) {
            rvCartItems.setVisibility(View.GONE);
            llCartSummary.setVisibility(View.GONE);
            llCartEmpty.setVisibility(View.VISIBLE);
        } else {
            rvCartItems.setVisibility(View.VISIBLE);
            llCartSummary.setVisibility(View.VISIBLE);
            llCartEmpty.setVisibility(View.GONE);

            if (adapter == null) {
                adapter = new CartAdapter(requireContext(), cartItems, this);
                rvCartItems.setAdapter(adapter);
            } else {
                adapter.updateList(cartItems);
            }
            updateTotal();
        }
    }

    private void updateTotal() {
        double total = 0;
        for (CartItem item : cartItems) {
            total += item.getItemTotal();
        }
        tvCartTotal.setText(String.format("₹%,.0f", total));
    }

    @Override
    public void onQuantityChanged(CartItem item, int newQuantity) {
        db.updateCartQuantity(item.getId(), newQuantity);
        loadCart();
    }

    @Override
    public void onItemRemoved(CartItem item) {
        db.removeFromCart(item.getId());
        loadCart();
    }
}
