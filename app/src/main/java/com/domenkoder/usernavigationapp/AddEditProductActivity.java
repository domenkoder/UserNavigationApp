package com.domenkoder.usernavigationapp;

import android.os.Bundle;
import android.view.MenuItem;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.domenkoder.usernavigationapp.model.Product;
import com.domenkoder.usernavigationapp.repository.ProductRepository;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.textfield.TextInputEditText;

public class AddEditProductActivity extends AppCompatActivity {

    private String productId;
    private Product existingProduct;

    private TextInputEditText etTitle, etPrice, etShortDesc, etLongDesc;
    private Spinner spinnerCategory;
    private MaterialSwitch switchFavorite;
    private Button btnSave, btnCancel;

    private final String[] categories = new String[]{"Footwear", "Clothing", "Electronics"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_product);

        Toolbar toolbar = findViewById(R.id.toolbar_add_edit);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        etTitle = findViewById(R.id.et_title);
        etPrice = findViewById(R.id.et_price);
        etShortDesc = findViewById(R.id.et_short_desc);
        etLongDesc = findViewById(R.id.et_long_desc);
        spinnerCategory = findViewById(R.id.spinner_category);
        switchFavorite = findViewById(R.id.switch_favorite);
        btnSave = findViewById(R.id.btn_save);
        btnCancel = findViewById(R.id.btn_cancel);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, categories);
        spinnerCategory.setAdapter(adapter);

        productId = getIntent().getStringExtra("product_id");
        if (productId != null) {
            existingProduct = ProductRepository.getInstance(this).getProductById(productId);
        }

        if (existingProduct != null) {
            if (getSupportActionBar() != null) {
                getSupportActionBar().setTitle(R.string.title_edit_product);
            }
            etTitle.setText(existingProduct.getTitle());
            etPrice.setText(String.valueOf(existingProduct.getPrice()));
            etShortDesc.setText(existingProduct.getSubtitle());
            etLongDesc.setText(existingProduct.getLongDescription());
            switchFavorite.setChecked(existingProduct.isFavorite());

            for (int i = 0; i < categories.length; i++) {
                if (categories[i].equalsIgnoreCase(existingProduct.getCategory())) {
                    spinnerCategory.setSelection(i);
                    break;
                }
            }
        } else {
            if (getSupportActionBar() != null) {
                getSupportActionBar().setTitle(R.string.title_add_product);
            }
        }

        btnSave.setOnClickListener(v -> saveProduct());
        btnCancel.setOnClickListener(v -> finish());
    }

    private void saveProduct() {
        String title = etTitle.getText() != null ? etTitle.getText().toString().trim() : "";
        String priceStr = etPrice.getText() != null ? etPrice.getText().toString().trim() : "";
        String shortDesc = etShortDesc.getText() != null ? etShortDesc.getText().toString().trim() : "";
        String longDesc = etLongDesc.getText() != null ? etLongDesc.getText().toString().trim() : "";
        String category = spinnerCategory.getSelectedItem().toString();
        boolean isFav = switchFavorite.isChecked();

        if (title.isEmpty()) {
            etTitle.setError(getString(R.string.err_title_required));
            etTitle.requestFocus();
            return;
        }

        double price = 0.0;
        try {
            price = Double.parseDouble(priceStr);
            if (price <= 0) {
                etPrice.setError(getString(R.string.err_price_required));
                etPrice.requestFocus();
                return;
            }
        } catch (NumberFormatException e) {
            etPrice.setError(getString(R.string.err_price_required));
            etPrice.requestFocus();
            return;
        }

        if (shortDesc.isEmpty()) {
            shortDesc = title;
        }

        if (longDesc.isEmpty()) {
            longDesc = shortDesc;
        }

        ProductRepository repo = ProductRepository.getInstance(this);

        if (existingProduct != null) {
            existingProduct.setTitle(title);
            existingProduct.setCategory(category);
            existingProduct.setPrice(price);
            existingProduct.setSubtitle(shortDesc);
            existingProduct.setLongDescription(longDesc);
            existingProduct.setFavorite(isFav);
            repo.updateProduct(existingProduct);
        } else {
            Product newProduct = new Product(
                    null, title, shortDesc, longDesc, category, price, 4.5f, 0, isFav, false, System.currentTimeMillis()
            );
            repo.addProduct(newProduct);
        }

        Toast.makeText(this, R.string.msg_product_saved, Toast.LENGTH_SHORT).show();
        finish();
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