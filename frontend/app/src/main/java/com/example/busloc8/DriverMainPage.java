package com.example.busloc8;

import android.Manifest;
import android.app.AlertDialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.busloc8.dto.TripRequest;
import com.example.busloc8.dto.TripResponse;
import com.example.busloc8.dto.UserDto;
import com.example.busloc8.retrofit.RetrofitClient;
import com.example.busloc8.service.BusLocationService;
import com.example.busloc8.utils.SessionManager;

import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DriverMainPage extends AppCompatActivity {

    private static final int PERMISSION_REQ_CODE = 101;

    private Button btnStart;
    private TextView tvDriverName, tvBusNo, tvCardName, tvCardEmail, tvGpsStatus, tvSpeed;
    private boolean isSharing = false;
    private String busNumber = "08";
    private String driverEmail = "driver@ace.edu";

    private final BroadcastReceiver locationReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (BusLocationService.ACTION_DRIVER_LOCATION.equals(intent.getAction())) {
                double lat = intent.getDoubleExtra("lat", 0.0);
                double lon = intent.getDoubleExtra("lon", 0.0);
                double speed = intent.getDoubleExtra("speed", 0.0);
                if (tvGpsStatus != null) {
                    tvGpsStatus.setText(String.format(Locale.US, "LIVE %.4f, %.4f", lat, lon));
                }
                if (tvSpeed != null) {
                    tvSpeed.setText(String.format(Locale.US, "%.1f km/h", speed));
                }
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_driver_main_page);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        tvDriverName = findViewById(R.id.textView9);
        tvBusNo = findViewById(R.id.busNo);
        tvCardName = findViewById(R.id.tvDriverCardName);
        tvCardEmail = findViewById(R.id.tvDriverCardEmail);
        tvGpsStatus = findViewById(R.id.tvDriverGpsStatus);
        tvSpeed = findViewById(R.id.tvDriverSpeed);
        btnStart = findViewById(R.id.btnStart);

        ImageButton btnLogout = findViewById(R.id.btnDriverLogout);
        if (btnLogout != null) {
            btnLogout.setOnClickListener(v -> new AlertDialog.Builder(DriverMainPage.this)
                    .setMessage("Are you sure you want to Logout?")
                    .setPositiveButton("Yes", (d, w) -> {
                        if (isSharing) {
                            stopTripAndSharing();
                        }
                        SessionManager.logout(DriverMainPage.this);
                        finish();
                    })
                    .setNegativeButton("No", null)
                    .show());
        }

        SharedPreferences sp = getSharedPreferences("Users", MODE_PRIVATE);
        driverEmail = sp.getString("email", "driver@ace.edu");
        String savedBus = sp.getString("AssignedBus", "08");
        String fullName = sp.getString("fullName", "");
        String driverName = (fullName != null && !fullName.isEmpty())
                ? fullName : sp.getString("userName", "Driver");

        if (getIntent().hasExtra("busNumber")) {
            busNumber = getIntent().getStringExtra("busNumber");
        } else {
            busNumber = savedBus;
        }

        if (tvDriverName != null) tvDriverName.setText("Hi, " + driverName);
        if (tvBusNo != null) tvBusNo.setText(busNumber);
        if (tvCardName != null) tvCardName.setText(driverName);
        if (tvCardEmail != null) tvCardEmail.setText(driverEmail);

        checkAndRequestPermissions();

        btnStart.setOnClickListener(v -> {
            if (!isSharing) {
                startTripAndSharing();
            } else {
                stopTripAndSharing();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        isSharing = BusLocationService.isRunning;
        updateShareButtonUi();
        syncAssignedBusFromAccount();

        IntentFilter filter = new IntentFilter(BusLocationService.ACTION_DRIVER_LOCATION);
        ContextCompat.registerReceiver(this, locationReceiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED);
    }

    private void syncAssignedBusFromAccount() {
        if (driverEmail == null || driverEmail.isEmpty()) return;
        RetrofitClient.getApi(this).getUserByEmail(driverEmail).enqueue(new Callback<UserDto>() {
            @Override
            public void onResponse(Call<UserDto> call, Response<UserDto> response) {
                if (response.isSuccessful() && response.body() != null) {
                    UserDto u = response.body();
                    if (u.getAssignedBusNumber() != null && !u.getAssignedBusNumber().isEmpty()) {
                        busNumber = u.getAssignedBusNumber();
                        if (tvBusNo != null) tvBusNo.setText(busNumber);
                        getSharedPreferences("Users", MODE_PRIVATE)
                                .edit()
                                .putString("AssignedBus", busNumber)
                                .apply();
                    }
                    if (u.getFullName() != null && !u.getFullName().isEmpty()) {
                        if (tvDriverName != null) tvDriverName.setText("Hi, " + u.getFullName());
                        if (tvCardName != null) tvCardName.setText(u.getFullName());
                    }
                }
            }

            @Override
            public void onFailure(Call<UserDto> call, Throwable t) {}
        });
    }

    @Override
    protected void onPause() {
        try {
            unregisterReceiver(locationReceiver);
        } catch (IllegalArgumentException ignored) {}
        super.onPause();
    }

    private void updateShareButtonUi() {
        if (btnStart == null) return;
        if (isSharing) {
            btnStart.setText("Stop Sharing");
            btnStart.setBackgroundColor(Color.parseColor("#E53935"));
            if (tvGpsStatus != null && "Standby".equals(tvGpsStatus.getText().toString())) {
                tvGpsStatus.setText("LIVE • Broadcasting");
            }
        } else {
            btnStart.setText("Share Location");
            btnStart.setBackgroundColor(Color.parseColor("#2DD17F"));
            if (tvGpsStatus != null) tvGpsStatus.setText("Standby");
            if (tvSpeed != null) tvSpeed.setText("0.0 km/h");
        }
    }

    private void startTripAndSharing() {
        if (!hasLocationPermission()) {
            checkAndRequestPermissions();
            return;
        }

        TripRequest request = new TripRequest(busNumber, driverEmail);
        RetrofitClient.getApi(this).startTrip(request).enqueue(new Callback<TripResponse>() {
            @Override
            public void onResponse(Call<TripResponse> call, Response<TripResponse> response) {}

            @Override
            public void onFailure(Call<TripResponse> call, Throwable t) {}
        });

        Intent serviceIntent = new Intent(this, BusLocationService.class);
        serviceIntent.putExtra("busNumber", busNumber);
        serviceIntent.putExtra("driverEmail", driverEmail);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(serviceIntent);
        } else {
            startService(serviceIntent);
        }

        isSharing = true;
        updateShareButtonUi();
        Toast.makeText(this, "Live GPS Sharing Started for Bus " + busNumber, Toast.LENGTH_SHORT).show();
    }

    private void stopTripAndSharing() {
        TripRequest request = new TripRequest(busNumber, driverEmail);
        RetrofitClient.getApi(this).endTrip(request).enqueue(new Callback<TripResponse>() {
            @Override
            public void onResponse(Call<TripResponse> call, Response<TripResponse> response) {}

            @Override
            public void onFailure(Call<TripResponse> call, Throwable t) {}
        });

        Intent serviceIntent = new Intent(this, BusLocationService.class);
        serviceIntent.setAction("STOP");
        startService(serviceIntent);

        isSharing = false;
        updateShareButtonUi();
        Toast.makeText(this, "Location Sharing Stopped", Toast.LENGTH_SHORT).show();
    }

    private boolean hasLocationPermission() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                || ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED;
    }

    private void checkAndRequestPermissions() {
        String[] perms;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            perms = new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION,
                    Manifest.permission.POST_NOTIFICATIONS
            };
        } else {
            perms = new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
            };
        }

        boolean needReq = false;
        for (String p : perms) {
            if (ContextCompat.checkSelfPermission(this, p) != PackageManager.PERMISSION_GRANTED) {
                needReq = true;
                break;
            }
        }
        if (needReq) {
            ActivityCompat.requestPermissions(this, perms, PERMISSION_REQ_CODE);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQ_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Location permission granted", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Location permission required to broadcast bus GPS", Toast.LENGTH_LONG).show();
            }
        }
    }
}
