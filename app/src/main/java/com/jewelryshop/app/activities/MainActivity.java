package com.jewelryshop.app.activities;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.google.android.material.badge.BadgeDrawable;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.jewelryshop.app.R;
import com.jewelryshop.app.database.DatabaseHelper;
import com.jewelryshop.app.fragments.CartFragment;
import com.jewelryshop.app.fragments.CategoriesFragment;
import com.jewelryshop.app.fragments.HomeFragment;
import com.jewelryshop.app.fragments.OrdersFragment;
import com.jewelryshop.app.fragments.ProfileFragment;
import com.jewelryshop.app.utils.SessionManager;

public class MainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNav;
    private DatabaseHelper db;
    private SessionManager session;

    private HomeFragment homeFragment;
    private CategoriesFragment categoriesFragment;
    private CartFragment cartFragment;
    private OrdersFragment ordersFragment;
    private ProfileFragment profileFragment;
    private Fragment activeFragment;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = DatabaseHelper.getInstance(this);
        session = new SessionManager(this);

        if (!session.isLoggedIn()) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        bottomNav = findViewById(R.id.bottomNav);
        setupFragments();
        setupBottomNav();

        int tabToOpen = getIntent().getIntExtra("open_tab", 0);
        if (tabToOpen == 2) {
            bottomNav.setSelectedItemId(R.id.nav_cart);
        } else if (tabToOpen == 3) {
            bottomNav.setSelectedItemId(R.id.nav_orders);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateCartBadge();
    }

    private void setupFragments() {
        homeFragment = new HomeFragment();
        categoriesFragment = new CategoriesFragment();
        cartFragment = new CartFragment();
        ordersFragment = new OrdersFragment();
        profileFragment = new ProfileFragment();

        activeFragment = homeFragment;

        getSupportFragmentManager().beginTransaction()
                .add(R.id.fragmentContainer, profileFragment, "profile").hide(profileFragment)
                .add(R.id.fragmentContainer, ordersFragment, "orders").hide(ordersFragment)
                .add(R.id.fragmentContainer, cartFragment, "cart").hide(cartFragment)
                .add(R.id.fragmentContainer, categoriesFragment, "categories").hide(categoriesFragment)
                .add(R.id.fragmentContainer, homeFragment, "home")
                .commit();
    }

    private void setupBottomNav() {
        bottomNav.setOnItemSelectedListener(item -> {
            Fragment selected = homeFragment;
            int id = item.getItemId();

            if (id == R.id.nav_home) selected = homeFragment;
            else if (id == R.id.nav_categories) selected = categoriesFragment;
            else if (id == R.id.nav_cart) selected = cartFragment;
            else if (id == R.id.nav_orders) selected = ordersFragment;
            else if (id == R.id.nav_profile) selected = profileFragment;

            if (selected != activeFragment) {
                getSupportFragmentManager().beginTransaction()
                        .setCustomAnimations(R.anim.fade_in, R.anim.fade_out)
                        .hide(activeFragment)
                        .show(selected)
                        .commit();
                activeFragment = selected;
            }
            return true;
        });
    }

    public void updateCartBadge() {
        int count = db.getCartItemCount(session.getUserId());
        BadgeDrawable badge = bottomNav.getOrCreateBadge(R.id.nav_cart);
        if (count > 0) {
            badge.setVisible(true);
            badge.setNumber(count);
            badge.setBackgroundColor(getResources().getColor(R.color.gold_primary));
            badge.setBadgeTextColor(getResources().getColor(R.color.text_on_gold));
        } else {
            badge.setVisible(false);
        }
    }

    public void navigateToTab(int tabIndex) {
        int id;
        switch (tabIndex) {
            case 1: id = R.id.nav_categories; break;
            case 2: id = R.id.nav_cart; break;
            case 3: id = R.id.nav_orders; break;
            case 4: id = R.id.nav_profile; break;
            default: id = R.id.nav_home;
        }
        bottomNav.setSelectedItemId(id);
    }

    @Override
    public void onBackPressed() {
        if (activeFragment instanceof CategoriesFragment) {
            if (((CategoriesFragment) activeFragment).onBackPressed()) return;
        }
        if (activeFragment != homeFragment) {
            bottomNav.setSelectedItemId(R.id.nav_home);
            return;
        }
        finishAffinity();
    }
}
