package com.jewelryshop.app.activities;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.jewelryshop.app.R;
import com.jewelryshop.app.database.DatabaseHelper;
import com.jewelryshop.app.models.User;
import java.util.List;

public class AdminUsersActivity extends AppCompatActivity {
    private RecyclerView rv;
    private TextView tvEmpty;
    private DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_users);
        db = DatabaseHelper.getInstance(this);
        rv = findViewById(R.id.rvAdminUsers);
        tvEmpty = findViewById(R.id.tvAdminUsersEmpty);
        rv.setLayoutManager(new LinearLayoutManager(this));
        findViewById(R.id.ivAdminUsersBack).setOnClickListener(v -> finish());
        loadUsers();
    }

    private void loadUsers() {
        List<User> users = db.getAllUsers();
        tvEmpty.setVisibility(users.isEmpty() ? View.VISIBLE : View.GONE);
        rv.setAdapter(new UserAdapter(users));
    }

    class UserAdapter extends RecyclerView.Adapter<UserAdapter.VH> {
        List<User> items;
        UserAdapter(List<User> items) { this.items = items; }
        @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup p, int t) {
            return new VH(LayoutInflater.from(p.getContext()).inflate(R.layout.item_admin_user, p, false));
        }
        @Override public void onBindViewHolder(@NonNull VH h, int pos) {
            User u = items.get(pos);
            h.tvName.setText(u.getName());
            h.tvEmail.setText(u.getEmail());
            h.tvPhone.setText(u.getPhone() != null && !u.getPhone().isEmpty() ? u.getPhone() : "—");
            String initials = "";
            for (String part : u.getName().split(" ")) { if (!part.isEmpty()) initials += part.charAt(0); if (initials.length() >= 2) break; }
            h.tvAvatar.setText(initials.toUpperCase());
            h.tvDelete.setOnClickListener(v -> new AlertDialog.Builder(AdminUsersActivity.this)
                .setTitle("Delete User").setMessage("Delete \"" + u.getName() + "\" and all their data?")
                .setPositiveButton("Delete", (d, w) -> { db.adminDeleteUser(u.getId()); loadUsers(); })
                .setNegativeButton("Cancel", null).show());
        }
        @Override public int getItemCount() { return items.size(); }
        class VH extends RecyclerView.ViewHolder {
            TextView tvName, tvEmail, tvPhone, tvAvatar, tvDelete;
            VH(View v) { super(v); tvName=v.findViewById(R.id.tvAdminUserName); tvEmail=v.findViewById(R.id.tvAdminUserEmail);
                tvPhone=v.findViewById(R.id.tvAdminUserPhone); tvAvatar=v.findViewById(R.id.tvAdminUserAvatar);
                tvDelete=v.findViewById(R.id.tvAdminUserDelete); }
        }
    }
}
