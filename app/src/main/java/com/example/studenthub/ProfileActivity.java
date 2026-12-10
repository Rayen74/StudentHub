package com.example.studenthub;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ProfileActivity extends BaseActivity {

    private SessionManager sessionManager;
    private DatabaseHelper databaseHelper;

    private TextInputEditText etProfileNom, etProfilePrenom, etProfileEmail;
    private TextView tvAvatarInitials, tvProfileFullName, tvProfileHeaderEmail;
    private MaterialButton btnEditSaveProfile, btnCancelEdit, btnGoToSecurity;

    private boolean isEditing = false;
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sessionManager = new SessionManager(this);
        databaseHelper = new DatabaseHelper(this);

        setContentView(R.layout.activity_profile);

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
                Log.e("ProfileActivity", "Error loading profile data", e);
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
                Log.e("ProfileActivity", "Error updating profile", e);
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
