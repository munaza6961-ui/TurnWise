package com.example.turnwise;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class HomeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        TextView tvWelcome = findViewById(R.id.tvWelcome);
        tvWelcome.setText(UserStore.name);

        View.OnClickListener openProfile = v ->
                startActivity(new Intent(HomeActivity.this, ProfileActivity.class));
        View.OnClickListener openQueues = v ->
                startActivity(new Intent(HomeActivity.this, QueuesActivity.class));
        View.OnClickListener comingSoon = v ->
                Toast.makeText(HomeActivity.this, R.string.coming_soon, Toast.LENGTH_SHORT).show();

        findViewById(R.id.flProfile).setOnClickListener(openProfile);

        GridLayout grid = findViewById(R.id.gridModules);
        addCard(grid, R.drawable.ic_ticket, R.string.card_take_token, R.string.card_take_token_sub, openQueues);
        addCard(grid, R.drawable.ic_list, R.string.card_my_queue, R.string.card_my_queue_sub, comingSoon);
        addCard(grid, R.drawable.ic_search, R.string.card_browse, R.string.card_browse_sub,
                v -> startActivity(new Intent(HomeActivity.this, BrowserActivity.class)));
        addCard(grid, R.drawable.ic_person, R.string.card_profile, R.string.card_profile_sub, openProfile);
    }

    private void addCard(GridLayout grid, int iconRes, int titleRes, int subtitleRes,
                         View.OnClickListener listener) {
        View card = getLayoutInflater().inflate(R.layout.item_module_card, grid, false);
        ((ImageView) card.findViewById(R.id.ivIcon)).setImageResource(iconRes);
        ((TextView) card.findViewById(R.id.tvTitle)).setText(titleRes);
        ((TextView) card.findViewById(R.id.tvSubtitle)).setText(subtitleRes);
        card.setOnClickListener(listener);
        grid.addView(card);
    }
}