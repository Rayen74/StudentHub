package com.example.studenthub;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.google.android.material.navigation.NavigationView;

/**
 * BaseActivity handles automatic session verification, 3-minute background
 * inactivity timeout enforcement, and centralized Navigation Drawer logic
 * across all protected StudentHub activities.
 */
public abstract class BaseActivity extends AppCompatActivity {
    protected SessionManager sessionManager;
    protected DrawerLayout drawerLayout;
    protected NavigationView navigationView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        sessionManager = new SessionManager(this);
    }

    @Override
    public void setContentView(int layoutResID) {
        super.setContentView(layoutResID);
        setupNavigationDrawer();
    }

    @Override
    public void setContentView(View view) {
        super.setContentView(view);
        setupNavigationDrawer();
    }

    protected void setupNavigationDrawer() {
        drawerLayout = findViewById(R.id.drawerLayout);
        navigationView = findViewById(R.id.navigationView);

        if (drawerLayout != null && navigationView != null) {
            if (isFormOrDetailScreen()) {
                drawerLayout.setDrawerLockMode(DrawerLayout.LOCK_MODE_LOCKED_CLOSED);
            } else {
                drawerLayout.setDrawerLockMode(DrawerLayout.LOCK_MODE_UNLOCKED);
            }

            View headerView = navigationView.getHeaderView(0);
            if (headerView != null) {
                TextView tvDrawerName = headerView.findViewById(R.id.tvDrawerName);
                TextView tvDrawerEmail = headerView.findViewById(R.id.tvDrawerEmail);
                String fullName = sessionManager.getPrenom() + " " + sessionManager.getNom();
                if (tvDrawerName != null) {
                    tvDrawerName.setText(fullName.trim().isEmpty() ? "Student" : fullName.trim());
                }
                if (tvDrawerEmail != null) {
                    tvDrawerEmail.setText(sessionManager.getEmail());
                }
            }

            navigationView.setNavigationItemSelectedListener(item -> {
                drawerLayout.closeDrawer(GravityCompat.START);
                int id = item.getItemId();
                if (id == R.id.nav_drawer_home) {
                    navigateTo(HomeActivity.class);
                    return true;
                } else if (id == R.id.nav_drawer_subjects) {
                    navigateTo(SubjectsActivity.class);
                    return true;
                } else if (id == R.id.nav_drawer_tasks) {
                    navigateTo(TasksActivity.class);
                    return true;
                } else if (id == R.id.nav_drawer_profile) {
                    navigateTo(ProfileActivity.class);
                    return true;
                } else if (id == R.id.nav_drawer_users) {
                    navigateTo(UserListActivity.class);
                    return true;
                } else if (id == R.id.nav_drawer_security) {
                    navigateTo(SecurityActivity.class);
                    return true;
                } else if (id == R.id.nav_drawer_logout) {
                    showLogoutConfirmationDialog();
                    return true;
                }
                return false;
            });
        }
    }

    private void navigateTo(Class<?> targetActivity) {
        if (!getClass().equals(targetActivity)) {
            Intent intent = new Intent(this, targetActivity);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
        }
    }

    private void showLogoutConfirmationDialog() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.logout_confirm_title)
                .setMessage(R.string.logout_confirm_message)
                .setPositiveButton(R.string.logout_button, (dialog, which) -> {
                    sessionManager.logoutUser();
                    Intent intent = new Intent(this, LoginActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                })
                .setNegativeButton(R.string.cancel, (dialog, which) -> dialog.dismiss())
                .show();
    }

    public void toggleDrawer() {
        if (drawerLayout != null) {
            if (drawerLayout.isOpen()) {
                drawerLayout.closeDrawer(GravityCompat.START);
            } else {
                drawerLayout.openDrawer(GravityCompat.START);
            }
        }
    }

    /**
     * Override in form or detail activities to return true so that back navigation
     * is preserved and the navigation drawer is locked/bypassed.
     */
    public boolean isFormOrDetailScreen() {
        return false;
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
