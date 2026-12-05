package com.example.studenthub;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.graphics.Insets;
import androidx.core.os.LocaleListCompat;
import androidx.core.view.GravityCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;

public class HeaderFragment extends Fragment {

    private SessionManager sessionManager;
    private MaterialButton btnToggleLang;
    private MaterialButton btnToggleTheme;
    private View headerContainer;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_header, container, false);

        if (getContext() != null) {
            sessionManager = new SessionManager(getContext());
        }

        headerContainer = view.findViewById(R.id.headerContainer);
        ImageView btnMenu = view.findViewById(R.id.btnMenu);
        btnToggleLang = view.findViewById(R.id.btnToggleLang);
        btnToggleTheme = view.findViewById(R.id.btnToggleTheme);

        // Apply WindowInsets to respect system status bar height cleanly
        ViewCompat.setOnApplyWindowInsetsListener(headerContainer, (v, insets) -> {
            Insets statusBarInsets = insets.getInsets(WindowInsetsCompat.Type.statusBars());
            v.setPadding(v.getPaddingLeft(), statusBarInsets.top + 8, v.getPaddingRight(), v.getPaddingBottom());
            return insets;
        });

        // Hamburger Menu click listener
        btnMenu.setOnClickListener(v -> {
            if (getActivity() != null) {
                DrawerLayout drawerLayout = getActivity().findViewById(R.id.drawerLayout);
                if (drawerLayout != null) {
                    if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
                        drawerLayout.closeDrawer(GravityCompat.START);
                    } else {
                        drawerLayout.openDrawer(GravityCompat.START);
                    }
                }
            }
        });

        updateControlLabels();

        // Language Toggle
        btnToggleLang.setOnClickListener(v -> {
            if (sessionManager == null) return;
            String currentLang = sessionManager.getLanguage();
            String newLang = "en".equalsIgnoreCase(currentLang) ? "fr" : "en";
            sessionManager.setLanguage(newLang);

            LocaleListCompat appLocales = LocaleListCompat.forLanguageTags(newLang);
            AppCompatDelegate.setApplicationLocales(appLocales);
        });

        // Theme Toggle
        btnToggleTheme.setOnClickListener(v -> {
            if (sessionManager == null) return;
            boolean currentDark = sessionManager.isDarkMode();
            boolean newDark = !currentDark;
            sessionManager.setDarkMode(newDark);
            if (newDark) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
            }
        });

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        updateControlLabels();
    }

    private void updateControlLabels() {
        if (sessionManager == null) return;

        if (btnToggleTheme != null) {
            if (sessionManager.isDarkMode()) {
                btnToggleTheme.setText(getString(R.string.theme_dark));
            } else {
                btnToggleTheme.setText(getString(R.string.theme_light));
            }
        }

        if (btnToggleLang != null) {
            String currentLang = sessionManager.getLanguage();
            if ("en".equalsIgnoreCase(currentLang)) {
                btnToggleLang.setText(getString(R.string.lang_en));
            } else {
                btnToggleLang.setText(getString(R.string.lang_fr));
            }
        }
    }
}
