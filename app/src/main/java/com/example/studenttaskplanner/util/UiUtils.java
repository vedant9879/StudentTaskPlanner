package com.example.studenttaskplanner.util;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

/**
 * Shared UI helper methods for consistent edge-to-edge insets and styling.
 */
public final class UiUtils {

    private UiUtils() {
    }

    public static void applySystemBarInsets(View rootView) {
        ViewCompat.setOnApplyWindowInsetsListener(rootView, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            Insets ime = insets.getInsets(WindowInsetsCompat.Type.ime());
            int bottomInset = Math.max(systemBars.bottom, ime.bottom);
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, bottomInset);
            return insets;
        });
    }

    public static void applyRoundedTint(View view, int color, float radiusDp) {
        Context ctx = view.getContext();
        float radiusPx = radiusDp * ctx.getResources().getDisplayMetrics().density;
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(radiusPx);
        view.setBackground(drawable);
    }

    public static void setupToolbarBack(AppCompatActivity activity,
                                        com.google.android.material.appbar.MaterialToolbar toolbar) {
        toolbar.setNavigationOnClickListener(v -> activity.getOnBackPressedDispatcher().onBackPressed());
    }
}
