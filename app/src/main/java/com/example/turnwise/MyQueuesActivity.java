package com.example.turnwise;

import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;

public class MyQueuesActivity extends AppCompatActivity implements QueueListFragment.Host {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!UserStore.isDoctor()) {
            finish();
            return;
        }
        setContentView(R.layout.activity_my_queues);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(view -> finish());

        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.myQueuesContainer, QueueListFragment.newForOwner(UserStore.name))
                    .commit();
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_my_queues, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_add) {
            QueueDialogs.showForm(this, null, this::onQueueDataChanged);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onQueueDataChanged() {
        QueueListFragment fragment = (QueueListFragment) getSupportFragmentManager()
                .findFragmentById(R.id.myQueuesContainer);
        if (fragment != null) {
            fragment.reload();
        }
    }
}
