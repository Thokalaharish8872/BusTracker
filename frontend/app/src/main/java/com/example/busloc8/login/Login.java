package com.example.busloc8.login;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.busloc8.R;
import com.example.busloc8.activities.ActivityForFragments;
import com.example.busloc8.dto.LoginRequest;
import com.example.busloc8.dto.LoginResponse;
import com.example.busloc8.retrofit.RetrofitClient;
import com.example.busloc8.utils.SessionManager;
import com.google.android.material.textfield.TextInputEditText;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class Login extends AppCompatActivity {

    SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        TextInputEditText studentIdInputText = findViewById(R.id.StudentId);
        TextInputEditText studentPasswordInputText = findViewById(R.id.StudentPassword);
        Button login = findViewById(R.id.LogInBtn);
        TextView signUpPageBtn = findViewById(R.id.SignUpBtn);
        sharedPreferences = getSharedPreferences("Users", MODE_PRIVATE);

        login.setOnClickListener(v -> {
            String studentEmail = studentIdInputText.getText() != null
                    ? studentIdInputText.getText().toString().trim() : "";
            String studentPassword = studentPasswordInputText.getText() != null
                    ? studentPasswordInputText.getText().toString().trim() : "";

            if (studentEmail.isEmpty()) {
                Toast.makeText(Login.this, "Email Cannot be Empty", Toast.LENGTH_SHORT).show();
                return;
            }
            if (studentPassword.isEmpty()) {
                Toast.makeText(Login.this, "Password Cannot be Empty", Toast.LENGTH_SHORT).show();
                return;
            }
            login(studentEmail, studentPassword);
        });

        signUpPageBtn.setOnClickListener(view -> startActivity(new Intent(Login.this, SignUp.class)));
    }

    public void login(String email, String password) {
        LoginRequest request = new LoginRequest(email, password);
        RetrofitClient.getApi(this).login(request)
                .enqueue(new Callback<LoginResponse>() {
                    @Override
                    public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            LoginResponse body = response.body();
                            int role = body.getUserType() > 0 ? body.getUserType() : 1;
                            SessionManager.saveSession(
                                    Login.this,
                                    body.getToken(),
                                    body.getUsername() != null ? body.getUsername() : email,
                                    body.getFullName(),
                                    role,
                                    body.getAssignedBusNumber()
                            );
                            Intent intent = new Intent(Login.this, ActivityForFragments.class);
                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            startActivity(intent);
                            finish();
                        } else {
                            Toast.makeText(Login.this, "Invalid Credentials", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<LoginResponse> call, Throwable t) {
                        Toast.makeText(Login.this, "Connection Error: " + t.getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
    }
}
