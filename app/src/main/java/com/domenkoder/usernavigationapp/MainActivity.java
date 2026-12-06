package com.domenkoder.usernavigationapp;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.SearchView;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

import com.domenkoder.usernavigationapp.adapter.CarouselAdapter;
import com.domenkoder.usernavigationapp.adapter.CategoryPagerAdapter;
import com.domenkoder.usernavigationapp.fragment.CategoryFragment;
import com.domenkoder.usernavigationapp.model.Product;
import com.domenkoder.usernavigationapp.repository.ProductRepository;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.navigation.NavigationView;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

import java.util.List;

public class MainActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private ViewPager2 viewPager;
    private TabLayout tabLayout;
    private RecyclerView recyclerCarousel;
    private FloatingActionButton fabAdd;
    private View layoutCarouselSection;

    private CategoryPagerAdapter pagerAdapter;
    private CarouselAdapter carouselAdapter;

    private boolean isGridMode = false;
    private String currentSearchQuery = "";
    private String currentSortBy = "none";
    private boolean filterFavoritesOnly = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Apply dark mode setting before layout inflation
        SharedPreferences prefs = getSharedPreferences(SettingsActivity.PREFS_NAME, Context.MODE_PRIVATE);
        boolean isDarkMode = prefs.getBoolean(SettingsActivity.KEY_DARK_MODE, false);
        if (isDarkMode) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        }

        String savedViewMode = prefs.getString(SettingsActivity.KEY_VIEW_MODE, "list");
        isGridMode = "grid".equalsIgnoreCase(savedViewMode);

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.nav_view);
        viewPager = findViewById(R.id.view_pager);
        tabLayout = findViewById(R.id.tab_layout);
        recyclerCarousel = findViewById(R.id.recycler_carousel);
        fabAdd = findViewById(R.id.fab_add_product);
        layoutCarouselSection = findViewById(R.id.layout_carousel_section);

        // Setup Drawer Toggle and Sync
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawerLayout, toolbar, R.string.drawer_open, R.string.drawer_close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        navigationView.setNavigationItemSelectedListener(this);

        // Setup Carousel
        carouselAdapter = new CarouselAdapter(product -> {
            Intent intent = new Intent(MainActivity.this, DetailActivity.class);
            intent.putExtra("product_id", product.getId());
            startActivity(intent);
        });
        recyclerCarousel.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        recyclerCarousel.setAdapter(carouselAdapter);

        // Setup ViewPager2 & Tabs
        pagerAdapter = new CategoryPagerAdapter(this);
        viewPager.setAdapter(pagerAdapter);

        new TabLayoutMediator(tabLayout, viewPager, (tab, position) -> {
            tab.setText(pagerAdapter.getCategoryAt(position));
        }).attach();

        fabAdd.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddEditProductActivity.class);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        SharedPreferences prefs = getSharedPreferences(SettingsActivity.PREFS_NAME, Context.MODE_PRIVATE);
        String savedViewMode = prefs.getString(SettingsActivity.KEY_VIEW_MODE, "list");
        isGridMode = "grid".equalsIgnoreCase(savedViewMode);

        refreshCarouselData();
        notifyDataChangedAllTabs();
    }

    private void refreshCarouselData() {
        List<Product> featured = ProductRepository.getInstance(this).getFeaturedProducts();
        carouselAdapter.setItems(featured);
        if (featured.isEmpty()) {
            layoutCarouselSection.setVisibility(View.GONE);
        } else {
            layoutCarouselSection.setVisibility(View.VISIBLE);
        }
    }

    public void notifyDataChangedAllTabs() {
        refreshCarouselData();
        for (Fragment fragment : getSupportFragmentManager().getFragments()) {
            if (fragment instanceof CategoryFragment) {
                ((CategoryFragment) fragment).setGridMode(isGridMode);
                ((CategoryFragment) fragment).refreshData();
            }
        }
    }

    public boolean isGridMode() {
        return isGridMode;
    }

    public String getCurrentSearchQuery() {
        return currentSearchQuery;
    }

    public String getCurrentSortBy() {
        return currentSortBy;
    }

    public boolean isFilterFavoritesOnly() {
        return filterFavoritesOnly;
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.options_menu, menu);

        MenuItem searchItem = menu.findItem(R.id.action_search);
        if (searchItem != null) {
            SearchView searchView = (SearchView) searchItem.getActionView();
            if (searchView != null) {
                searchView.setQueryHint(getString(R.string.action_search));
                searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
                    @Override
                    public boolean onQueryTextSubmit(String query) {
                        currentSearchQuery = query != null ? query : "";
                        notifyDataChangedAllTabs();
                        return true;
                    }

                    @Override
                    public boolean onQueryTextChange(String newText) {
                        currentSearchQuery = newText != null ? newText : "";
                        notifyDataChangedAllTabs();
                        return true;
                    }
                });
            }
        }
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.action_add) {
            startActivity(new Intent(this, AddEditProductActivity.class));
            return true;
        } else if (id == R.id.action_toggle_view) {
            isGridMode = !isGridMode;
            item.setIcon(isGridMode ? R.drawable.ic_view_list : R.drawable.ic_view_grid);
            SharedPreferences prefs = getSharedPreferences(SettingsActivity.PREFS_NAME, Context.MODE_PRIVATE);
            prefs.edit().putString(SettingsActivity.KEY_VIEW_MODE, isGridMode ? "grid" : "list").apply();
            notifyDataChangedAllTabs();
            Toast.makeText(this, isGridMode ? "Grid View Enabled" : "List View Enabled", Toast.LENGTH_SHORT).show();
            return true;
        } else if (id == R.id.action_filter_favorites) {
            filterFavoritesOnly = !filterFavoritesOnly;
            item.setIcon(filterFavoritesOnly ? R.drawable.ic_favorite : R.drawable.ic_favorite_border);
            notifyDataChangedAllTabs();
            Toast.makeText(this, filterFavoritesOnly ? "Filtering Favorites Only" : "Showing All Items", Toast.LENGTH_SHORT).show();
            return true;
        } else if (id == R.id.sort_title_asc) {
            currentSortBy = "title_asc";
            notifyDataChangedAllTabs();
            return true;
        } else if (id == R.id.sort_title_desc) {
            currentSortBy = "title_desc";
            notifyDataChangedAllTabs();
            return true;
        } else if (id == R.id.sort_price_asc) {
            currentSortBy = "price_asc";
            notifyDataChangedAllTabs();
            return true;
        } else if (id == R.id.sort_price_desc) {
            currentSortBy = "price_desc";
            notifyDataChangedAllTabs();
            return true;
        } else if (id == R.id.sort_rating) {
            currentSortBy = "rating";
            notifyDataChangedAllTabs();
            return true;
        } else if (id == R.id.action_settings) {
            startActivity(new Intent(this, SettingsActivity.class));
            return true;
        } else if (id == R.id.action_about) {
            showAboutDialog();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.nav_home) {
            viewPager.setCurrentItem(0, true);
        } else if (id == R.id.nav_footwear) {
            int pos = pagerAdapter.getPositionForCategory("Footwear");
            viewPager.setCurrentItem(pos, true);
        } else if (id == R.id.nav_clothing) {
            int pos = pagerAdapter.getPositionForCategory("Clothing");
            viewPager.setCurrentItem(pos, true);
        } else if (id == R.id.nav_electronics) {
            int pos = pagerAdapter.getPositionForCategory("Electronics");
            viewPager.setCurrentItem(pos, true);
        } else if (id == R.id.nav_favorites) {
            int pos = pagerAdapter.getPositionForCategory("Favorites");
            viewPager.setCurrentItem(pos, true);
        } else if (id == R.id.nav_settings) {
            startActivity(new Intent(this, SettingsActivity.class));
        } else if (id == R.id.nav_share) {
            shareApp();
        } else if (id == R.id.nav_about) {
            showAboutDialog();
        }

        drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }

    private void shareApp() {
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_SUBJECT, getString(R.string.app_name));
        shareIntent.putExtra(Intent.EXTRA_TEXT, getString(R.string.msg_share_app));
        startActivity(Intent.createChooser(shareIntent, "Share App"));
    }

    private void showAboutDialog() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_about_title)
                .setMessage(R.string.dialog_about_message)
                .setPositiveButton(R.string.btn_ok, null)
                .show();
    }

    @Override
    public void onBackPressed() {
        if (drawerLayout != null && drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
        } else {
            super.onBackPressed();
        }
    }
}