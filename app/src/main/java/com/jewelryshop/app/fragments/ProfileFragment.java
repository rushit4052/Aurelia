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
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import com.google.android.material.button.MaterialButton;
import com.jewelryshop.app.R;
import com.jewelryshop.app.activities.AboutActivity;
import com.jewelryshop.app.activities.LoginActivity;
import com.jewelryshop.app.activities.WishlistActivity;
import com.jewelryshop.app.database.DatabaseHelper;
import com.jewelryshop.app.models.User;
import com.jewelryshop.app.utils.SessionManager;

public class ProfileFragment extends Fragment {
    private TextView tvAvatar, tvProfileName, tvProfileEmail, tvProfilePhone, tvOrderCount, tvWishlistCount;
    private LinearLayout llMenuOrders, llMenuWishlist, llMenuAbout;
    private MaterialButton btnLogout;
    private DatabaseHelper db;
    private SessionManager session;

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        db = DatabaseHelper.getInstance(requireContext());
        session = new SessionManager(requireContext());
        tvAvatar = view.findViewById(R.id.tvAvatar);
        tvProfileName = view.findViewById(R.id.tvProfileName);
        tvProfileEmail = view.findViewById(R.id.tvProfileEmail);
        tvProfilePhone = view.findViewById(R.id.tvProfilePhone);
        tvOrderCount = view.findViewById(R.id.tvOrderCount);
        tvWishlistCount = view.findViewById(R.id.tvWishlistCount);
        llMenuOrders = view.findViewById(R.id.llMenuOrders);
        llMenuWishlist = view.findViewById(R.id.llMenuWishlist);
        llMenuAbout = view.findViewById(R.id.llMenuAbout);
        btnLogout = view.findViewById(R.id.btnLogout);
        loadProfile();
        setupActions();
    }

    @Override public void onResume() { super.onResume(); loadProfile(); }

    private void loadProfile() {
        User user = db.getUserById(session.getUserId());
        if (user != null) {
            tvProfileName.setText(user.getName());
            tvProfileEmail.setText(user.getEmail());
            tvProfilePhone.setText(user.getPhone() != null ? user.getPhone() : "—");
            String initials = "";
            for (String part : user.getName().split(" ")) { if (!part.isEmpty()) initials += part.charAt(0); if (initials.length() >= 2) break; }
            tvAvatar.setText(initials.toUpperCase());
        }
        tvOrderCount.setText(String.valueOf(db.getOrderCount(session.getUserId())));
        tvWishlistCount.setText(String.valueOf(db.getWishlistCount(session.getUserId())));
    }

    private void setupActions() {
        llMenuOrders.setOnClickListener(v -> {
            if (getActivity() instanceof com.jewelryshop.app.activities.MainActivity)
                ((com.jewelryshop.app.activities.MainActivity) getActivity()).navigateToTab(3);
        });
        llMenuWishlist.setOnClickListener(v -> {
            startActivity(new Intent(requireContext(), WishlistActivity.class));
            requireActivity().overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
        });
        llMenuAbout.setOnClickListener(v -> {
            startActivity(new Intent(requireContext(), AboutActivity.class));
            requireActivity().overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
        });
        btnLogout.setOnClickListener(v -> new AlertDialog.Builder(requireContext())
            .setTitle("Sign Out").setMessage("Are you sure you want to sign out?")
            .setPositiveButton("Sign Out", (d, w) -> {
                session.logoutUser();
                startActivity(new Intent(requireContext(), LoginActivity.class).setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
                requireActivity().finish();
            }).setNegativeButton("Cancel", null).show());
    }
}
