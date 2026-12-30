package com.example.turnwise;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class ForgotPasswordActivity extends AppCompatActivity {

    private TextInputLayout tilEmail;
    private TextInputEditText etEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        tilEmail = findViewById(R.id.tilEmail);
        etEmail = findViewById(R.id.etEmail);
        MaterialButton btnSend = findViewById(R.id.btnSendRecovery);
        MaterialButton btnBack = findViewById(R.id.btnBackToLogin);

        btnSend.setOnClickListener(v -> sendRecovery());
        btnBack.setOnClickListener(v -> finish());
    }

    private void sendRecovery() {
        tilEmail.setError(null);
        String email = etEmail.getText() == null ? "" : etEmail.getText().toString().trim();

        if (email.isEmpty()) {
            tilEmail.setError(getString(R.string.err_email_required));
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.setError(getString(R.string.err_email_invalid));
            return;
        }
        if (!UserStore.accountExists(email)) {
            tilEmail.setError(getString(R.string.err_email_not_found));
            return;
        }

        // simulated: no real email is sent
        UserStore.setRecoveryEmail(email);
        Toast.makeText(this, R.string.msg_recovery_sent, Toast.LENGTH_SHORT).show();
        startActivity(new Intent(ForgotPasswordActivity.this, ResetPasswordActivity.class));
        finish();
    }
}