package com.example.studenthub;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.navigation.NavigationView;
import com.google.android.material.textfield.TextInputEditText;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ProfileActivity extends AppCompatActivity {

    private SessionManager sessionManager;
    private DatabaseHelper databaseHelper;

    private TextInputEditText etProfileNom, etProfilePrenom, etProfileEmail;
    private TextView tvAvatarInitials, tvProfileFullName, tvProfileHeaderEmail;
    private MaterialButton btnEditSaveProfile, btnCancelEdit, btnGoToSecurity;
    private DrawerLayout drawerLayout;

    private boolean isEditing = false;
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sessionManager = new SessionManager(this);
        databaseHelper = new DatabaseHelper(this);

        if (!sessionManager.isLoggedIn()) {
            Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
            return;
        }

        setContentView(R.layout.activity_profile);

        ImageView btnMenu = findViewById(R.id.btnMenu);
        ImageView ivBack = findViewById(R.id.ivBack);
        drawerLayout = findViewById(R.id.drawerLayout);
        NavigationView navigationView = findViewById(R.id.navigationView);

        tvAvatarInitials = findViewById(R.id.tvAvatarInitials);
        tvProfileFullName = findViewById(R.id.tvProfileFullName);
        tvProfileHeaderEmail = findViewById(R.id.tvProfileHeaderEmail);

        etProfileNom = findViewById(R.id.etProfileNom);
        etProfilePrenom = findViewById(R.id.etProfilePrenom);
        etProfileEmail = findViewById(R.id.etProfileEmail);

        btnEditSaveProfile = findViewById(R.id.btnEditSaveProfile);
        btnCancelEdit = findViewById(R.id.btnCancelEdit);
        btnGoToSecurity = findViewById(R.id.btnGoToSecurity);
        MaterialButton btnProfileLogout = findViewById(R.id.btnProfileLogout);

        BottomNavigationView bottomNavigationView = findViewById(R.id.bottomNavigationView);

        // Setup Drawer Header Info
        if (navigationView != null) {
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

            navigationView.setCheckedItem(R.id.nav_drawer_profile);
            navigationView.setNavigationItemSelectedListener(item -> {
                if (drawerLayout != null) {
                    drawerLayout.closeDrawer(GravityCompat.START);
                }
                int id = item.getItemId();
                if (id == R.id.nav_drawer_home) {
                    navigateToHome();
                    return true;
                } else if (id == R.id.nav_drawer_subjects) {
                    Intent intent = new Intent(ProfileActivity.this, SubjectsActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                    startActivity(intent);
                    finish();
                    return true;
                } else if (id == R.id.nav_drawer_tasks) {
                    Intent intent = new Intent(ProfileActivity.this, TasksActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                    startActivity(intent);
                    finish();
                    return true;
                } else if (id == R.id.nav_drawer_profile) {
                    return true;
                } else if (id == R.id.nav_drawer_users) {
                    startActivity(new Intent(ProfileActivity.this, UserListActivity.class));
                    return true;
                } else if (id == R.id.nav_drawer_security) {
                    startActivity(new Intent(ProfileActivity.this, SecurityActivity.class));
                    return true;
                } else if (id == R.id.nav_drawer_logout) {
                    showLogoutConfirmationDialog();
                    return true;
                }
                return false;
            });
        }

        if (btnMenu != null && drawerLayout != null) {
            btnMenu.setOnClickListener(v -> {
                if (drawerLayout.isOpen()) {
                    drawerLayout.closeDrawer(GravityCompat.START);
                } else {
                    drawerLayout.openDrawer(GravityCompat.START);
                }
            });
        }

        if (ivBack != null) {
            ivBack.setOnClickListener(v -> navigateToHome());
        }

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (drawerLayout != null && drawerLayout.isOpen()) {
                    drawerLayout.closeDrawer(GravityCompat.START);
                } else {
                    navigateToHome();
                }
            }
        });

        loadProfileData();

        btnEditSaveProfile.setOnClickListener(v -> {
            if (!isEditing) {
                setEditingMode(true);
            } else {
                saveProfileChanges();
            }
        });

        btnCancelEdit.setOnClickListener(v -> {
            loadProfileData();
            setEditingMode(false);
        });

        btnGoToSecurity.setOnClickListener(v -> {
            Intent intent = new Intent(ProfileActivity.this, SecurityActivity.class);
            startActivity(intent);
        });

        btnProfileLogout.setOnClickListener(v -> showLogoutConfirmationDialog());

        // Persistent Bottom Navigation
        if (bottomNavigationView != null) {
            bottomNavigationView.setSelectedItemId(R.id.nav_profile);
            bottomNavigationView.setOnItemSelectedListener(item -> {
                int id = item.getItemId();
                if (id == R.id.nav_home) {
                    navigateToHome();
                    return true;
                } else if (id == R.id.nav_subjects) {
                    Intent intent = new Intent(ProfileActivity.this, SubjectsActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                    startActivity(intent);
                    finish();
                    return true;
                } else if (id == R.id.nav_tasks) {
                    Intent intent = new Intent(ProfileActivity.this, TasksActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                    startActivity(intent);
                    finish();
                    return true;
                } else if (id == R.id.nav_profile) {
                    return true;
                }
                return false;
            });
        }
    }

    private void navigateToHome() {
        Intent intent = new Intent(ProfileActivity.this, HomeActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
        finish();
    }

    private void loadProfileData() {
        executorService.execute(() -> {
            User user = null;
            try {
                int userId = sessionManager.getUserId();
                user = databaseHelper.getUserById(userId);
            } catch (Exception e) {
                e.printStackTrace();
            }

            if (user == null) {
                user = new User(
                        sessionManager.getUserId(),
                        sessionManager.getNom(),
                        sessionManager.getPrenom(),
                        sessionManager.getEmail()
                );
            }

            final User finalUser = user;
            mainHandler.post(() -> {
                if (isFinishing() || isDestroyed()) {
                    return;
                }

                String nom = finalUser.getNom() != null ? finalUser.getNom() : "";
                String prenom = finalUser.getPrenom() != null ? finalUser.getPrenom() : "";
                String email = finalUser.getEmail() != null ? finalUser.getEmail() : "";

                if (etProfileNom != null) etProfileNom.setText(nom);
                if (etProfilePrenom != null) etProfilePrenom.setText(prenom);
                if (etProfileEmail != null) etProfileEmail.setText(email);

                if (tvProfileFullName != null) {
                    String fullName = (nom + " " + prenom).trim();
                    tvProfileFullName.setText(fullName.isEmpty() ? "Student" : fullName);
                }
                if (tvProfileHeaderEmail != null) {
                    tvProfileHeaderEmail.setText(email);
                }

                String initials = "";
                if (!prenom.isEmpty()) {
                    initials += prenom.substring(0, 1).toUpperCase();
                }
                if (!nom.isEmpty()) {
                    initials += nom.substring(0, 1).toUpperCase();
                }
                if (initials.isEmpty()) {
                    initials = "U";
                }
                if (tvAvatarInitials != null) {
                    tvAvatarInitials.setText(initials);
                }
            });
        });
    }

    private void setEditingMode(boolean enabled) {
        isEditing = enabled;
        if (etProfileNom != null) etProfileNom.setEnabled(enabled);
        if (etProfilePrenom != null) etProfilePrenom.setEnabled(enabled);

        if (enabled) {
            if (btnEditSaveProfile != null) btnEditSaveProfile.setText(getString(R.string.profile_save_changes_button));
            if (btnCancelEdit != null) btnCancelEdit.setVisibility(View.VISIBLE);
        } else {
            if (btnEditSaveProfile != null) btnEditSaveProfile.setText(getString(R.string.profile_edit_button));
            if (btnCancelEdit != null) btnCancelEdit.setVisibility(View.GONE);
        }
    }

    private void saveProfileChanges() {
        String newNom = etProfileNom != null && etProfileNom.getText() != null ? etProfileNom.getText().toString().trim() : "";
        String newPrenom = etProfilePrenom != null && etProfilePrenom.getText() != null ? etProfilePrenom.getText().toString().trim() : "";

        if (newNom.isEmpty() || newPrenom.isEmpty()) {
            Toast.makeText(this, getString(R.string.profile_empty_names_error), Toast.LENGTH_SHORT).show();
            return;
        }

        int userId = sessionManager.getUserId();
        executorService.execute(() -> {
            boolean success = false;
            try {
                success = databaseHelper.updateUserProfile(userId, newNom, newPrenom);
            } catch (Exception e) {
                e.printStackTrace();
            }

            final boolean finalSuccess = success;
            mainHandler.post(() -> {
                if (isFinishing() || isDestroyed()) {
                    return;
                }

                if (finalSuccess) {
                    sessionManager.updateUserInfo(newNom, newPrenom);
                    Toast.makeText(ProfileActivity.this, getString(R.string.profile_update_success), Toast.LENGTH_SHORT).show();
                    loadProfileData();
                    setEditingMode(false);
                } else {
                    Toast.makeText(ProfileActivity.this, getString(R.string.profile_update_error), Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    private void showLogoutConfirmationDialog() {
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle(R.string.logout_confirm_title)
                .setMessage(R.string.logout_confirm_message)
                .setPositiveButton(R.string.logout_button, (dialog, which) -> {
                    sessionManager.logoutUser();
                    Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                })
                .setNegativeButton(R.string.cancel, (dialog, which) -> dialog.dismiss())
                .show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executorService.shutdown();
    }
}
