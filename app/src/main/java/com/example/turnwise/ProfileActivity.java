package com.example.turnwise;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

public class ProfileActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        TextView tvName = findViewById(R.id.tvName);
        TextView tvEmail = findViewById(R.id.tvEmail);
        tvName.setText(UserStore.name);
        tvEmail.setText(UserStore.email);

        LinearLayout container = findViewById(R.id.infoContainer);
        addRow(container, R.drawable.ic_person, R.string.label_name, UserStore.name);
        addRow(container, R.drawable.ic_email, R.string.label_email, UserStore.email);
        addRow(container, R.drawable.ic_ticket, R.string.label_role,
                getString(UserStore.isDoctor() ? R.string.role_doctor : R.string.role_visitor));

        MaterialButton btnLogout = findViewById(R.id.btnLogout);
        btnLogout.setOnClickListener(v -> showLogoutDialog());
    }

    private void addRow(LinearLayout container, int iconRes, int labelRes, String value) {
        View row = getLayoutInflater().inflate(R.layout.item_info_row, container, false);
        ((ImageView) row.findViewById(R.id.ivRowIcon)).setImageResource(iconRes);
        ((TextView) row.findViewById(R.id.tvLabel)).setText(labelRes);
        ((TextView) row.findViewById(R.id.tvValue)).setText(value);
        container.addView(row);
    }

    private void showLogoutDialog() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.logout_title)
                .setMessage(R.string.logout_message)
                .setNegativeButton(R.string.btn_cancel, null)
                .setPositiveButton(R.string.btn_logout, (dialog, which) -> {
                    Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                })
                .show();
    }
}