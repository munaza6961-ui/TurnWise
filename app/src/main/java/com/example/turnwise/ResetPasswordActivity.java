package com.example.turnwise;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class ResetPasswordActivity extends AppCompatActivity {

    private TextInputLayout tilNewPassword, tilConfirm;
    private TextInputEditText etNewPassword, etConfirm;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reset_password);

        tilNewPassword = findViewById(R.id.tilNewPassword);
        tilConfirm = findViewById(R.id.tilConfirm);
        etNewPassword = findViewById(R.id.etNewPassword);
        etConfirm = findViewById(R.id.etConfirm);
        MaterialButton btnReset = findViewById(R.id.btnResetPassword);

        btnReset.setOnClickListener(v -> resetPassword());
    }

    private void resetPassword() {
        tilNewPassword.setError(null);
        tilConfirm.setError(null);

        String newPassword = textOf(etNewPassword);
        String confirm = textOf(etConfirm);

        if (newPassword.length() < 6) {
            tilNewPassword.setError(getString(R.string.err_password_short));
            return;
        }
        if (!newPassword.equals(confirm)) {
            tilConfirm.setError(getString(R.string.err_confirm_mismatch));
            return;
        }

        if (!UserStore.updatePassword(UserStore.getRecoveryEmail(), newPassword)) {
            Toast.makeText(this, R.string.err_email_not_found, Toast.LENGTH_SHORT).show();
            return;
        }
        Toast.makeText(this, R.string.msg_password_changed, Toast.LENGTH_SHORT).show();
        finish();   // back to Login
    }

    private String textOf(TextInputEditText editText) {
        return editText.getText() == null ? "" : editText.getText().toString();
    }
}