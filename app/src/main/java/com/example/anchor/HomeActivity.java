package com.example.anchor;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

public class HomeActivity extends AppCompatActivity {

    private View navSearch;
    private View navAdd;
    private View navHome;

    private ImageView iconSearch;
    private ImageView iconAdd;
    private ImageView iconHome;

    private TextView labelSearch;
    private TextView labelHome;

    private final int green = Color.rgb(46, 107, 74);
    private final int gold = Color.rgb(181, 138, 50);
    private final int inactive = Color.rgb(130, 145, 125);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        navSearch = findViewById(R.id.navSearch);
        navAdd = findViewById(R.id.navAdd);
        navHome = findViewById(R.id.navHome);

        iconSearch = findViewById(R.id.iconSearch);
        iconAdd = findViewById(R.id.iconAdd);
        iconHome = findViewById(R.id.iconHome);

        labelSearch = findViewById(R.id.labelSearch);
        labelHome = findViewById(R.id.labelHome);

        navSearch.setOnClickListener(v ->
                openFragment(new SearchFragment(), navSearch));

        navAdd.setOnClickListener(v ->
                openFragment(new AddFragment(), navAdd));

        navHome.setOnClickListener(v ->
                openFragment(new HomeFragment(), navHome));

        if (savedInstanceState == null) {
            openFragment(new HomeFragment(), navHome);
        }
    }

    private void openFragment(Fragment fragment, View selectedView) {

        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .commit();

        updateNavigation(selectedView);
    }

    private void updateNavigation(View selectedView) {

        boolean homeSelected = selectedView == navHome;
        boolean searchSelected = selectedView == navSearch;
        boolean addSelected = selectedView == navAdd;

        navHome.setAlpha(homeSelected ? 1f : 0.72f);
        navSearch.setAlpha(searchSelected ? 1f : 0.72f);
        navAdd.setAlpha(addSelected ? 1f : 0.88f);

        navHome.setBackgroundResource(
                homeSelected
                        ? R.drawable.bg_nav_selected
                        : android.R.color.transparent
        );

        navSearch.setBackgroundResource(
                searchSelected
                        ? R.drawable.bg_nav_selected
                        : android.R.color.transparent
        );

        iconHome.setImageTintList(
                ColorStateList.valueOf(homeSelected ? gold : inactive)
        );

        iconSearch.setImageTintList(
                ColorStateList.valueOf(searchSelected ? gold : inactive)
        );

        iconAdd.setImageTintList(
                ColorStateList.valueOf(Color.WHITE)
        );

        labelHome.setTextColor(
                homeSelected ? gold : green
        );

        labelSearch.setTextColor(
                searchSelected ? gold : green
        );
    }
}