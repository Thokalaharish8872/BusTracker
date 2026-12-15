package com.example.busloc8.login;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.example.busloc8.ActivityForAdministrator;
import com.example.busloc8.R;
import com.example.busloc8.dto.LoginRequest;
import com.example.busloc8.dto.LoginResponse;
import com.example.busloc8.retrofit.RetrofitClient;
import com.example.busloc8.utils.SessionManager;
import com.google.android.material.textfield.TextInputEditText;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AdministratorLogin extends AppCompatActivity {

    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);

        TextInputEditText emailInput = findViewById(R.id.StudentId);
        TextInputEditText passwordInput = findViewById(R.id.StudentPassword);
        Button loginBtn = findViewById(R.id.LogInBtn);
        TextView titleText = findViewById(R.id.loginText);
        TextView subTitleText = findViewById(R.id.textView);
        TextView signUpBtn = findViewById(R.id.SignUpBtn);

        sharedPreferences = getSharedPreferences("Users", MODE_PRIVATE);

        if (titleText != null) titleText.setText("ADMIN LOGIN");
        if (subTitleText != null) subTitleText.setText("Sign in to manage fleet & users");
        if (signUpBtn != null) signUpBtn.setVisibility(android.view.View.GONE);
        if (emailInput != null) emailInput.setHint("Admin Email");

        // Pre-fill demo administrator credentials
        if (emailInput != null) emailInput.setText("admin@ace.edu");
        if (passwordInput != null) passwordInput.setText("123456");

        loginBtn.setOnClickListener(v -> {
            String email = emailInput.getText().toString().trim();
            String password = passwordInput.getText().toString().trim();

            if (email.isEmpty()) {
                Toast.makeText(this, "Admin email cannot be empty", Toast.LENGTH_SHORT).show();
                return;
            }
            if (password.isEmpty()) {
                Toast.makeText(this, "Password cannot be empty", Toast.LENGTH_SHORT).show();
                return;
            }

            loginAdmin(email, password);
        });
    }

    private void loginAdmin(String email, String password) {
        LoginRequest request = new LoginRequest(email, password);

        RetrofitClient.getApi().login(request).enqueue(new Callback<LoginResponse>() {
            @Override
            public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    LoginResponse body = response.body();

                    SessionManager.saveSession(
                            AdministratorLogin.this,
                            body.getToken(),
                            email,
                            body.getFullName() != null ? body.getFullName() : "Transport Administrator",
                            3,
                            ""
                    );

                    Toast.makeText(AdministratorLogin.this, "Welcome Administrator!", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(AdministratorLogin.this, ActivityForAdministrator.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                } else {
                    Toast.makeText(AdministratorLogin.this, "Invalid Admin Credentials", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<LoginResponse> call, Throwable t) {
                Toast.makeText(AdministratorLogin.this, "Connection Error: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }
}
