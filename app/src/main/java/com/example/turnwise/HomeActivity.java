package com.example.turnwise;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import java.util.List;

public class HomeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        TextView tvWelcome = findViewById(R.id.tvWelcome);
        tvWelcome.setText(UserStore.name);
        TextView tvPortal = findViewById(R.id.tvPortal);
        tvPortal.setText(UserStore.isDoctor()
                ? R.string.home_doctor_portal : R.string.home_user_portal);
        findViewById(R.id.userTokenCard)
                .setVisibility(UserStore.isDoctor() ? View.GONE : View.VISIBLE);

        View.OnClickListener openProfile = v ->
                startActivity(new Intent(HomeActivity.this, ProfileActivity.class));
        View.OnClickListener openQueues = v ->
                startActivity(new Intent(HomeActivity.this, QueuesActivity.class));
        View.OnClickListener openMyQueue = v ->
                startActivity(new Intent(HomeActivity.this, MyQueuesActivity.class));

        findViewById(R.id.flProfile).setOnClickListener(openProfile);
        findViewById(R.id.userTokenCard).setOnClickListener(openQueues);

        GridLayout grid = findViewById(R.id.gridModules);
        if (UserStore.isDoctor()) {
            addCard(grid, R.drawable.ic_list, R.string.card_manage_queues,
                    R.string.card_manage_queues_sub, openMyQueue);
            addCard(grid, R.drawable.ic_search, R.string.card_browse, R.string.card_browse_sub,
                    v -> startActivity(new Intent(HomeActivity.this, BrowserActivity.class)));
        } else {
            addCard(grid, R.drawable.ic_ticket, R.string.card_take_token,
                    R.string.card_take_token_sub, openQueues);
            addCard(grid, R.drawable.ic_search, R.string.card_browse, R.string.card_browse_sub,
                    v -> startActivity(new Intent(HomeActivity.this, BrowserActivity.class)));
        }
        addCard(grid, R.drawable.ic_person, R.string.card_profile, R.string.card_profile_sub, openProfile);

        TextView tvQuickActions = findViewById(R.id.tvQuickActions);
        tvQuickActions.setText(UserStore.isDoctor()
                ? R.string.home_manage_queues : R.string.home_quick_actions);
        TextView tvQuickActionsSubtitle = findViewById(R.id.tvQuickActionsSubtitle);
        tvQuickActionsSubtitle.setText(UserStore.isDoctor()
                ? R.string.home_manage_queues_subtitle : R.string.home_quick_actions_subtitle);
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshUserTokens();
    }

    private void refreshUserTokens() {
        if (UserStore.isDoctor()) {
            return;
        }

        LinearLayout container = findViewById(R.id.llUserTokens);
        TextView tvEmpty = findViewById(R.id.tvNoTokens);
        List<QueueToken> tokens =
                DbHelper.getInstance(this).getUserTokens(UserStore.email);
        container.removeAllViews();
        tvEmpty.setVisibility(tokens.isEmpty() ? View.VISIBLE : View.GONE);

        for (QueueToken token : tokens) {
            View card = getLayoutInflater().inflate(R.layout.item_user_token, container, false);
            ((TextView) card.findViewById(R.id.tvTokenQueueName)).setText(token.getQueueName());
            ((TextView) card.findViewById(R.id.tvTokenNumber)).setText(
                    getString(R.string.a3_token_number_fmt, token.getTokenNumber()));
            ((TextView) card.findViewById(R.id.tvTokenEta)).setText(
                    getString(R.string.a3_eta_fmt, token.getEstimatedWait()));

            TextView tvStatus = card.findViewById(R.id.tvTokenStatus);
            tvStatus.setText(token.isOpen() ? R.string.a3_status_open : R.string.a3_status_closed);
            tvStatus.setTextColor(ContextCompat.getColor(this,
                    token.isOpen() ? R.color.tw_on_success_container : R.color.tw_on_error_container));
            tvStatus.setBackgroundResource(
                    token.isOpen() ? R.drawable.bg_status_open : R.drawable.bg_status_closed);
            container.addView(card);
        }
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