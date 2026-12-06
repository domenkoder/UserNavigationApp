package com.domenkoder.usernavigationapp.adapter;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import com.domenkoder.usernavigationapp.fragment.CategoryFragment;

public class CategoryPagerAdapter extends FragmentStateAdapter {

    private final String[] categories = new String[]{"All", "Footwear", "Clothing", "Electronics", "Favorites"};

    public CategoryPagerAdapter(@NonNull FragmentActivity fragmentActivity) {
        super(fragmentActivity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        String category = categories[position];
        return CategoryFragment.newInstance(category);
    }

    @Override
    public int getItemCount() {
        return categories.length;
    }

    public String getCategoryAt(int position) {
        if (position >= 0 && position < categories.length) {
            return categories[position];
        }
        return "All";
    }

    public int getPositionForCategory(String category) {
        for (int i = 0; i < categories.length; i++) {
            if (categories[i].equalsIgnoreCase(category)) {
                return i;
            }
        }
        return 0;
    }
}