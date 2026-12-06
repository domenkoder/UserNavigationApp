package com.domenkoder.usernavigationapp.model;

import java.io.Serializable;
import org.json.JSONException;
import org.json.JSONObject;

public class Product implements Serializable {
    private String id;
    private String title;
    private String subtitle;
    private String longDescription;
    private String category;
    private double price;
    private float rating;
    private int iconResId;
    private boolean isFavorite;
    private boolean isFeatured;
    private long createdAt;

    public Product(String id, String title, String subtitle, String longDescription, String category, double price, float rating, int iconResId, boolean isFavorite, boolean isFeatured, long createdAt) {
        this.id = id;
        this.title = title;
        this.subtitle = subtitle;
        this.longDescription = longDescription;
        this.category = category;
        this.price = price;
        this.rating = rating;
        this.iconResId = iconResId;
        this.isFavorite = isFavorite;
        this.isFeatured = isFeatured;
        this.createdAt = createdAt;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getSubtitle() {
        return subtitle;
    }

    public void setSubtitle(String subtitle) {
        this.subtitle = subtitle;
    }

    public String getLongDescription() {
        return longDescription;
    }

    public void setLongDescription(String longDescription) {
        this.longDescription = longDescription;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public float getRating() {
        return rating;
    }

    public void setRating(float rating) {
        this.rating = rating;
    }

    public int getIconResId() {
        return iconResId;
    }

    public void setIconResId(int iconResId) {
        this.iconResId = iconResId;
    }

    public boolean isFavorite() {
        return isFavorite;
    }

    public void setFavorite(boolean favorite) {
        isFavorite = favorite;
    }

    public boolean isFeatured() {
        return isFeatured;
    }

    public void setFeatured(boolean featured) {
        isFeatured = featured;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    public JSONObject toJsonObject() throws JSONException {
        JSONObject json = new JSONObject();
        json.put("id", id);
        json.put("title", title);
        json.put("subtitle", subtitle);
        json.put("longDescription", longDescription);
        json.put("category", category);
        json.put("price", price);
        json.put("rating", (double) rating);
        json.put("iconResId", iconResId);
        json.put("isFavorite", isFavorite);
        json.put("isFeatured", isFeatured);
        json.put("createdAt", createdAt);
        return json;
    }

    public static Product fromJsonObject(JSONObject json) throws JSONException {
        return new Product(
                json.getString("id"),
                json.getString("title"),
                json.getString("subtitle"),
                json.getString("longDescription"),
                json.getString("category"),
                json.getDouble("price"),
                (float) json.getDouble("rating"),
                json.optInt("iconResId", 0),
                json.getBoolean("isFavorite"),
                json.optBoolean("isFeatured", false),
                json.optLong("createdAt", System.currentTimeMillis())
        );
    }
}