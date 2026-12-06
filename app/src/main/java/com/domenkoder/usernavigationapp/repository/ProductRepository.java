package com.domenkoder.usernavigationapp.repository;

import android.content.Context;
import com.domenkoder.usernavigationapp.R;
import com.domenkoder.usernavigationapp.model.Product;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

public class ProductRepository {
    private static final String FILE_NAME = "products_catalog.json";
    private static ProductRepository instance;
    private final Context context;
    private final List<Product> products = new ArrayList<>();

    private ProductRepository(Context context) {
        this.context = context.getApplicationContext();
        loadProducts();
    }

    public static synchronized ProductRepository getInstance(Context context) {
        if (instance == null) {
            instance = new ProductRepository(context);
        }
        return instance;
    }

    private void loadProducts() {
        products.clear();
        File file = new File(context.getFilesDir(), FILE_NAME);
        if (file.exists()) {
            try (FileInputStream fis = new FileInputStream(file)) {
                byte[] buffer = new byte[(int) file.length()];
                int read = fis.read(buffer);
                if (read > 0) {
                    String jsonStr = new String(buffer, StandardCharsets.UTF_8);
                    JSONArray array = new JSONArray(jsonStr);
                    for (int i = 0; i < array.length(); i++) {
                        JSONObject json = array.getJSONObject(i);
                        Product p = Product.fromJsonObject(json);
                        // Assign icon resource based on category if 0
                        if (p.getIconResId() == 0) {
                            p.setIconResId(getDefaultIconForCategory(p.getCategory()));
                        }
                        products.add(p);
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        if (products.isEmpty()) {
            seedInitialData();
            saveProducts();
        }
    }

    private int getDefaultIconForCategory(String category) {
        if ("Footwear".equalsIgnoreCase(category)) {
            return R.drawable.ic_prod_shoe;
        } else if ("Clothing".equalsIgnoreCase(category)) {
            return R.drawable.ic_prod_shirt;
        } else {
            return R.drawable.ic_prod_tech;
        }
    }

    private void seedInitialData() {
        long now = System.currentTimeMillis();

        // Footwear (5 items)
        products.add(new Product("foot_1", "Ultra Pro Running Shoes", "Lightweight marathon cushioning", "Designed for professional long-distance runners with carbon fiber plate and reactive mesh upper.", "Footwear", 129.99, 4.8f, R.drawable.ic_prod_shoe, true, true, now - 10000));
        products.add(new Product("foot_2", "Leather Business Loafers", "Classic premium leather design", "Handcrafted genuine leather loafers for formal business events and everyday elegance.", "Footwear", 89.50, 4.5f, R.drawable.ic_prod_shoe, false, false, now - 9000));
        products.add(new Product("foot_3", "Urban Street Sneakers", "Casual trendy high-tops", "Stylish high-top sneakers with durable rubber soles and cushioned insoles for street fashion.", "Footwear", 74.99, 4.3f, R.drawable.ic_prod_shoe, false, true, now - 8000));
        products.add(new Product("foot_4", "All-Terrain Trail Boots", "Waterproof mountain hikers", "Heavy-duty waterproof hiking boots engineered for rugged trails and all-weather stability.", "Footwear", 159.00, 4.9f, R.drawable.ic_prod_shoe, true, false, now - 7000));
        products.add(new Product("foot_5", "Lightweight Canvas Slip-Ons", "Breathable summer comfort", "Slip-on canvas shoes featuring elastic side accents and flexible traction soles.", "Footwear", 39.99, 4.1f, R.drawable.ic_prod_shoe, false, false, now - 6000));

        // Clothing (5 items)
        products.add(new Product("cloth_1", "Waterproof Winter Parka", "Insulated arctic jacket", "High-performance thermal parka with windproof hood, faux fur trim, and multiple inner pockets.", "Clothing", 199.99, 4.7f, R.drawable.ic_prod_shirt, true, true, now - 5000));
        products.add(new Product("cloth_2", "Organic Cotton Hoodie", "Ultra-soft daily fleece", "Eco-friendly 100% organic cotton hoodie with reinforced stitching and kangaroo pocket.", "Clothing", 49.99, 4.6f, R.drawable.ic_prod_shirt, false, false, now - 4000));
        products.add(new Product("cloth_3", "Slim Fit Denim Jeans", "Stretch denim pant", "Modern slim fit denim jeans with dark wash styling and flexible comfort stretch.", "Clothing", 64.95, 4.4f, R.drawable.ic_prod_shirt, false, false, now - 3000));
        products.add(new Product("cloth_4", "Performance Athletic T-Shirt", "Moisture-wicking gym wear", "Breathable dry-fit polyester t-shirt engineered for intense workouts and outdoor sports.", "Clothing", 29.99, 4.2f, R.drawable.ic_prod_shirt, true, true, now - 2000));
        products.add(new Product("cloth_5", "Formal Wool Blazer", "Tailored evening suit jacket", "Classic single-breasted wool blazer with notched lapels for professional wear.", "Clothing", 149.50, 4.8f, R.drawable.ic_prod_shirt, false, false, now - 1000));

        // Electronics (5 items)
        products.add(new Product("elec_1", "Wireless Noise-Canceling Headphones", "Hi-Fi spatial audio headset", "Over-ear active noise-canceling wireless headphones with 30-hour battery life and quick charge.", "Electronics", 249.99, 4.9f, R.drawable.ic_prod_tech, true, true, now - 500));
        products.add(new Product("elec_2", "Smart Fitness Watch Ultra", "Heart-rate & GPS tracker", "AMOLED display smartwatch with SpO2 monitoring, 50m water resistance, and sleep analytics.", "Electronics", 179.99, 4.7f, R.drawable.ic_prod_tech, true, true, now - 400));
        products.add(new Product("elec_3", "Mechanical RGB Gaming Keyboard", "Tactile mechanical switches", "Ergonomic gaming keyboard with customizable per-key RGB backlighting and durable aluminum frame.", "Electronics", 99.99, 4.6f, R.drawable.ic_prod_tech, false, false, now - 300));
        products.add(new Product("elec_4", "4K Ultra HD Action Camera", "Waterproof sports camcorder", "Compact 4K 60fps action camera featuring EIS image stabilization and dual screens.", "Electronics", 139.99, 4.4f, R.drawable.ic_prod_tech, false, false, now - 200));
        products.add(new Product("elec_5", "Portable Bluetooth Speaker", "Bass Boost 360-degree sound", "Compact IPX7 waterproof wireless speaker delivering crystal clear sound and 12-hour playtime.", "Electronics", 59.99, 4.5f, R.drawable.ic_prod_tech, false, false, now - 100));
    }

    public synchronized void saveProducts() {
        try {
            JSONArray array = new JSONArray();
            for (Product p : products) {
                array.put(p.toJsonObject());
            }
            File file = new File(context.getFilesDir(), FILE_NAME);
            try (FileOutputStream fos = new FileOutputStream(file)) {
                fos.write(array.toString(2).getBytes(StandardCharsets.UTF_8));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public synchronized List<Product> getAllProducts() {
        return new ArrayList<>(products);
    }

    public synchronized List<Product> getFeaturedProducts() {
        List<Product> featured = new ArrayList<>();
        for (Product p : products) {
            if (p.isFeatured()) {
                featured.add(p);
            }
        }
        if (featured.isEmpty() && !products.isEmpty()) {
            return products.subList(0, Math.min(5, products.size()));
        }
        return featured;
    }

    public synchronized List<Product> getProductsByCategory(String category) {
        if ("All".equalsIgnoreCase(category)) {
            return getAllProducts();
        }
        if ("Favorites".equalsIgnoreCase(category)) {
            return getFavoriteProducts();
        }
        List<Product> result = new ArrayList<>();
        for (Product p : products) {
            if (p.getCategory().equalsIgnoreCase(category)) {
                result.add(p);
            }
        }
        return result;
    }

    public synchronized List<Product> getFavoriteProducts() {
        List<Product> favorites = new ArrayList<>();
        for (Product p : products) {
            if (p.isFavorite()) {
                favorites.add(p);
            }
        }
        return favorites;
    }

    public synchronized Product getProductById(String id) {
        for (Product p : products) {
            if (p.getId().equals(id)) {
                return p;
            }
        }
        return null;
    }

    public synchronized void addProduct(Product product) {
        if (product.getId() == null || product.getId().isEmpty()) {
            product.setId(UUID.randomUUID().toString());
        }
        if (product.getIconResId() == 0) {
            product.setIconResId(getDefaultIconForCategory(product.getCategory()));
        }
        products.add(0, product);
        saveProducts();
    }

    public synchronized void updateProduct(Product product) {
        for (int i = 0; i < products.size(); i++) {
            if (products.get(i).getId().equals(product.getId())) {
                products.set(i, product);
                saveProducts();
                return;
            }
        }
    }

    public synchronized void deleteProduct(String id) {
        products.removeIf(p -> p.getId().equals(id));
        saveProducts();
    }

    public synchronized void toggleFavorite(String id) {
        Product p = getProductById(id);
        if (p != null) {
            p.setFavorite(!p.isFavorite());
            saveProducts();
        }
    }

    public synchronized List<Product> searchAndFilter(String query, String category, boolean favoritesOnly, String sortBy) {
        List<Product> filtered = new ArrayList<>();
        String q = query != null ? query.trim().toLowerCase() : "";

        for (Product p : products) {
            boolean matchesCategory = category == null || category.equalsIgnoreCase("All") || p.getCategory().equalsIgnoreCase(category);
            if ("Favorites".equalsIgnoreCase(category)) {
                matchesCategory = p.isFavorite();
            }

            boolean matchesFav = !favoritesOnly || p.isFavorite();

            boolean matchesQuery = q.isEmpty() ||
                    p.getTitle().toLowerCase().contains(q) ||
                    p.getSubtitle().toLowerCase().contains(q) ||
                    p.getLongDescription().toLowerCase().contains(q);

            if (matchesCategory && matchesFav && matchesQuery) {
                filtered.add(p);
            }
        }

        if ("title_asc".equalsIgnoreCase(sortBy)) {
            Collections.sort(filtered, Comparator.comparing(Product::getTitle));
        } else if ("title_desc".equalsIgnoreCase(sortBy)) {
            Collections.sort(filtered, (p1, p2) -> p2.getTitle().compareToIgnoreCase(p1.getTitle()));
        } else if ("price_asc".equalsIgnoreCase(sortBy)) {
            Collections.sort(filtered, Comparator.comparingDouble(Product::getPrice));
        } else if ("price_desc".equalsIgnoreCase(sortBy)) {
            Collections.sort(filtered, (p1, p2) -> Double.compare(p2.getPrice(), p1.getPrice()));
        } else if ("rating".equalsIgnoreCase(sortBy)) {
            Collections.sort(filtered, (p1, p2) -> Float.compare(p2.getRating(), p1.getRating()));
        }

        return filtered;
    }
}