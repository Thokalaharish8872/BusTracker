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
import com.example.busloc8.dto.LoginResponse;
import com.example.busloc8.dto.SignUpRequest;
import com.example.busloc8.retrofit.RetrofitClient;
import com.example.busloc8.utils.SessionManager;
import com.google.android.material.textfield.TextInputEditText;

import java.io.IOException;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SignUp extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_sign_up);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        TextInputEditText fullNameInput = findViewById(R.id.FullName);
        TextInputEditText studentIdInputText = findViewById(R.id.StudentId);
        TextInputEditText studentPasswordInputText = findViewById(R.id.StudentPassword);
        TextInputEditText assignedBusInput = findViewById(R.id.AssignedBus);
        Button signupBtn = findViewById(R.id.SignUpBtn);
        TextView loginPagebtn = findViewById(R.id.LogInBtn);

        signupBtn.setOnClickListener(view -> {
            String fullName = fullNameInput != null && fullNameInput.getText() != null
                    ? fullNameInput.getText().toString().trim() : "";
            String email = studentIdInputText.getText() != null
                    ? studentIdInputText.getText().toString().trim() : "";
            String password = studentPasswordInputText.getText() != null
                    ? studentPasswordInputText.getText().toString().trim() : "";
            String busNumber = assignedBusInput != null && assignedBusInput.getText() != null
                    ? assignedBusInput.getText().toString().trim() : "08";

            if (email.isEmpty()) {
                Toast.makeText(SignUp.this, "Email cannot be empty", Toast.LENGTH_SHORT).show();
                return;
            }
            if (password.isEmpty()) {
                Toast.makeText(SignUp.this, "Password cannot be empty", Toast.LENGTH_SHORT).show();
                return;
            }
            if (fullName.isEmpty()) {
                fullName = email.contains("@") ? email.substring(0, email.indexOf('@')) : email;
            }
            if (busNumber.isEmpty()) {
                busNumber = "08";
            }

            signup(fullName, email, password, busNumber);
        });

        loginPagebtn.setOnClickListener(view -> {
            startActivity(new Intent(SignUp.this, Login.class));
            finish();
        });
    }

    private void signup(String fullName, String email, String password, String busNumber) {
        SignUpRequest request = new SignUpRequest(email, password, fullName, "", 1, busNumber);

        RetrofitClient.getApi(this).signup(request).enqueue(new Callback<LoginResponse>() {
            @Override
            public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    LoginResponse body = response.body();
                    SessionManager.saveSession(
                            SignUp.this,
                            body.getToken(),
                            body.getUsername() != null ? body.getUsername() : email,
                            body.getFullName() != null ? body.getFullName() : fullName,
                            1,
                            body.getAssignedBusNumber() != null ? body.getAssignedBusNumber() : busNumber
                    );

                    Toast.makeText(SignUp.this, "Account created successfully!", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(SignUp.this, ActivityForFragments.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                } else {
                    String errMsg = "Sign up failed";
                    if (response.errorBody() != null) {
                        try {
                            String raw = response.errorBody().string();
                            if (!raw.isEmpty()) errMsg = raw;
                        } catch (IOException ignored) {}
                    }
                    Toast.makeText(SignUp.this, errMsg, Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<LoginResponse> call, Throwable t) {
                Toast.makeText(SignUp.this, "Connection Error: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }
}
