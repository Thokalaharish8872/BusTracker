package com.example.busloc8.activities;

import android.content.SharedPreferences;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.animation.ScaleAnimation;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.example.busloc8.R;
import com.example.busloc8.fragments.AwardsFragment;
import com.example.busloc8.fragments.DirectionsFragment;
import com.example.busloc8.fragments.FavoritesFragment;
import com.example.busloc8.fragments.HomeFragment;
import com.example.busloc8.fragments.ProfileFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class ActivityForFragments extends AppCompatActivity {

    HomeFragment homeFragment = new HomeFragment();
    DirectionsFragment directionsFragment = new DirectionsFragment();
    FavoritesFragment favoritesFragment = new FavoritesFragment();
    AwardsFragment awardsFragment = new AwardsFragment();
    ProfileFragment profileFragment = new ProfileFragment();
    BottomNavigationView btmView;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_for_fragments);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return WindowInsetsCompat.CONSUMED;
        });

        btmView = findViewById(R.id.BottomNavigationView);
        ViewCompat.setOnApplyWindowInsetsListener(btmView, (v, insets) -> WindowInsetsCompat.CONSUMED);
        MenuItem item = btmView.getMenu().getItem(0);
        SetFrame(homeFragment,true,item);


        btmView.setOnNavigationItemSelectedListener(new BottomNavigationView.OnNavigationItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {

                if (isFeePaid()) {

                    if (item.getItemId() == R.id.Home) SetFrame(homeFragment, false, item);
                    else if (item.getItemId() == R.id.Directions)
                        SetFrame(directionsFragment, false, item);
                    else if (item.getItemId() == R.id.Favourites)
                        SetFrame(favoritesFragment, false, item);
                    else if (item.getItemId() == R.id.Rewards)
                        SetFrame(awardsFragment, false, item);
                    else SetFrame(profileFragment, false, item);
                }else{
                    Toast.makeText(ActivityForFragments.this,"Please Pay the Fee to Continue with the App",Toast.LENGTH_SHORT).show();
                }

                    return true;

            }
        });
    }

    private boolean isFeePaid() {
        return true;
    }

    void SetFrame(Fragment fragment, boolean flag, MenuItem item) {
        FragmentTransaction ft = getSupportFragmentManager().beginTransaction();
        if (flag) ft.add(R.id.FrameLayout, fragment);
        else ft.replace(R.id.FrameLayout, fragment);
        ft.commit();
    }


     }

