package com.jewelryshop.app.fragments;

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

import com.jewelryshop.app.R;
import com.jewelryshop.app.adapters.OrderAdapter;
import com.jewelryshop.app.database.DatabaseHelper;
import com.jewelryshop.app.models.Order;
import com.jewelryshop.app.utils.SessionManager;

import java.util.List;

public class OrdersFragment extends Fragment {

    private RecyclerView rvOrders;
    private LinearLayout llOrderEmpty;
    private OrderAdapter adapter;
    private DatabaseHelper db;
    private SessionManager session;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_orders, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        db = DatabaseHelper.getInstance(requireContext());
        session = new SessionManager(requireContext());

        rvOrders = view.findViewById(R.id.rvOrders);
        llOrderEmpty = view.findViewById(R.id.llOrderEmpty);
        rvOrders.setLayoutManager(new LinearLayoutManager(requireContext()));

        loadOrders();
    }

    @Override
    public void onResume() {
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
                adapter = new OrderAdapter(requireContext(), orders);
                rvOrders.setAdapter(adapter);
            } else {
                adapter.updateList(orders);
            }
        }
    }
}
