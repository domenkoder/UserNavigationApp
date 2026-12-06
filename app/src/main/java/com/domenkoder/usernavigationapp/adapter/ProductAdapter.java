package com.domenkoder.usernavigationapp.adapter;

import android.view.ContextMenu;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.domenkoder.usernavigationapp.R;
import com.domenkoder.usernavigationapp.model.Product;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ViewHolder> {

    public interface OnProductInteractionListener {
        void onProductClick(Product product);
        void onProductLongClick(Product product, View view);
        void onFavoriteToggle(Product product);
    }

    private List<Product> products = new ArrayList<>();
    private boolean isGridView = false;
    private final OnProductInteractionListener listener;
    private Product selectedProductForContextMenu;

    public ProductAdapter(OnProductInteractionListener listener) {
        this.listener = listener;
    }

    public void setProducts(List<Product> products) {
        this.products = products != null ? products : new ArrayList<>();
        notifyDataSetChanged();
    }

    public void setGridView(boolean gridView) {
        if (this.isGridView != gridView) {
            this.isGridView = gridView;
            notifyDataSetChanged();
        }
    }

    public boolean isGridView() {
        return isGridView;
    }

    public Product getSelectedProductForContextMenu() {
        return selectedProductForContextMenu;
    }

    @Override
    public int getItemViewType(int position) {
        return isGridView ? 1 : 0;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        int layoutRes = (viewType == 1) ? R.layout.item_product_grid : R.layout.item_product_list;
        View view = LayoutInflater.from(parent.getContext()).inflate(layoutRes, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Product p = products.get(position);
        holder.tvTitle.setText(p.getTitle());
        holder.tvSubtitle.setText(p.getSubtitle());
        holder.tvPrice.setText(String.format(Locale.US, "$%.2f", p.getPrice()));
        holder.tvCategory.setText(p.getCategory());

        if (p.getIconResId() != 0) {
            holder.imgIcon.setImageResource(p.getIconResId());
        } else {
            holder.imgIcon.setImageResource(getCategoryIcon(p.getCategory()));
        }

        if (p.isFavorite()) {
            holder.btnFavorite.setImageResource(R.drawable.ic_favorite);
        } else {
            holder.btnFavorite.setImageResource(R.drawable.ic_favorite_border);
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onProductClick(p);
            }
        });

        holder.itemView.setOnLongClickListener(v -> {
            selectedProductForContextMenu = p;
            if (listener != null) {
                listener.onProductLongClick(p, v);
            }
            return false; // Return false so context menu is created by system
        });

        holder.btnFavorite.setOnClickListener(v -> {
            if (listener != null) {
                listener.onFavoriteToggle(p);
            }
        });
    }

    private int getCategoryIcon(String category) {
        if ("Footwear".equalsIgnoreCase(category)) {
            return R.drawable.ic_prod_shoe;
        } else if ("Clothing".equalsIgnoreCase(category)) {
            return R.drawable.ic_prod_shirt;
        } else {
            return R.drawable.ic_prod_tech;
        }
    }

    @Override
    public int getItemCount() {
        return products.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder implements View.OnCreateContextMenuListener {
        TextView tvTitle, tvSubtitle, tvPrice, tvCategory;
        ImageView imgIcon;
        ImageButton btnFavorite;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tv_product_title);
            tvSubtitle = itemView.findViewById(R.id.tv_product_subtitle);
            tvPrice = itemView.findViewById(R.id.tv_product_price);
            tvCategory = itemView.findViewById(R.id.tv_product_category);
            imgIcon = itemView.findViewById(R.id.img_product_icon);
            btnFavorite = itemView.findViewById(R.id.btn_favorite_toggle);

            itemView.setOnCreateContextMenuListener(this);
        }

        @Override
        public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo) {
            // Context menu is populated by activity/fragment registerForContextMenu
        }
    }
}