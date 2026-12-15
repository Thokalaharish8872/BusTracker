package com.example.busloc8.service;

import android.Manifest;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Build;
import android.os.IBinder;
import android.os.Looper;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;

import com.example.busloc8.R;
import com.example.busloc8.dto.BusLocationDto;
import com.example.busloc8.dto.LocationUpdateRequest;
import com.example.busloc8.retrofit.RetrofitClient;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class BusLocationService extends Service {

    private static final String TAG = "BusLocationService";
    private static final String CHANNEL_ID = "BUS_LOCATION_TRACKING";
    private static final int NOTIFICATION_ID = 2001;

    public static final String ACTION_DRIVER_LOCATION = "com.example.busloc8.DRIVER_LOCATION_UPDATE";
    public static volatile boolean isRunning = false;

    private FusedLocationProviderClient fusedLocationClient;
    private LocationCallback locationCallback;
    private String busNumber = "08";
    private String driverEmail = "driver@ace.edu";

    @Override
    public void onCreate() {
        super.onCreate();
        createNotificationChannel();
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null) {
            if (intent.hasExtra("busNumber")) {
                busNumber = intent.getStringExtra("busNumber");
            }
            if (intent.hasExtra("driverEmail")) {
                driverEmail = intent.getStringExtra("driverEmail");
            }
            if ("STOP".equals(intent.getAction())) {
                isRunning = false;
                stopLocationUpdates();
                stopForeground(true);
                stopSelf();
                return START_NOT_STICKY;
            }
        }

        isRunning = true;
        Notification notification = buildNotification("Transmitting live GPS for Bus " + busNumber);
        startForeground(NOTIFICATION_ID, notification);

        startLocationUpdates();
        return START_STICKY;
    }

    private void startLocationUpdates() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED
                && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            Log.w(TAG, "Location permission missing in service");
            return;
        }

        // Send last known location immediately so students see the bus right away
        fusedLocationClient.getLastLocation().addOnSuccessListener(location -> {
            if (location != null) {
                sendLocationToBackend(location);
            }
        });

        LocationRequest locationRequest = new LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 2500)
                .setMinUpdateIntervalMillis(1500)
                .build();

        if (locationCallback != null) {
            fusedLocationClient.removeLocationUpdates(locationCallback);
        }

        locationCallback = new LocationCallback() {
            @Override
            public void onLocationResult(@NonNull LocationResult locationResult) {
                Location location = locationResult.getLastLocation();
                if (location != null) {
                    sendLocationToBackend(location);
                }
            }
        };

        fusedLocationClient.requestLocationUpdates(locationRequest, locationCallback, Looper.getMainLooper());
        Log.d(TAG, "Location updates requested for Bus: " + busNumber);
    }

    private void sendLocationToBackend(Location location) {
        double speedKmh = location.hasSpeed() ? (location.getSpeed() * 3.6) : 0.0;
        float bearing = location.hasBearing() ? location.getBearing() : 0.0f;

        LocationUpdateRequest request = new LocationUpdateRequest(
                busNumber,
                driverEmail,
                location.getLatitude(),
                location.getLongitude(),
                speedKmh,
                bearing,
                System.currentTimeMillis()
        );

        // Broadcast locally to DriverMainPage UI
        Intent uiIntent = new Intent(ACTION_DRIVER_LOCATION);
        uiIntent.setPackage(getPackageName());
        uiIntent.putExtra("lat", location.getLatitude());
        uiIntent.putExtra("lon", location.getLongitude());
        uiIntent.putExtra("speed", speedKmh);
        sendBroadcast(uiIntent);

        RetrofitClient.getApi(this).updateLocation(request).enqueue(new Callback<BusLocationDto>() {
            @Override
            public void onResponse(Call<BusLocationDto> call, Response<BusLocationDto> response) {
                if (response.isSuccessful()) {
                    Log.d(TAG, "GPS transmitted: " + location.getLatitude() + ", " + location.getLongitude());
                } else {
                    Log.w(TAG, "Backend returned error on location update: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<BusLocationDto> call, Throwable t) {
                Log.e(TAG, "Failed to send GPS update: " + t.getMessage());
            }
        });
    }

    private void stopLocationUpdates() {
        if (fusedLocationClient != null && locationCallback != null) {
            fusedLocationClient.removeLocationUpdates(locationCallback);
        }
    }

    private Notification buildNotification(String text) {
        return new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle("Bus Loc8 Driver Tracking")
                .setContentText(text)
                .setSmallIcon(R.drawable.bus_cartoon)
                .setOngoing(true)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .build();
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Bus Tracking Service",
                    NotificationManager.IMPORTANCE_LOW
            );
            channel.setDescription("Shows active status of driver GPS broadcasting");
            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }

    @Override
    public void onDestroy() {
        isRunning = false;
        stopLocationUpdates();
        super.onDestroy();
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
