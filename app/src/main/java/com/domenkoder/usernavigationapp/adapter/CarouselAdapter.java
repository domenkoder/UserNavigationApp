package com.domenkoder.usernavigationapp.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.domenkoder.usernavigationapp.R;
import com.domenkoder.usernavigationapp.model.Product;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class CarouselAdapter extends RecyclerView.Adapter<CarouselAdapter.ViewHolder> {

    public interface OnItemClickListener {
        void onItemClick(Product product);
    }

    private List<Product> items = new ArrayList<>();
    private final OnItemClickListener listener;

    public CarouselAdapter(OnItemClickListener listener) {
        this.listener = listener;
    }

    public void setItems(List<Product> newItems) {
        this.items = newItems != null ? newItems : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_carousel, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Product p = items.get(position);
        holder.tvTitle.setText(p.getTitle());
        holder.tvPrice.setText(String.format(Locale.US, "$%.2f", p.getPrice()));
        if (holder.tvCategory != null) {
            holder.tvCategory.setText(p.getCategory());
        }
        if (p.getIconResId() != 0) {
            holder.imgIcon.setImageResource(p.getIconResId());
        } else {
            holder.imgIcon.setImageResource(getCategoryIcon(p.getCategory()));
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(p);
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
        return items.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvPrice, tvCategory;
        ImageView imgIcon;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tv_carousel_title);
            tvPrice = itemView.findViewById(R.id.tv_carousel_price);
            tvCategory = itemView.findViewById(R.id.tv_carousel_category);
            imgIcon = itemView.findViewById(R.id.img_carousel_icon);
        }
    }
}