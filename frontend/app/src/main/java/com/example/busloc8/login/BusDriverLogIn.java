package com.example.busloc8.login;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.busloc8.DriverMainPage;
import com.example.busloc8.R;
import com.example.busloc8.dto.LoginRequest;
import com.example.busloc8.dto.LoginResponse;
import com.example.busloc8.retrofit.RetrofitClient;
import com.example.busloc8.utils.SessionManager;
import com.google.android.material.textfield.TextInputEditText;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class BusDriverLogIn extends AppCompatActivity {

    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_bus_driver_log_in);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        TextInputEditText emailInput = findViewById(R.id.StudentId);
        TextInputEditText passwordInput = findViewById(R.id.StudentPassword);
        AppCompatButton loginBtn = findViewById(R.id.LogInBtn);

        sharedPreferences = getSharedPreferences("Users", MODE_PRIVATE);

        // Pre-fill demo driver credentials for easy testing
        if (emailInput != null) emailInput.setText("driver@ace.edu");
        if (passwordInput != null) passwordInput.setText("123456");

        loginBtn.setOnClickListener(v -> {
            String email = emailInput.getText().toString().trim();
            String password = passwordInput.getText().toString().trim();

            if (email.isEmpty()) {
                Toast.makeText(this, "Email cannot be empty", Toast.LENGTH_SHORT).show();
                return;
            }
            if (password.isEmpty()) {
                Toast.makeText(this, "Password cannot be empty", Toast.LENGTH_SHORT).show();
                return;
            }

            loginDriver(email, password);
        });
    }

    private void loginDriver(String email, String password) {
        LoginRequest request = new LoginRequest(email, password);

        RetrofitClient.getApi().login(request).enqueue(new Callback<LoginResponse>() {
            @Override
            public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    LoginResponse body = response.body();

                    String assignedBus = body.getAssignedBusNumber() != null ? body.getAssignedBusNumber() : "08";
                    int role = body.getUserType() > 0 ? body.getUserType() : 2;
                    SessionManager.saveSession(
                            BusDriverLogIn.this,
                            body.getToken(),
                            email,
                            body.getFullName(),
                            role,
                            assignedBus
                    );

                    Toast.makeText(BusDriverLogIn.this, "Welcome Driver!", Toast.LENGTH_SHORT).show();

                    Intent intent = new Intent(BusDriverLogIn.this, DriverMainPage.class);
                    intent.putExtra("busNumber", assignedBus);
                    intent.putExtra("driverEmail", email);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                } else {
                    Toast.makeText(BusDriverLogIn.this, "Invalid Driver Credentials", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<LoginResponse> call, Throwable t) {
                Toast.makeText(BusDriverLogIn.this, "Connection Error: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }
}
