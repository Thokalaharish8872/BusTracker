package com.example.busloc8;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.example.busloc8.fragments.AdminBusesFragment;
import com.example.busloc8.fragments.AdminTripsFragment;
import com.example.busloc8.fragments.AdminUsersFragment;
import com.example.busloc8.fragments.ProfileFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class ActivityForAdministrator extends AppCompatActivity {

    private final AdminBusesFragment busesFragment = new AdminBusesFragment();
    private final AdminTripsFragment tripsFragment = new AdminTripsFragment();
    private final AdminUsersFragment studentsFragment = AdminUsersFragment.newInstance(1);
    private final AdminUsersFragment driversFragment = AdminUsersFragment.newInstance(2);
    private final ProfileFragment profileFragment = new ProfileFragment();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_for_administrator);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return WindowInsetsCompat.CONSUMED;
        });

        BottomNavigationView navigationView = findViewById(R.id.BottomNavigationView);
        ViewCompat.setOnApplyWindowInsetsListener(navigationView, (v, insets) -> WindowInsetsCompat.CONSUMED);

        if (savedInstanceState == null) {
            loadFragment(busesFragment);
            navigationView.setSelectedItemId(R.id.nav_buses);
        }

        navigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_buses) {
                loadFragment(busesFragment);
                return true;
            } else if (itemId == R.id.nav_trips) {
                loadFragment(tripsFragment);
                return true;
            } else if (itemId == R.id.nav_students) {
                loadFragment(studentsFragment);
                return true;
            } else if (itemId == R.id.nav_drivers) {
                loadFragment(driversFragment);
                return true;
            } else if (itemId == R.id.nav_profile) {
                loadFragment(profileFragment);
                return true;
            }
            return false;
        });
    }

    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.FrameLayout, fragment)
                .commit();
    }
}
