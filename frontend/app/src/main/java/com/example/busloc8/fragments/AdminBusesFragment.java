package com.example.busloc8.fragments;

import android.app.AlertDialog;
import android.location.Address;
import android.location.Geocoder;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.busloc8.R;
import com.example.busloc8.adapter.BusAdapter;
import com.example.busloc8.dto.Bus;
import com.example.busloc8.dto.BusStopDto;
import com.example.busloc8.dto.UserDto;
import com.example.busloc8.retrofit.RetrofitClient;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import org.json.JSONArray;
import org.json.JSONObject;

import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AdminBusesFragment extends Fragment {

    private RecyclerView recyclerView;
    private TextView tvEmptyState;
    private BusAdapter adapter;
    private final List<Bus> busList = new ArrayList<>();

    private final OkHttpClient geocodeClient = new OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .build();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_admin_list, container, false);

        TextView title = view.findViewById(R.id.tvAdminTitle);
        TextView subtitle = view.findViewById(R.id.tvAdminSubtitle);
        tvEmptyState = view.findViewById(R.id.tvEmptyState);
        recyclerView = view.findViewById(R.id.adminRecyclerView);
        FloatingActionButton fab = view.findViewById(R.id.fabAdminAction);

        title.setText("Fleet Buses");
        subtitle.setText("Tap a bus to track live route, or + to add a bus");

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new BusAdapter(busList);
        recyclerView.setAdapter(adapter);

        fab.setOnClickListener(v -> fetchDriversAndShowAddBusDialog());

        loadBuses();
        return view;
    }

    private void loadBuses() {
        RetrofitClient.getApi(getContext()).getAllBuses().enqueue(new Callback<List<Bus>>() {
            @Override
            public void onResponse(Call<List<Bus>> call, Response<List<Bus>> response) {
                if (!isAdded()) return;
                if (response.isSuccessful() && response.body() != null) {
                    busList.clear();
                    busList.addAll(response.body());
                    adapter.notifyDataSetChanged();
                    tvEmptyState.setVisibility(busList.isEmpty() ? View.VISIBLE : View.GONE);
                } else {
                    Toast.makeText(getContext(), "Failed to load buses: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Bus>> call, Throwable t) {
                if (!isAdded()) return;
                Toast.makeText(getContext(), "Connection Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void fetchDriversAndShowAddBusDialog() {
        if (getContext() == null) return;
        RetrofitClient.getApi(getContext()).getUsers(2).enqueue(new Callback<List<UserDto>>() {
            @Override
            public void onResponse(Call<List<UserDto>> call, Response<List<UserDto>> response) {
                if (!isAdded()) return;
                if (response.isSuccessful() && response.body() != null) {
                    List<UserDto> drivers = response.body();
                    if (drivers.isEmpty()) {
                        Toast.makeText(getContext(), "No existing drivers found. Please add a driver in the Drivers tab first.", Toast.LENGTH_LONG).show();
                        return;
                    }
                    showAddBusDialog(drivers);
                } else {
                    Toast.makeText(getContext(), "Failed to load drivers: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<UserDto>> call, Throwable t) {
                if (!isAdded()) return;
                Toast.makeText(getContext(), "Connection Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showAddBusDialog(List<UserDto> drivers) {
        if (getContext() == null) return;
        View dialogView = LayoutInflater.from(getContext()).inflate(R.layout.dialog_add_bus, null);

        EditText etBusNumber = dialogView.findViewById(R.id.etBusNumber);
        EditText etNumberPlate = dialogView.findViewById(R.id.etNumberPlate);
        Spinner spDriver = dialogView.findViewById(R.id.spDriver);
        EditText etSource = dialogView.findViewById(R.id.etSource);
        EditText etDestination = dialogView.findViewById(R.id.etDestination);
        EditText etBoardingTime = dialogView.findViewById(R.id.etBoardingTime);
        EditText etArrivalTime = dialogView.findViewById(R.id.etArrivalTime);
        EditText etStops = dialogView.findViewById(R.id.etStops);

        EditText etStopSearch = dialogView.findViewById(R.id.etStopSearch);
        Button btnSearchStop = dialogView.findViewById(R.id.btnSearchStop);
        TextView tvAddedStopsHeader = dialogView.findViewById(R.id.tvAddedStopsHeader);
        LinearLayout llAddedStopsContainer = dialogView.findViewById(R.id.llAddedStopsContainer);

        List<BusStopDto> addedStops = new ArrayList<>();

        List<String> driverLabels = new ArrayList<>();
        for (UserDto d : drivers) {
            String name = (d.getFullName() != null && !d.getFullName().isEmpty()) ? d.getFullName() : d.getEmail();
            driverLabels.add(name + " (" + d.getEmail() + ")");
        }
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                getContext(), android.R.layout.simple_spinner_item, driverLabels);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spDriver.setAdapter(spinnerAdapter);

        Runnable refreshStopsUi = new Runnable() {
            @Override
            public void run() {
                if (getContext() == null) return;
                llAddedStopsContainer.removeAllViews();
                tvAddedStopsHeader.setText("Added Stops (" + addedStops.size() + ")");
                etStops.setText(String.valueOf(addedStops.size()));

                for (int i = 0; i < addedStops.size(); i++) {
                    final int idx = i;
                    BusStopDto s = addedStops.get(i);
                    s.setStopOrder(i + 1);

                    LinearLayout row = new LinearLayout(getContext());
                    row.setOrientation(LinearLayout.HORIZONTAL);
                    row.setPadding(8, 6, 8, 6);

                    TextView tv = new TextView(getContext());
                    tv.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
                    tv.setText(String.format(Locale.US, "%d. %s (%.4f, %.4f)",
                            i + 1, s.getStopName(), s.getLatitude(), s.getLongitude()));
                    tv.setTextSize(12f);

                    TextView btnRemove = new TextView(getContext());
                    btnRemove.setText("  ✕  ");
                    btnRemove.setTextColor(0xFFE53935);
                    btnRemove.setTextSize(14f);
                    btnRemove.setOnClickListener(v -> {
                        addedStops.remove(idx);
                        this.run();
                    });

                    row.addView(tv);
                    row.addView(btnRemove);
                    llAddedStopsContainer.addView(row);
                }

                if (!addedStops.isEmpty() && etSource.getText().toString().trim().isEmpty()) {
                    etSource.setText(addedStops.get(0).getStopName());
                }
            }
        };

        btnSearchStop.setOnClickListener(v -> {
            String query = etStopSearch.getText().toString().trim();
            if (query.isEmpty()) {
                Toast.makeText(getContext(), "Enter a stop location to search", Toast.LENGTH_SHORT).show();
                return;
            }
            btnSearchStop.setEnabled(false);
            btnSearchStop.setText("...");
            searchStopLocations(query, results -> {
                btnSearchStop.setEnabled(true);
                btnSearchStop.setText("Search");
                if (getContext() == null) return;
                if (results.isEmpty()) {
                    Toast.makeText(getContext(), "No matching locations found", Toast.LENGTH_SHORT).show();
                    return;
                }
                showStopPickerDialog(query, results, picked -> {
                    addedStops.add(picked);
                    etStopSearch.setText("");
                    refreshStopsUi.run();
                });
            });
        });

        new AlertDialog.Builder(getContext())
                .setTitle("Add New Bus")
                .setView(dialogView)
                .setPositiveButton("Save", (dialog, which) -> {
                    String busNo = etBusNumber.getText().toString().trim();
                    String plate = etNumberPlate.getText().toString().trim();
                    String source = etSource.getText().toString().trim();
                    String dest = etDestination.getText().toString().trim();
                    String boarding = etBoardingTime.getText().toString().trim();
                    String arrival = etArrivalTime.getText().toString().trim();
                    String stopsStr = etStops.getText().toString().trim();

                    if (busNo.isEmpty() || source.isEmpty()) {
                        Toast.makeText(getContext(), "Bus number and source are required", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    int selectedIndex = spDriver.getSelectedItemPosition();
                    UserDto selectedDriver = drivers.get(Math.max(0, selectedIndex));
                    String driverName = (selectedDriver.getFullName() != null && !selectedDriver.getFullName().isEmpty())
                            ? selectedDriver.getFullName() : selectedDriver.getEmail();

                    int stops = addedStops.size();
                    try {
                        if (!stopsStr.isEmpty()) stops = Integer.parseInt(stopsStr);
                    } catch (NumberFormatException ignored) {}

                    Bus newBus = new Bus();
                    newBus.setBusNumber(busNo);
                    newBus.setNumberPlate(plate.isEmpty() ? "TS00AA0000" : plate);
                    newBus.setDriverName(driverName);
                    newBus.setSource(source);
                    newBus.setDestination(dest.isEmpty() ? "Ace Engineering College" : dest);
                    newBus.setRoute(source + " - " + newBus.getDestination());
                    newBus.setBoardingTime(boarding.isEmpty() ? "7:45 AM" : boarding);
                    newBus.setArrivalTime(arrival.isEmpty() ? "9:15 AM" : arrival);
                    newBus.setStops(stops);
                    if (!addedStops.isEmpty()) {
                        newBus.setStartLatitude(addedStops.get(0).getLatitude());
                        newBus.setStartLongitude(addedStops.get(0).getLongitude());
                    } else {
                        newBus.setStartLatitude(17.402664);
                        newBus.setStartLongitude(78.555445);
                    }

                    RetrofitClient.getApi(getContext()).createBus(newBus).enqueue(new Callback<Bus>() {
                        @Override
                        public void onResponse(Call<Bus> call, Response<Bus> response) {
                            if (!isAdded()) return;
                            if (response.isSuccessful()) {
                                assignBusToDriver(selectedDriver, busNo);
                                if (!addedStops.isEmpty()) {
                                    saveStopsForBus(busNo, addedStops);
                                }
                                Toast.makeText(getContext(), "Bus " + busNo + " assigned to " + driverName, Toast.LENGTH_SHORT).show();
                                loadBuses();
                            } else {
                                Toast.makeText(getContext(), "Could not add bus: " + response.code(), Toast.LENGTH_SHORT).show();
                            }
                        }

                        @Override
                        public void onFailure(Call<Bus> call, Throwable t) {
                            if (!isAdded()) return;
                            Toast.makeText(getContext(), "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private interface StopSearchCallback {
        void onResults(List<BusStopDto> results);
    }

    private interface StopPickCallback {
        void onPicked(BusStopDto stop);
    }

    private void searchStopLocations(String query, StopSearchCallback callback) {
        new Thread(() -> {
            List<BusStopDto> results = new ArrayList<>();
            try {
                String encoded = URLEncoder.encode(query, "UTF-8");
                String url = "https://nominatim.openstreetmap.org/search?q=" + encoded + "&format=json&limit=5";
                Request request = new Request.Builder()
                        .url(url)
                        .header("User-Agent", "BusLoc8-Android/1.0")
                        .build();
                try (okhttp3.Response res = geocodeClient.newCall(request).execute()) {
                    if (res.isSuccessful() && res.body() != null) {
                        JSONArray arr = new JSONArray(res.body().string());
                        for (int i = 0; i < arr.length(); i++) {
                            JSONObject obj = arr.getJSONObject(i);
                            String displayName = obj.optString("display_name", query);
                            double lat = Double.parseDouble(obj.getString("lat"));
                            double lon = Double.parseDouble(obj.getString("lon"));
                            results.add(new BusStopDto(displayName, lat, lon, 0));
                        }
                    }
                }
            } catch (Exception ignored) {}

            // Fallback to Android Geocoder if Nominatim returned nothing
            if (results.isEmpty() && getContext() != null && Geocoder.isPresent()) {
                try {
                    Geocoder geocoder = new Geocoder(getContext(), Locale.getDefault());
                    List<Address> addresses = geocoder.getFromLocationName(query, 5);
                    if (addresses != null) {
                        for (Address addr : addresses) {
                            String label = addr.getAddressLine(0) != null ? addr.getAddressLine(0) : query;
                            results.add(new BusStopDto(label, addr.getLatitude(), addr.getLongitude(), 0));
                        }
                    }
                } catch (Exception ignored) {}
            }

            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> callback.onResults(results));
            }
        }).start();
    }

    private void showStopPickerDialog(String originalQuery, List<BusStopDto> results, StopPickCallback callback) {
        if (getContext() == null) return;
        String[] labels = new String[results.size()];
        for (int i = 0; i < results.size(); i++) {
            BusStopDto s = results.get(i);
            labels[i] = String.format(Locale.US, "%s\n(%.5f, %.5f)",
                    s.getStopName(), s.getLatitude(), s.getLongitude());
        }

        new AlertDialog.Builder(getContext())
                .setTitle("Select Stop Location")
                .setItems(labels, (d, which) -> {
                    BusStopDto chosen = results.get(which);
                    // Use a clean short stop name (first segment before comma, or query)
                    String full = chosen.getStopName();
                    String shortName = (full != null && full.contains(","))
                            ? full.substring(0, full.indexOf(',')).trim()
                            : originalQuery;
                    chosen.setStopName(shortName.isEmpty() ? originalQuery : shortName);
                    callback.onPicked(chosen);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void saveStopsForBus(String busNumber, List<BusStopDto> stops) {
        if (getContext() == null) return;
        RetrofitClient.getApi(getContext()).saveStopsForBus(busNumber, stops).enqueue(new Callback<List<BusStopDto>>() {
            @Override
            public void onResponse(Call<List<BusStopDto>> call, Response<List<BusStopDto>> response) {}

            @Override
            public void onFailure(Call<List<BusStopDto>> call, Throwable t) {}
        });
    }

    private void assignBusToDriver(UserDto driver, String busNumber) {
        if (driver.getId() == null || getContext() == null) return;
        UserDto update = new UserDto();
        update.setAssignedBusNumber(busNumber);
        RetrofitClient.getApi(getContext()).updateUser(driver.getId(), update).enqueue(new Callback<UserDto>() {
            @Override
            public void onResponse(Call<UserDto> call, Response<UserDto> response) {}

            @Override
            public void onFailure(Call<UserDto> call, Throwable t) {}
        });
    }
}
