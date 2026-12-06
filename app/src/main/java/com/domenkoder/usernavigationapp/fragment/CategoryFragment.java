package com.domenkoder.usernavigationapp.fragment;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.ContextMenu;
import android.view.LayoutInflater;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.domenkoder.usernavigationapp.DetailActivity;
import com.domenkoder.usernavigationapp.AddEditProductActivity;
import com.domenkoder.usernavigationapp.MainActivity;
import com.domenkoder.usernavigationapp.R;
import com.domenkoder.usernavigationapp.adapter.ProductAdapter;
import com.domenkoder.usernavigationapp.model.Product;
import com.domenkoder.usernavigationapp.repository.ProductRepository;

import java.util.List;

public class CategoryFragment extends Fragment implements ProductAdapter.OnProductInteractionListener {

    private static final String ARG_CATEGORY = "arg_category";

    private String category;
    private RecyclerView recyclerView;
    private TextView tvEmptyState;
    private ProductAdapter adapter;
    private Product selectedProduct;

    public static CategoryFragment newInstance(String category) {
        CategoryFragment fragment = new CategoryFragment();
        Bundle args = new Bundle();
        args.putString(ARG_CATEGORY, category);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            category = getArguments().getString(ARG_CATEGORY, "All");
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_category, container, false);
        recyclerView = view.findViewById(R.id.recycler_view_products);
        tvEmptyState = view.findViewById(R.id.tv_empty_state);

        adapter = new ProductAdapter(this);
        boolean isGrid = false;
        if (getActivity() instanceof MainActivity) {
            isGrid = ((MainActivity) getActivity()).isGridMode();
        }
        updateLayoutManager(isGrid);
        recyclerView.setAdapter(adapter);

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        refreshData();
    }

    public void refreshData() {
        if (getContext() == null || adapter == null) return;

        ProductRepository repo = ProductRepository.getInstance(getContext());
        List<Product> list;

        if (getActivity() instanceof MainActivity) {
            MainActivity main = (MainActivity) getActivity();
            String searchQuery = main.getCurrentSearchQuery();
            String sortBy = main.getCurrentSortBy();
            boolean favOnly = main.isFilterFavoritesOnly();

            if (!searchQuery.isEmpty() || !sortBy.equalsIgnoreCase("none") || favOnly) {
                list = repo.searchAndFilter(searchQuery, category, favOnly, sortBy);
            } else {
                list = repo.getProductsByCategory(category);
            }
        } else {
            list = repo.getProductsByCategory(category);
        }

        adapter.setProducts(list);
        if (list.isEmpty()) {
            tvEmptyState.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            tvEmptyState.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
        }
    }

    public void setGridMode(boolean isGrid) {
        if (adapter != null) {
            adapter.setGridView(isGrid);
            updateLayoutManager(isGrid);
        }
    }

    private void updateLayoutManager(boolean isGrid) {
        if (getContext() == null) return;
        if (isGrid) {
            recyclerView.setLayoutManager(new GridLayoutManager(getContext(), 2));
        } else {
            recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        }
    }

    @Override
    public void onProductClick(Product product) {
        Intent intent = new Intent(getContext(), DetailActivity.class);
        intent.putExtra("product_id", product.getId());
        startActivity(intent);
    }

    @Override
    public void onProductLongClick(Product product, View view) {
        this.selectedProduct = product;
        registerForContextMenu(view);
        view.showContextMenu();
    }

    @Override
    public void onFavoriteToggle(Product product) {
        if (getContext() != null) {
            ProductRepository.getInstance(getContext()).toggleFavorite(product.getId());
            refreshData();
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).notifyDataChangedAllTabs();
            }
        }
    }

    @Override
    public void onCreateContextMenu(@NonNull ContextMenu menu, @NonNull View v, @Nullable ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        MenuInflater inflater = requireActivity().getMenuInflater();
        menu.setHeaderTitle(selectedProduct != null ? selectedProduct.getTitle() : "Options");
        inflater.inflate(R.menu.context_menu, menu);
    }

    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {
        if (selectedProduct == null && adapter != null) {
            selectedProduct = adapter.getSelectedProductForContextMenu();
        }
        if (selectedProduct == null) {
            return super.onContextItemSelected(item);
        }

        Context ctx = getContext();
        if (ctx == null) return super.onContextItemSelected(item);

        int itemId = item.getItemId();
        if (itemId == R.id.context_edit) {
            Intent intent = new Intent(ctx, AddEditProductActivity.class);
            intent.putExtra("product_id", selectedProduct.getId());
            startActivity(intent);
            return true;
        } else if (itemId == R.id.context_favorite) {
            ProductRepository.getInstance(ctx).toggleFavorite(selectedProduct.getId());
            refreshData();
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).notifyDataChangedAllTabs();
            }
            Toast.makeText(ctx, "Favorite status updated", Toast.LENGTH_SHORT).show();
            return true;
        } else if (itemId == R.id.context_share) {
            shareProduct(selectedProduct);
            return true;
        } else if (itemId == R.id.context_copy) {
            copyToClipboard(selectedProduct);
            return true;
        } else if (itemId == R.id.context_delete) {
            confirmDeleteProduct(selectedProduct);
            return true;
        }
        return super.onContextItemSelected(item);
    }

    private void shareProduct(Product product) {
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        String shareBody = product.getTitle() + " - $" + product.getPrice() + "\n\n" + product.getLongDescription();
        shareIntent.putExtra(Intent.EXTRA_SUBJECT, product.getTitle());
        shareIntent.putExtra(Intent.EXTRA_TEXT, shareBody);
        startActivity(Intent.createChooser(shareIntent, "Share via"));
    }

    private void copyToClipboard(Product product) {
        if (getContext() != null) {
            ClipboardManager clipboard = (ClipboardManager) getContext().getSystemService(Context.CLIPBOARD_SERVICE);
            ClipData clip = ClipData.newPlainText("Product Details", product.getTitle() + ": " + product.getSubtitle());
            if (clipboard != null) {
                clipboard.setPrimaryClip(clip);
                Toast.makeText(getContext(), R.string.msg_copied_clipboard, Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void confirmDeleteProduct(Product product) {
        if (getContext() == null) return;
        new AlertDialog.Builder(getContext())
                .setTitle(R.string.dialog_delete_title)
                .setMessage(getString(R.string.dialog_delete_message, product.getTitle()))
                .setPositiveButton(R.string.btn_delete, (dialog, which) -> {
                    ProductRepository.getInstance(getContext()).deleteProduct(product.getId());
                    refreshData();
                    if (getActivity() instanceof MainActivity) {
                        ((MainActivity) getActivity()).notifyDataChangedAllTabs();
                    }
                    Toast.makeText(getContext(), R.string.msg_product_deleted, Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(R.string.btn_cancel, null)
                .show();
    }
}