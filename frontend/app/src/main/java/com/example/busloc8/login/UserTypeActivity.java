package com.example.busloc8.login;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.busloc8.R;

public class UserTypeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_user_type);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        LinearLayout studentOuter = findViewById(R.id.StudentOuter);
        LinearLayout driverOuter = findViewById(R.id.DriverOuter);
        LinearLayout developerOuter = findViewById(R.id.DeveloperOuter);
        LinearLayout adminOuter = findViewById(R.id.AdminOuter);

        LinearLayout studentInner = findViewById(R.id.StudentInner);
        LinearLayout driverInner = findViewById(R.id.DriverInner);
        LinearLayout developerInner = findViewById(R.id.DeveloperInner);
        LinearLayout adminInner = findViewById(R.id.AdminInner);

        GradientDrawable studentBackgroundOuter = (GradientDrawable) studentOuter.getBackground().mutate();
        GradientDrawable driverBackgroundOuter = (GradientDrawable) driverOuter.getBackground().mutate();
        GradientDrawable developerBackgroundOuter = (GradientDrawable) developerOuter.getBackground().mutate();
        GradientDrawable adminBackgroundOuter = (GradientDrawable) adminOuter.getBackground().mutate();

        GradientDrawable studentBackgroundInner = (GradientDrawable) studentInner.getBackground().mutate();
        GradientDrawable driverBackgroundInner = (GradientDrawable) driverInner.getBackground().mutate();
        GradientDrawable developerBackgroundInner = (GradientDrawable) developerInner.getBackground().mutate();
        GradientDrawable adminBackgroundInner = (GradientDrawable) adminInner.getBackground().mutate();

        studentBackgroundOuter.setColor(Color.parseColor("#F4B9B9"));
        driverBackgroundOuter.setColor(Color.parseColor("#84CBF2"));
        developerBackgroundOuter.setColor(Color.parseColor("#FFCDB7"));
        adminBackgroundOuter.setColor(Color.parseColor("#A0F6DD"));

        studentBackgroundInner.setColor(Color.parseColor("#FA9A9A"));
        driverBackgroundInner.setColor(Color.parseColor("#1E9FF6"));
        developerBackgroundInner.setColor(Color.parseColor("#F08960"));
        adminBackgroundInner.setColor(Color.parseColor("#4CF6D4"));

        driverOuter.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent i = new Intent(UserTypeActivity.this,BusDriverLogIn.class);
                startActivity(i);
            }
        });
        studentOuter.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(UserTypeActivity.this,Login.class);
                startActivity(i);
            }
        });

        adminOuter.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(UserTypeActivity.this,AdministratorLogin.class));
            }
        });


    }
}