package com.jewelryshop.app.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.snackbar.Snackbar;
import com.jewelryshop.app.R;
import com.jewelryshop.app.database.DatabaseHelper;
import com.jewelryshop.app.models.Product;
import com.jewelryshop.app.utils.SessionManager;
import java.util.List;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ViewHolder> {
    public interface OnProductClickListener { void onProductClick(Product product); }

    private Context context;
    private List<Product> products;
    private OnProductClickListener listener;

    public ProductAdapter(Context context, List<Product> products, OnProductClickListener listener) {
        this.context = context; this.products = products; this.listener = listener;
    }

    @NonNull @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(LayoutInflater.from(context).inflate(R.layout.item_product, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Product product = products.get(position);
        holder.tvName.setText(product.getName());
        holder.tvPrice.setText(String.format("₹%,.0f", product.getFinalPrice()));
        holder.tvCategory.setText(product.getCategory());

        int imgRes = product.getImageResourceId(context);
        if (imgRes != 0) holder.ivImage.setImageResource(imgRes);
        else holder.ivImage.setImageResource(R.drawable.ic_aurelia_logo);

        // Wishlist
        DatabaseHelper db = DatabaseHelper.getInstance(context);
        SessionManager session = new SessionManager(context);
        boolean inWishlist = db.isInWishlist(session.getUserId(), product.getId());
        holder.ivHeart.setImageResource(inWishlist ? R.drawable.ic_heart_filled : R.drawable.ic_heart_outline);
        holder.ivHeart.setColorFilter(inWishlist ? context.getResources().getColor(R.color.accent_red) : context.getResources().getColor(R.color.text_hint));

        holder.ivHeart.setOnClickListener(v -> {
            db.toggleWishlist(session.getUserId(), product.getId());
            boolean now = db.isInWishlist(session.getUserId(), product.getId());
            holder.ivHeart.setImageResource(now ? R.drawable.ic_heart_filled : R.drawable.ic_heart_outline);
            holder.ivHeart.setColorFilter(now ? context.getResources().getColor(R.color.accent_red) : context.getResources().getColor(R.color.text_hint));
        });

        // Add to Bag
        if (holder.btnAddToBag != null) {
            holder.btnAddToBag.setOnClickListener(v -> {
                db.addToCart(session.getUserId(), product.getId());
                v.startAnimation(AnimationUtils.loadAnimation(context, R.anim.scale_bounce));
                Snackbar.make(v, "Added to bag", Snackbar.LENGTH_SHORT).show();
            });
        }

        holder.itemView.setOnClickListener(v -> listener.onProductClick(product));
    }

    @Override public int getItemCount() { return products.size(); }

    public void updateList(List<Product> newList) { this.products = newList; notifyDataSetChanged(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivImage, ivHeart;
        TextView tvName, tvPrice, tvCategory;
        MaterialButton btnAddToBag;
        ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivImage = itemView.findViewById(R.id.ivProductImage);
            ivHeart = itemView.findViewById(R.id.ivProductHeart);
            tvName = itemView.findViewById(R.id.tvProductName);
            tvPrice = itemView.findViewById(R.id.tvProductPrice);
            tvCategory = itemView.findViewById(R.id.tvProductCategory);
            btnAddToBag = itemView.findViewById(R.id.btnProductAddToBag);
        }
    }
}
