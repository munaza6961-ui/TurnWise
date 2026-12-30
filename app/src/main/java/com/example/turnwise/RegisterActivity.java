package com.example.turnwise;

import android.os.Bundle;
import android.util.Patterns;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class RegisterActivity extends AppCompatActivity {

    private TextInputLayout tilName, tilEmail, tilPassword, tilConfirm;
    private TextInputEditText etName, etEmail, etPassword, etConfirm;
    private RadioGroup accountType;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        tilName = findViewById(R.id.tilName);
        tilEmail = findViewById(R.id.tilEmail);
        tilPassword = findViewById(R.id.tilPassword);
        tilConfirm = findViewById(R.id.tilConfirm);
        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etConfirm = findViewById(R.id.etConfirm);
        accountType = findViewById(R.id.accountType);

        MaterialButton btnCreate = findViewById(R.id.btnCreateAccount);
        MaterialButton btnBack = findViewById(R.id.btnBackToLogin);

        btnCreate.setOnClickListener(v -> attemptRegister());
        btnBack.setOnClickListener(v -> finish());
    }

    private void attemptRegister() {
        tilName.setError(null);
        tilEmail.setError(null);
        tilPassword.setError(null);
        tilConfirm.setError(null);

        String name = textOf(etName).trim();
        String email = textOf(etEmail).trim();
        String password = textOf(etPassword);
        String confirm = textOf(etConfirm);

        if (name.isEmpty()) {
            tilName.setError(getString(R.string.err_name_required));
            return;
        }
        if (email.isEmpty()) {
            tilEmail.setError(getString(R.string.err_email_required));
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.setError(getString(R.string.err_email_invalid));
            return;
        }
        if (UserStore.accountExists(email)) {
            tilEmail.setError(getString(R.string.err_email_exists));
            return;
        }
        if (password.length() < 6) {
            tilPassword.setError(getString(R.string.err_password_short));
            return;
        }
        if (!password.equals(confirm)) {
            tilConfirm.setError(getString(R.string.err_confirm_mismatch));
            return;
        }

        String role = accountType.getCheckedRadioButtonId() == R.id.radioRoleDoctor
                ? UserStore.ROLE_DOCTOR : UserStore.ROLE_USER;
        UserStore.register(name, email, password, role);

        Toast.makeText(this, R.string.msg_registered, Toast.LENGTH_SHORT).show();
        finish();   // back to Login
    }

    private String textOf(TextInputEditText editText) {
        return editText.getText() == null ? "" : editText.getText().toString();
    }
}