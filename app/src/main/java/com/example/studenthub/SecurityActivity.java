package com.example.studenthub;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SecurityActivity extends BaseActivity {

    private SessionManager sessionManager;
    private DatabaseHelper databaseHelper;

    private TextInputEditText etCurrentPassword, etNewPassword, etConfirmNewPassword;

    private final ExecutorService executorService = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sessionManager = new SessionManager(this);
        databaseHelper = new DatabaseHelper(this);

        setContentView(R.layout.activity_security);

        etCurrentPassword = findViewById(R.id.etCurrentPassword);
        etNewPassword = findViewById(R.id.etNewPassword);
        etConfirmNewPassword = findViewById(R.id.etConfirmNewPassword);
        MaterialButton btnUpdatePassword = findViewById(R.id.btnUpdatePassword);

        btnUpdatePassword.setOnClickListener(v -> handlePasswordUpdate());
    }

    private void handlePasswordUpdate() {
        String currentPass = etCurrentPassword.getText() != null ? etCurrentPassword.getText().toString().trim() : "";
        String newPass = etNewPassword.getText() != null ? etNewPassword.getText().toString().trim() : "";
        String confirmPass = etConfirmNewPassword.getText() != null ? etConfirmNewPassword.getText().toString().trim() : "";

        if (currentPass.isEmpty() || newPass.isEmpty() || confirmPass.isEmpty()) {
            Toast.makeText(this, getString(R.string.login_empty_fields), Toast.LENGTH_SHORT).show();
            return;
        }

        if (!newPass.equals(confirmPass)) {
            etConfirmNewPassword.setError(getString(R.string.password_mismatch));
            Toast.makeText(this, getString(R.string.password_mismatch), Toast.LENGTH_SHORT).show();
            return;
        }

        if (newPass.length() < 6) {
            etNewPassword.setError(getString(R.string.password_too_short));
            Toast.makeText(this, getString(R.string.password_too_short), Toast.LENGTH_SHORT).show();
            return;
        }

        int userId = sessionManager.getUserId();
        executorService.execute(() -> {
            boolean verified = databaseHelper.verifyCurrentPassword(userId, currentPass);
            if (!verified) {
                mainHandler.post(() -> {
                    if (!isFinishing() && !isDestroyed()) {
                        etCurrentPassword.setError(getString(R.string.password_current_incorrect));
                        Toast.makeText(SecurityActivity.this, getString(R.string.password_current_incorrect), Toast.LENGTH_SHORT).show();
                    }
                });
                return;
            }

            boolean success = databaseHelper.updateUserPassword(userId, newPass);
            mainHandler.post(() -> {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                if (success) {
                    LottieFeedbackDialog.showSuccess(SecurityActivity.this,
                            getString(R.string.security_page_title),
                            getString(R.string.password_updated_successfully),
                            this::finish);
                } else {
                    Toast.makeText(SecurityActivity.this, getString(R.string.password_update_error), Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executorService.shutdown();
    }
}
