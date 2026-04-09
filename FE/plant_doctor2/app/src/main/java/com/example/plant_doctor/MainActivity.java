package com.example.plant_doctor;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.example.plant_doctor.ui.home.HomeFragment;
import com.example.plant_doctor.ui.scan.ScanFragment;
import com.example.plant_doctor.ui.history.HistoryFragment;
import com.example.plant_doctor.ui.profile.ProfileFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    BottomNavigationView bottomNavigationView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        bottomNavigationView = findViewById(R.id.bottom_navigation);

        // Fragment mặc định
        if (savedInstanceState == null) {
            loadFragment(new HomeFragment());
        }

        bottomNavigationView.setOnItemSelectedListener(item -> {

            Fragment fragment = null;
            int id = item.getItemId();

            if (id == R.id.nav_home) {
                fragment = new HomeFragment();
            }
            else if (id == R.id.nav_scan) {
                fragment = new ScanFragment();
            }
            else if (id == R.id.nav_history) {
                fragment = new HistoryFragment();
            }
            else if (id == R.id.nav_profile) {
                fragment = new ProfileFragment();
            }

            if (fragment != null) {
                loadFragment(fragment);
            }

            return true;
        });
        
        // Xử lý navigation từ intent extra (khi quay lại từ ResultActivity)
        handleNavigationIntent(getIntent());
    }
    
    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        handleNavigationIntent(intent);
    }
    
    private void handleNavigationIntent(Intent intent) {
        if (intent != null && intent.hasExtra("navigate_to")) {
            String navigateTo = intent.getStringExtra("navigate_to");
            if ("scan".equals(navigateTo)) {
                // Chuyển đến ScanFragment
                bottomNavigationView.setSelectedItemId(R.id.nav_scan);
                loadFragment(new ScanFragment());
            }
        }
    }

    public void navigateToScan() {
        bottomNavigationView.setSelectedItemId(R.id.nav_scan);
        loadFragment(new ScanFragment());
    }

    private void loadFragment(Fragment fragment) {

        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();

    }
}