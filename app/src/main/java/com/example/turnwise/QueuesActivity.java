package com.example.turnwise;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.navigation.NavigationView;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

public class QueuesActivity extends AppCompatActivity implements QueueListFragment.Host {
    public static final String EXTRA_TAB = "extra_queue_tab";

    private static final int[] TAB_TITLES = {
            R.string.a3_tab_all, R.string.a3_tab_open, R.string.a3_tab_closed
    };

    private DrawerLayout drawer;
    private NavigationView navView;
    private ViewPager2 viewPager;
    private MaterialToolbar toolbar;
    private AppPrefs prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_queues);

        prefs = new AppPrefs(this);
        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        drawer = findViewById(R.id.drawerLayout);
        navView = findViewById(R.id.navView);
        viewPager = findViewById(R.id.viewPager);
        TabLayout tabLayout = findViewById(R.id.tabLayout);
        navView.getMenu().findItem(R.id.nav_my_queues).setVisible(UserStore.isDoctor());

        // hamburger icon that opens the drawer
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(this, drawer, toolbar,
                R.string.a3_drawer_open, R.string.a3_drawer_close);
        drawer.addDrawerListener(toggle);
        toggle.syncState();

        // tabs
        viewPager.setAdapter(new QueuePagerAdapter(this));
        new TabLayoutMediator(tabLayout, viewPager,
                (tab, position) -> tab.setText(TAB_TITLES[position])).attach();
        int initialTab = getIntent().getIntExtra(EXTRA_TAB, prefs.getLastTab());
        if (initialTab < 0 || initialTab > 2) {
            initialTab = prefs.getLastTab();
        }
        viewPager.setCurrentItem(initialTab, false);
        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                prefs.setLastTab(position);
                int navItem = position == 1 ? R.id.nav_open
                        : position == 2 ? R.id.nav_closed : R.id.nav_all;
                navView.setCheckedItem(navItem);
            }
        });

        // drawer header shows the logged-in user
        View header = navView.getHeaderView(0);
        ((TextView) header.findViewById(R.id.tvNavName)).setText(UserStore.name);
        ((TextView) header.findViewById(R.id.tvNavEmail)).setText(UserStore.email);

        navView.setCheckedItem(R.id.nav_all);
        navView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_dashboard) {
                finish();                       // back to the Home dashboard
            } else if (id == R.id.nav_all) {
                viewPager.setCurrentItem(0);
            } else if (id == R.id.nav_open) {
                viewPager.setCurrentItem(1);
            } else if (id == R.id.nav_closed) {
                viewPager.setCurrentItem(2);
            } else if (id == R.id.nav_my_queues && UserStore.isDoctor()) {
                startActivity(new Intent(this, MyQueuesActivity.class));
            } else if (id == R.id.nav_browser) {
                startActivity(new Intent(this, BrowserActivity.class));
            } else if (id == R.id.nav_profile) {
                startActivity(new Intent(this, ProfileActivity.class));
            } else if (id == R.id.nav_about) {
                showAboutDialog();
            } else if (id == R.id.nav_logout) {
                showLogoutDialog();
            }
            drawer.closeDrawer(GravityCompat.START);
            return true;
        });

        // back button closes the drawer first
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (drawer.isDrawerOpen(GravityCompat.START)) {
                    drawer.closeDrawer(GravityCompat.START);
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });

        updateSyncSubtitle();
        if (!NetworkUtil.isOnline(this)) {
            Toast.makeText(this, R.string.a4_msg_offline,
                    Toast.LENGTH_LONG).show();
        }
    }

    // ---------- options menu ----------
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_options, menu);
        boolean doctor = UserStore.isDoctor();
        menu.findItem(R.id.action_add).setVisible(doctor);
        menu.findItem(R.id.action_sync_down).setVisible(doctor);
        menu.findItem(R.id.action_sync_up).setVisible(doctor);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_add) {
            if (!UserStore.isDoctor()) {
                return true;
            }
            QueueDialogs.showForm(this, null, this::reloadAll);
            return true;
        } else if (id == R.id.action_sync_down) {
            if (!UserStore.isDoctor()) {
                return true;
            }
            syncFromCloud();
            return true;
        } else if (id == R.id.action_sync_up) {
            if (!UserStore.isDoctor()) {
                return true;
            }
            backupToCloud();
            return true;
        } else if (id == R.id.action_profile) {
            startActivity(new Intent(this, ProfileActivity.class));
            return true;
        } else if (id == R.id.action_logout) {
            showLogoutDialog();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void syncFromCloud() {
        Toast.makeText(this, R.string.a4_msg_syncing, Toast.LENGTH_SHORT).show();
        SyncManager.downloadFromCloud(this, (success, message) -> {
            if (isDestroyed()) {
                return;
            }
            Toast.makeText(this, message, Toast.LENGTH_LONG).show();
            if (success) {
                reloadAll();
                updateSyncSubtitle();
            }
        });
    }

    private void backupToCloud() {
        Toast.makeText(this, R.string.a4_msg_syncing, Toast.LENGTH_SHORT).show();
        SyncManager.uploadToCloud(this, (success, message) -> {
            if (isDestroyed()) {
                return;
            }
            Toast.makeText(this, message, Toast.LENGTH_LONG).show();
            if (success) {
                updateSyncSubtitle();
            }
        });
    }

    private void updateSyncSubtitle() {
        String last = prefs.getLastSync();
        toolbar.setSubtitle(last.isEmpty()
                ? getString(R.string.a4_never_synced)
                : getString(R.string.a4_last_sync, last));
    }

    /** Refreshes the list in every tab after the data changes. */
    public void reloadAll() {
        for (Fragment fragment : getSupportFragmentManager().getFragments()) {
            if (fragment instanceof QueueListFragment) {
                ((QueueListFragment) fragment).reload();
            }
        }
    }

    @Override
    public void onQueueDataChanged() {
        reloadAll();
    }

    private void showAboutDialog() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.a3_about_title)
                .setMessage(R.string.a3_about_message)
                .setPositiveButton(android.R.string.ok, null)
                .show();
    }

    private void showLogoutDialog() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.logout_title)
                .setMessage(R.string.logout_message)
                .setNegativeButton(R.string.btn_cancel, null)
                .setPositiveButton(R.string.btn_logout, (dialog, which) -> {
                    Intent intent = new Intent(this, LoginActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                })
                .show();
    }
}