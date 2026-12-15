package com.example.busloc8;

import android.Manifest;
import android.animation.ValueAnimator;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.animation.LinearInterpolator;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.example.busloc8.dto.BusLocationDto;
import com.example.busloc8.dto.BusStopDto;
import com.example.busloc8.retrofit.RetrofitClient;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptor;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.LatLngBounds;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.maps.model.Polyline;
import com.google.android.gms.maps.model.PolylineOptions;
import com.google.maps.android.PolyUtil;
import com.google.maps.android.SphericalUtil;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class GoogleMaps extends AppCompatActivity implements OnMapReadyCallback {

    private static final long POLL_INTERVAL_MS = 2000L;
    private static final double ROUTE_REFRESH_DISTANCE_METERS = 80.0;

    private GoogleMap mMap;
    private Marker busMarker;
    private Polyline currentRoutePolyline;
    private ValueAnimator markerAnimator;

    private final LatLng destination = new LatLng(17.438035, 78.716159); // ACE Engineering College
    private LatLng fallbackStartLocation;
    private LatLng lastBusLatLng;
    private LatLng lastRoutedBusLatLng;

    private String busNumber = "08";
    private String numberPlate = "";
    private String startPointName = "Live Location";
    private String mapsApiKey = "";

    private TextView tvBusNumber, tvArrivingTime, tvDistance, tvSpeed, tvSourceDest;
    private TextView tvLiveBadge, tvMapPlate, tvDriverStatus;

    private final Handler liveUpdateHandler = new Handler(Looper.getMainLooper());
    private Runnable liveUpdateRunnable;
    private boolean isMapReady = false;
    private boolean followBus = true;
    private boolean hasFittedInitialRoute = false;
    private boolean isFetchingRoute = false;

    private final OkHttpClient routeHttpClient = new OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .build();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_google_maps);

        readMapsApiKey();

        Intent intent = getIntent();
        if (intent != null) {
            if (intent.hasExtra("BusNumber") && intent.getStringExtra("BusNumber") != null) {
                busNumber = intent.getStringExtra("BusNumber");
            }
            if (intent.hasExtra("NumberPlate") && intent.getStringExtra("NumberPlate") != null) {
                numberPlate = intent.getStringExtra("NumberPlate");
            }
            if (intent.hasExtra("Start") && intent.getStringExtra("Start") != null) {
                startPointName = intent.getStringExtra("Start");
            }

            try {
                String stLat = intent.getStringExtra("stLat");
                String stLon = intent.getStringExtra("stLon");
                if (stLat != null && stLon != null) {
                    fallbackStartLocation = new LatLng(Double.parseDouble(stLat), Double.parseDouble(stLon));
                }
            } catch (Exception ignored) {}
        }

        if (fallbackStartLocation == null) {
            fallbackStartLocation = new LatLng(17.402664, 78.555445);
        }

        tvBusNumber = findViewById(R.id.busNumber);
        tvArrivingTime = findViewById(R.id.ArrivingTime);
        tvDistance = findViewById(R.id.distance);
        tvSpeed = findViewById(R.id.atLoc);
        tvSourceDest = findViewById(R.id.CollegeName);
        tvLiveBadge = findViewById(R.id.tvLiveBadge);
        tvMapPlate = findViewById(R.id.tvMapPlate);
        tvDriverStatus = findViewById(R.id.tvMapDriverStatus);

        if (tvBusNumber != null) tvBusNumber.setText("Bus " + busNumber);
        if (tvSourceDest != null) tvSourceDest.setText("Bus " + busNumber + " → ACE College");
        if (tvMapPlate != null) {
            tvMapPlate.setText(!numberPlate.isEmpty() ? numberPlate : "Bus " + busNumber);
        }

        ImageButton closeBtn = findViewById(R.id.btnInfo);
        if (closeBtn != null) {
            closeBtn.setOnClickListener(v -> finish());
        }

        ImageButton centerBtn = findViewById(R.id.btnCenterBus);
        if (centerBtn != null) {
            centerBtn.setOnClickListener(v -> {
                followBus = true;
                if (mMap != null && lastBusLatLng != null) {
                    mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(lastBusLatLng, 15.5f));
                } else {
                    Toast.makeText(this, "Waiting for live bus GPS...", Toast.LENGTH_SHORT).show();
                }
            });
        }

        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.map);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }

        setupLiveLocationPolling();
    }

    private void readMapsApiKey() {
        try {
            ApplicationInfo ai = getPackageManager().getApplicationInfo(getPackageName(), PackageManager.GET_META_DATA);
            if (ai.metaData != null) {
                String key = ai.metaData.getString("com.google.android.geo.API_KEY");
                if (key != null) mapsApiKey = key;
            }
        } catch (Exception ignored) {}
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        mMap = googleMap;
        isMapReady = true;

        mMap.getUiSettings().setZoomControlsEnabled(true);
        mMap.getUiSettings().setCompassEnabled(true);

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                || ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            mMap.setMyLocationEnabled(true);
        }

        mMap.setOnCameraMoveStartedListener(reason -> {
            if (reason == GoogleMap.OnCameraMoveStartedListener.REASON_GESTURE) {
                followBus = false;
            }
        });

        // Destination Marker (ACE Engineering College)
        mMap.addMarker(new MarkerOptions()
                .position(destination)
                .title("ACE Engineering College")
                .snippet("Destination")
                .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_RED)));

        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(fallbackStartLocation, 12f));

        fetchBusStops();
        fetchLiveBusLocation();
    }

    private void fetchBusStops() {
        RetrofitClient.getApi(this).getStopsByBus(busNumber).enqueue(new Callback<List<BusStopDto>>() {
            @Override
            public void onResponse(Call<List<BusStopDto>> call, Response<List<BusStopDto>> response) {
                if (!isMapReady || mMap == null || !response.isSuccessful() || response.body() == null) return;
                for (BusStopDto stop : response.body()) {
                    if (stop.getLatitude() != null && stop.getLongitude() != null) {
                        mMap.addMarker(new MarkerOptions()
                                .position(new LatLng(stop.getLatitude(), stop.getLongitude()))
                                .title(stop.getStopName())
                                .snippet("Stop #" + (stop.getStopOrder() != null ? stop.getStopOrder() : ""))
                                .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_ORANGE)));
                    }
                }
            }

            @Override
            public void onFailure(Call<List<BusStopDto>> call, Throwable t) {}
        });
    }

    private void setupLiveLocationPolling() {
        liveUpdateRunnable = new Runnable() {
            @Override
            public void run() {
                fetchLiveBusLocation();
                liveUpdateHandler.postDelayed(this, POLL_INTERVAL_MS);
            }
        };
    }

    private void fetchLiveBusLocation() {
        RetrofitClient.getApi(this).getBusLocation(busNumber).enqueue(new Callback<BusLocationDto>() {
            @Override
            public void onResponse(Call<BusLocationDto> call, Response<BusLocationDto> response) {
                if (response.isSuccessful() && response.body() != null) {
                    updateBusOnMap(response.body());
                } else if (tvLiveBadge != null) {
                    tvLiveBadge.setText("● Waiting for driver GPS");
                    tvLiveBadge.setTextColor(Color.parseColor("#B45309"));
                }
            }

            @Override
            public void onFailure(Call<BusLocationDto> call, Throwable t) {
                if (tvLiveBadge != null) {
                    tvLiveBadge.setText("● Reconnecting...");
                    tvLiveBadge.setTextColor(Color.parseColor("#B91C1C"));
                }
            }
        });
    }

    private void updateBusOnMap(BusLocationDto loc) {
        if (!isMapReady || mMap == null || loc.getLatitude() == null || loc.getLongitude() == null) {
            return;
        }

        LatLng newLatLng = new LatLng(loc.getLatitude(), loc.getLongitude());
        double speedKmh = loc.getSpeed() != null ? loc.getSpeed() : 0.0;
        float heading = loc.getHeading() != null ? loc.getHeading() : 0.0f;
        boolean tripActive = Boolean.TRUE.equals(loc.getIsTripActive());

        String snippet = String.format(Locale.US, "Speed: %.1f km/h • %s",
                speedKmh, tripActive ? "LIVE" : "Standby");

        if (busMarker == null) {
            busMarker = mMap.addMarker(new MarkerOptions()
                    .position(newLatLng)
                    .title("Bus " + loc.getBusNumber())
                    .snippet(snippet)
                    .anchor(0.5f, 0.5f)
                    .flat(true)
                    .rotation(heading)
                    .icon(getBusMarkerIcon()));
        } else {
            animateMarkerTo(busMarker, newLatLng);
            if (heading != 0.0f) {
                busMarker.setRotation(heading);
            }
            busMarker.setSnippet(snippet);
            if (followBus) {
                mMap.animateCamera(CameraUpdateFactory.newLatLng(newLatLng));
            }
        }

        lastBusLatLng = newLatLng;

        // Refresh route from live bus/driver location -> destination if first fix or moved > 80m
        if (lastRoutedBusLatLng == null
                || SphericalUtil.computeDistanceBetween(lastRoutedBusLatLng, newLatLng) > ROUTE_REFRESH_DISTANCE_METERS) {
            fetchRouteFromBusToDestination(newLatLng, speedKmh);
        }

        if (tvSpeed != null) {
            tvSpeed.setText(String.format(Locale.US, "%.1f km/h", speedKmh));
        }

        long ageSeconds = loc.getLastUpdated() != null
                ? Math.max(0, (System.currentTimeMillis() - loc.getLastUpdated()) / 1000)
                : 0;
        if (tvLiveBadge != null) {
            if (tripActive) {
                tvLiveBadge.setText("● LIVE • Updated " + ageSeconds + "s ago");
                tvLiveBadge.setTextColor(Color.parseColor("#15803D"));
            } else {
                tvLiveBadge.setText("● STANDBY • Last seen " + ageSeconds + "s ago");
                tvLiveBadge.setTextColor(Color.parseColor("#B45309"));
            }
        }
        if (tvDriverStatus != null) {
            String drv = (loc.getDriverName() != null && !loc.getDriverName().isEmpty())
                    ? loc.getDriverName() : "Driver";
            tvDriverStatus.setText(drv + (tripActive ? " • Broadcasting live GPS" : " • Trip not started"));
        }
    }

    private void fetchRouteFromBusToDestination(LatLng busOrigin, double liveSpeedKmh) {
        if (isFetchingRoute) return;
        isFetchingRoute = true;
        lastRoutedBusLatLng = busOrigin;

        new Thread(() -> {
            RouteResult result = fetchGoogleDirectionsRoute(busOrigin, destination);
            if (result == null) {
                result = fetchOsrmRoute(busOrigin, destination);
            }
            if (result == null) {
                double straightKm = SphericalUtil.computeDistanceBetween(busOrigin, destination) / 1000.0;
                double effSpeed = liveSpeedKmh > 5.0 ? liveSpeedKmh : 30.0;
                int etaMin = Math.max(1, (int) Math.round((straightKm / effSpeed) * 60.0));
                result = new RouteResult(Arrays.asList(busOrigin, destination), straightKm, etaMin);
            }

            final RouteResult finalResult = result;
            runOnUiThread(() -> {
                isFetchingRoute = false;
                if (!isMapReady || mMap == null || isFinishing() || isDestroyed()) return;

                if (currentRoutePolyline != null) {
                    currentRoutePolyline.remove();
                }

                currentRoutePolyline = mMap.addPolyline(new PolylineOptions()
                        .addAll(finalResult.points)
                        .width(12f)
                        .color(Color.parseColor("#4285F4"))
                        .geodesic(true));

                if (!hasFittedInitialRoute) {
                    hasFittedInitialRoute = true;
                    try {
                        LatLngBounds.Builder builder = new LatLngBounds.Builder();
                        for (LatLng p : finalResult.points) {
                            builder.include(p);
                        }
                        builder.include(busOrigin);
                        builder.include(destination);
                        mMap.animateCamera(CameraUpdateFactory.newLatLngBounds(builder.build(), 120));
                    } catch (Exception e) {
                        mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(busOrigin, 14f));
                    }
                }

                if (tvDistance != null) {
                    tvDistance.setText(String.format(Locale.US, "%.1f km", finalResult.distanceKm));
                }
                if (tvArrivingTime != null) {
                    tvArrivingTime.setText(finalResult.etaMinutes + " min");
                }
            });
        }).start();
    }

    private RouteResult fetchGoogleDirectionsRoute(LatLng origin, LatLng dest) {
        if (mapsApiKey == null || mapsApiKey.isEmpty()) return null;
        String url = String.format(Locale.US,
                "https://maps.googleapis.com/maps/api/directions/json?origin=%.6f,%.6f&destination=%.6f,%.6f&mode=driving&key=%s",
                origin.latitude, origin.longitude, dest.latitude, dest.longitude, mapsApiKey);
        try (okhttp3.Response res = routeHttpClient.newCall(new Request.Builder().url(url).build()).execute()) {
            if (!res.isSuccessful() || res.body() == null) return null;
            JSONObject json = new JSONObject(res.body().string());
            if (!"OK".equals(json.optString("status"))) return null;

            JSONArray routes = json.getJSONArray("routes");
            if (routes.length() == 0) return null;
            JSONObject route = routes.getJSONObject(0);
            String encoded = route.getJSONObject("overview_polyline").getString("points");
            List<LatLng> path = PolyUtil.decode(encoded);

            JSONObject leg = route.getJSONArray("legs").getJSONObject(0);
            double distKm = leg.getJSONObject("distance").getDouble("value") / 1000.0;
            int etaMin = Math.max(1, (int) Math.round(leg.getJSONObject("duration").getDouble("value") / 60.0));
            return new RouteResult(path, distKm, etaMin);
        } catch (Exception ignored) {
            return null;
        }
    }

    private RouteResult fetchOsrmRoute(LatLng origin, LatLng dest) {
        String url = String.format(Locale.US,
                "https://router.project-osrm.org/route/v1/driving/%.6f,%.6f;%.6f,%.6f?overview=full&geometries=polyline",
                origin.longitude, origin.latitude, dest.longitude, dest.latitude);
        try (okhttp3.Response res = routeHttpClient.newCall(new Request.Builder().url(url).build()).execute()) {
            if (!res.isSuccessful() || res.body() == null) return null;
            JSONObject json = new JSONObject(res.body().string());
            if (!"Ok".equals(json.optString("code"))) return null;

            JSONArray routes = json.getJSONArray("routes");
            if (routes.length() == 0) return null;
            JSONObject route = routes.getJSONObject(0);
            String encoded = route.getString("geometry");
            List<LatLng> path = PolyUtil.decode(encoded);
            double distKm = route.getDouble("distance") / 1000.0;
            int etaMin = Math.max(1, (int) Math.round(route.getDouble("duration") / 60.0));
            return new RouteResult(path, distKm, etaMin);
        } catch (IOException | org.json.JSONException ignored) {
            return null;
        }
    }

    private static class RouteResult {
        final List<LatLng> points;
        final double distanceKm;
        final int etaMinutes;

        RouteResult(List<LatLng> points, double distanceKm, int etaMinutes) {
            this.points = points;
            this.distanceKm = distanceKm;
            this.etaMinutes = etaMinutes;
        }
    }

    private void animateMarkerTo(Marker marker, LatLng finalPosition) {
        LatLng startPosition = marker.getPosition();
        if (startPosition.equals(finalPosition)) return;

        if (markerAnimator != null && markerAnimator.isRunning()) {
            markerAnimator.cancel();
        }

        markerAnimator = ValueAnimator.ofFloat(0f, 1f);
        markerAnimator.setDuration(900);
        markerAnimator.setInterpolator(new LinearInterpolator());
        markerAnimator.addUpdateListener(animation -> {
            float fraction = animation.getAnimatedFraction();
            double lat = startPosition.latitude + (finalPosition.latitude - startPosition.latitude) * fraction;
            double lng = startPosition.longitude + (finalPosition.longitude - startPosition.longitude) * fraction;
            marker.setPosition(new LatLng(lat, lng));
        });
        markerAnimator.start();
    }

    private BitmapDescriptor getBusMarkerIcon() {
        try {
            Bitmap original = BitmapFactory.decodeResource(getResources(), R.drawable.bus_marker);
            if (original != null) {
                Bitmap scaled = Bitmap.createScaledBitmap(original, 110, 110, false);
                return BitmapDescriptorFactory.fromBitmap(scaled);
            }
        } catch (Exception ignored) {}
        return BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_GREEN);
    }

    @Override
    protected void onResume() {
        super.onResume();
        liveUpdateHandler.post(liveUpdateRunnable);
    }

    @Override
    protected void onPause() {
        liveUpdateHandler.removeCallbacks(liveUpdateRunnable);
        if (markerAnimator != null) markerAnimator.cancel();
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        liveUpdateHandler.removeCallbacks(liveUpdateRunnable);
        if (markerAnimator != null) markerAnimator.cancel();
        super.onDestroy();
    }
}
