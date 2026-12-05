package com.example.studenthub;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

/**
 * BaseActivity handles automatic session verification and 3-minute background
 * inactivity timeout enforcement across all protected StudentHub activities.
 */
public abstract class BaseActivity extends AppCompatActivity {
    protected SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        sessionManager = new SessionManager(this);
    }

    @Override
    protected void onResume() {
        super.onResume();

        // 1. Check if user is logged in
        if (!sessionManager.isLoggedIn()) {
            redirectToLogin();
            return;
        }

        // 2. Check if session expired due to 3 minutes of background inactivity
        if (sessionManager.isSessionExpired()) {
            sessionManager.logoutUser();
            Toast.makeText(this, getString(R.string.session_expired_message), Toast.LENGTH_LONG).show();
            redirectToLogin();
        } else {
            // Update activity timestamp while user is active
            sessionManager.updateLastActiveTime();
        }
    }

    @Override
    protected void onStop() {
        super.onStop();
        // Record timestamp when app moves to background
        if (sessionManager.isLoggedIn()) {
            sessionManager.updateLastActiveTime();
        }
    }

    private void redirectToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
