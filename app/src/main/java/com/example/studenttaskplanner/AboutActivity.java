package com.example.studenttaskplanner;

import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.example.studenttaskplanner.data.TaskStorageManager;
import com.example.studenttaskplanner.util.NavHelper;
import com.example.studenttaskplanner.util.ThemeHelper;
import com.example.studenttaskplanner.util.UiUtils;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;

/**
 * Screen 5: About Screen presenting application overview, key features,
 * technical stack, internship project details, and offline privacy promise.
 */
public class AboutActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        TaskStorageManager storage = new TaskStorageManager(this);
        ThemeHelper.applySavedTheme(storage);
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_about);

        UiUtils.applySystemBarInsets(findViewById(R.id.rootAbout));

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        UiUtils.setupToolbarBack(this, toolbar);

        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        NavHelper.setupBottomNav(this, bottomNav, R.id.nav_about);

        TextView tvVersion = findViewById(R.id.tvAppVersion);
        tvVersion.setText(resolveVersionLabel());
    }

    @Override
    protected void onResume() {
        super.onResume();
        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        bottomNav.setSelectedItemId(R.id.nav_about);
    }

    private String resolveVersionLabel() {
        try {
            PackageInfo info = getPackageManager().getPackageInfo(getPackageName(), 0);
            String versionName = info.versionName == null ? "1.0" : info.versionName;
            long versionCode = android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P
                    ? info.getLongVersionCode()
                    : info.versionCode;
            return "Version " + versionName + " (Build " + versionCode + ")";
        } catch (PackageManager.NameNotFoundException e) {
            return getString(R.string.app_version_label);
        }
    }
}
