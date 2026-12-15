package com.example.busloc8;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.busloc8.login.UserTypeActivity;
import com.example.busloc8.utils.SessionManager;

public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        ImageView ivLogo = findViewById(R.id.ivLogo);
        TextView tvAppName = findViewById(R.id.tvAppName);

        ivLogo.setTranslationY(100f);
        tvAppName.setTranslationY(100f);

        ivLogo.animate()
                .translationY(0f)
                .alpha(1f)
                .setDuration(1000)
                .start();

        tvAppName.animate()
                .translationY(0f)
                .alpha(1f)
                .setDuration(1000)
                .setStartDelay(300)
                .start();

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            Intent next = SessionManager.getDashboardIntent(SplashActivity.this);
            if (next == null) {
                next = new Intent(SplashActivity.this, UserTypeActivity.class);
            }
            startActivity(next);
            finish();
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        }, 2000);
    }
}
