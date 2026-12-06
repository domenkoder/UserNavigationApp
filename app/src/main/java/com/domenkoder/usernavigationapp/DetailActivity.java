package com.domenkoder.usernavigationapp;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.domenkoder.usernavigationapp.model.Product;
import com.domenkoder.usernavigationapp.repository.ProductRepository;
import java.util.Locale;

public class DetailActivity extends AppCompatActivity {

    private String productId;
    private Product product;

    private ImageView imgIcon;
    private TextView tvTitle, tvSubtitle, tvPrice, tvCategory, tvRating, tvDescription;
    private Button btnFavorite, btnShare, btnEdit, btnDelete;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        Toolbar toolbar = findViewById(R.id.toolbar_detail);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.app_name);
        }

        productId = getIntent().getStringExtra("product_id");

        imgIcon = findViewById(R.id.img_detail_icon);
        tvTitle = findViewById(R.id.tv_detail_title);
        tvSubtitle = findViewById(R.id.tv_detail_subtitle);
        tvPrice = findViewById(R.id.tv_detail_price);
        tvCategory = findViewById(R.id.tv_detail_category);
        tvRating = findViewById(R.id.tv_detail_rating);
        tvDescription = findViewById(R.id.tv_detail_description);

        btnFavorite = findViewById(R.id.btn_detail_favorite);
        btnShare = findViewById(R.id.btn_detail_share);
        btnEdit = findViewById(R.id.btn_detail_edit);
        btnDelete = findViewById(R.id.btn_detail_delete);

        loadProductData();

        btnFavorite.setOnClickListener(v -> toggleFavorite());
        btnShare.setOnClickListener(v -> shareProduct());
        btnEdit.setOnClickListener(v -> editProduct());
        btnDelete.setOnClickListener(v -> confirmDelete());
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadProductData();
    }

    private void loadProductData() {
        if (productId == null) {
            finish();
            return;
        }

        product = ProductRepository.getInstance(this).getProductById(productId);
        if (product == null) {
            Toast.makeText(this, "Product not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        tvTitle.setText(product.getTitle());
        tvSubtitle.setText(product.getSubtitle());
        tvPrice.setText(String.format(Locale.US, "$%.2f", product.getPrice()));
        tvCategory.setText(product.getCategory());
        tvRating.setText(String.format(Locale.US, "%.1f / 5.0", product.getRating()));
        tvDescription.setText(product.getLongDescription());

        if (product.getIconResId() != 0) {
            imgIcon.setImageResource(product.getIconResId());
        }

        updateFavoriteButtonText();

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(product.getTitle());
        }
    }

    private void updateFavoriteButtonText() {
        if (product.isFavorite()) {
            btnFavorite.setText(R.string.menu_unfavorite);
        } else {
            btnFavorite.setText(R.string.menu_favorite);
        }
    }

    private void toggleFavorite() {
        if (product != null) {
            ProductRepository.getInstance(this).toggleFavorite(product.getId());
            product = ProductRepository.getInstance(this).getProductById(productId);
            updateFavoriteButtonText();
            Toast.makeText(this, "Favorite updated", Toast.LENGTH_SHORT).show();
        }
    }

    private void shareProduct() {
        if (product == null) return;
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        String shareBody = product.getTitle() + " - $" + product.getPrice() + "\n\n" + product.getLongDescription();
        shareIntent.putExtra(Intent.EXTRA_SUBJECT, product.getTitle());
        shareIntent.putExtra(Intent.EXTRA_TEXT, shareBody);
        startActivity(Intent.createChooser(shareIntent, "Share product via"));
    }

    private void editProduct() {
        if (product == null) return;
        Intent intent = new Intent(this, AddEditProductActivity.class);
        intent.putExtra("product_id", product.getId());
        startActivity(intent);
    }

    private void confirmDelete() {
        if (product == null) return;
        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_delete_title)
                .setMessage(getString(R.string.dialog_delete_message, product.getTitle()))
                .setPositiveButton(R.string.btn_delete, (dialog, which) -> {
                    ProductRepository.getInstance(this).deleteProduct(product.getId());
                    Toast.makeText(this, R.string.msg_product_deleted, Toast.LENGTH_SHORT).show();
                    finish();
                })
                .setNegativeButton(R.string.btn_cancel, null)
                .show();
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}