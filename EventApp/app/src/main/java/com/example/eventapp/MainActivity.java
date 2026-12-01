package com.example.eventapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.example.eventapp.fragments.ActivitiesFragment;
import com.example.eventapp.fragments.ContributionsFragment;
import com.example.eventapp.fragments.EventsFragment;
import com.example.eventapp.fragments.MediaFragment;
import com.example.eventapp.fragments.ResourcesFragment;
import com.example.eventapp.fragments.SettingsFragment;
import com.example.eventapp.fragments.TasksFragment;
import com.example.eventapp.utils.SessionManager;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.navigation.NavigationView;

public class MainActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    private DrawerLayout drawerLayout;
    private MaterialToolbar toolbar;
    private NavigationView navigationView;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sessionManager = new SessionManager(this);
        if (!sessionManager.isLoggedIn()) {
            startActivity(new Intent(MainActivity.this, LoginActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_main);

        toolbar = findViewById(R.id.toolbar);
        drawerLayout = findViewById(R.id.drawerLayout);
        navigationView = findViewById(R.id.navigationView);

        setSupportActionBar(toolbar);

        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawerLayout, toolbar,
                R.string.app_name, R.string.app_name
        );
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        navigationView.setNavigationItemSelectedListener(this);

        setupNavHeader();

        if (savedInstanceState == null) {
            loadFragment(new EventsFragment(), getString(R.string.menu_events));
            navigationView.setCheckedItem(R.id.nav_events);
        }
    }

    private void setupNavHeader() {
        View headerView = navigationView.getHeaderView(0);
        if (headerView != null) {
            TextView tvNavHeaderName = headerView.findViewById(R.id.tvNavHeaderName);
            TextView tvNavHeaderEmail = headerView.findViewById(R.id.tvNavHeaderEmail);

            if (tvNavHeaderName != null) {
                tvNavHeaderName.setText(sessionManager.getUserName());
            }
            if (tvNavHeaderEmail != null) {
                tvNavHeaderEmail.setText(sessionManager.getUserEmail());
            }
        }
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int itemId = item.getItemId();

        if (itemId == R.id.nav_events) {
            loadFragment(new EventsFragment(), getString(R.string.menu_events));
        } else if (itemId == R.id.nav_tasks) {
            loadFragment(new TasksFragment(), getString(R.string.menu_tasks));
        } else if (itemId == R.id.nav_contributions) {
            loadFragment(new ContributionsFragment(), getString(R.string.menu_contributions));
        } else if (itemId == R.id.nav_resources) {
            loadFragment(new ResourcesFragment(), getString(R.string.menu_resources));
        } else if (itemId == R.id.nav_media) {
            loadFragment(new MediaFragment(), getString(R.string.menu_media));
        } else if (itemId == R.id.nav_activities) {
            loadFragment(new ActivitiesFragment(), getString(R.string.menu_activities));
        } else if (itemId == R.id.nav_settings) {
            loadFragment(new SettingsFragment(), getString(R.string.menu_settings));
        } else if (itemId == R.id.nav_logout) {
            performLogout();
        }

        drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }

    private void loadFragment(Fragment fragment, String title) {
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(title);
        }
        FragmentManager fragmentManager = getSupportFragmentManager();
        fragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .commit();
    }

    private void performLogout() {
        sessionManager.logout();
        Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show();
        startActivity(new Intent(MainActivity.this, LoginActivity.class));
        finish();
    }

    @Override
    public void onBackPressed() {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
        } else {
            super.onBackPressed();
        }
    }
}
