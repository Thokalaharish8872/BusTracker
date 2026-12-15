package com.example.busloc8.fragments;

import static android.content.Context.MODE_PRIVATE;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.busloc8.GoogleMaps;
import com.example.busloc8.R;
import com.example.busloc8.adapter.BusAdapter;
import com.example.busloc8.dto.Bus;
import com.example.busloc8.retrofit.RetrofitClient;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HomeFragment extends Fragment {

    private RecyclerView recyclerView;
    private BusAdapter adapter;
    private final List<Bus> allBuses = new ArrayList<>();
    private final List<Bus> filteredBuses = new ArrayList<>();

    private TextView tvBusCountPill;
    private TextView tvHomeEmptyBuses;
    private EditText etSearch;
    private String assignedBusNumber = "08";

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.ui_for_home_fragment, container, false);

        ImageView profile = v.findViewById(R.id.profile);
        View btnNotify = v.findViewById(R.id.btnHomeNotify);
        View btnTrackMyBus = v.findViewById(R.id.btnTrackMyBus);
        View btnSearchRoutes = v.findViewById(R.id.btnSearchRoutes);
        ImageView btnRefresh = v.findViewById(R.id.btnRefreshBuses);

        TextView tvGreeting = v.findViewById(R.id.tvGreeting);
        TextView tvStudentNameHeader = v.findViewById(R.id.tvStudentNameHeader);
        TextView tvPassName = v.findViewById(R.id.textView5);
        TextView tvPassEmail = v.findViewById(R.id.textView6);
        TextView tvPassBusNumber = v.findViewById(R.id.tvPassBusNumber);

        tvBusCountPill = v.findViewById(R.id.tvBusCountPill);
        tvHomeEmptyBuses = v.findViewById(R.id.tvHomeEmptyBuses);
        etSearch = v.findViewById(R.id.etHomeBusSearch);

        if (getContext() != null) {
            SharedPreferences sp = getContext().getSharedPreferences("Users", MODE_PRIVATE);
            String fullName = sp.getString("fullName", "");
            String email = sp.getString("email", sp.getString("userName", "student@ace.edu"));
            assignedBusNumber = sp.getString("AssignedBus", "08");

            if (fullName == null || fullName.trim().isEmpty()) {
                fullName = (email != null && email.contains("@"))
                        ? email.substring(0, email.indexOf('@')) : "Student";
            }

            if (tvGreeting != null) tvGreeting.setText(getTimeGreeting());
            if (tvStudentNameHeader != null) tvStudentNameHeader.setText(fullName);
            if (tvPassName != null) tvPassName.setText(fullName);
            if (tvPassEmail != null) tvPassEmail.setText(email);
            if (tvPassBusNumber != null) tvPassBusNumber.setText("Bus " + assignedBusNumber);
        }

        recyclerView = v.findViewById(R.id.busRecycler);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new BusAdapter(filteredBuses);
        recyclerView.setAdapter(adapter);

        if (etSearch != null) {
            etSearch.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    filterBuses(s != null ? s.toString() : "");
                }

                @Override
                public void afterTextChanged(Editable s) {}
            });
        }

        if (btnRefresh != null) {
            btnRefresh.setOnClickListener(view -> loadBuses());
        }

        if (profile != null) {
            profile.setOnClickListener(view -> switchTab(R.id.More, new ProfileFragment()));
        }

        if (btnSearchRoutes != null) {
            btnSearchRoutes.setOnClickListener(view -> switchTab(R.id.Directions, new DirectionsFragment()));
        }

        if (btnTrackMyBus != null) {
            btnTrackMyBus.setOnClickListener(view -> openAssignedBusMap());
        }

        if (btnNotify != null) {
            btnNotify.setOnClickListener(view -> {
                if (getContext() == null) return;
                new AlertDialog.Builder(getContext())
                        .setTitle("Transport Updates")
                        .setMessage("Your assigned bus (Bus " + assignedBusNumber + ") is ready for tracking. "
                                + allBuses.size() + " college buses are currently listed.")
                        .setPositiveButton("Track Now", (d, w) -> openAssignedBusMap())
                        .setNegativeButton("Close", null)
                        .show();
            });
        }

        loadBuses();
        return v;
    }

    private String getTimeGreeting() {
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        if (hour < 12) return "Good Morning,";
        if (hour < 17) return "Good Afternoon,";
        return "Good Evening,";
    }

    private void switchTab(int menuId, Fragment fallbackFragment) {
        if (getActivity() == null) return;
        BottomNavigationView btmNav = getActivity().findViewById(R.id.BottomNavigationView);
        if (btmNav != null) {
            btmNav.setSelectedItemId(menuId);
        } else {
            getActivity().getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.FrameLayout, fallbackFragment)
                    .commit();
        }
    }

    private void openAssignedBusMap() {
        if (getContext() == null) return;
        Bus matched = null;
        for (Bus b : allBuses) {
            if (b.getBusNumber() != null && b.getBusNumber().equalsIgnoreCase(assignedBusNumber)) {
                matched = b;
                break;
            }
        }
        Intent intent = new Intent(getContext(), GoogleMaps.class);
        if (matched != null) {
            intent.putExtra("BusNumber", matched.getBusNumber());
            intent.putExtra("NumberPlate", matched.getNumberPlate());
            intent.putExtra("Start", matched.getSource());
            intent.putExtra("StartTime", matched.getBoardingTime());
            intent.putExtra("EndTime", matched.getArrivalTime());
            intent.putExtra("stops", String.valueOf(matched.getStops()));
            intent.putExtra("stLat", String.valueOf(matched.getStartLatitude()));
            intent.putExtra("stLon", String.valueOf(matched.getStartLongitude()));
            intent.putExtra("points", matched.getPolyline());
        } else {
            intent.putExtra("BusNumber", assignedBusNumber);
            intent.putExtra("Start", "Assigned Route");
        }
        startActivity(intent);
    }

    private void loadBuses() {
        RetrofitClient.getApi(getContext()).getAllBuses().enqueue(new Callback<List<Bus>>() {
            @Override
            public void onResponse(Call<List<Bus>> call, Response<List<Bus>> response) {
                if (!isAdded()) return;
                if (response.isSuccessful() && response.body() != null) {
                    allBuses.clear();
                    allBuses.addAll(response.body());
                    String query = (etSearch != null && etSearch.getText() != null)
                            ? etSearch.getText().toString() : "";
                    filterBuses(query);
                }
            }

            @Override
            public void onFailure(Call<List<Bus>> call, Throwable t) {
                if (!isAdded()) return;
                Toast.makeText(getContext(), "Failed to load buses: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void filterBuses(String rawQuery) {
        String q = rawQuery.trim().toLowerCase(Locale.US);
        filteredBuses.clear();
        if (q.isEmpty()) {
            filteredBuses.addAll(allBuses);
        } else {
            for (Bus b : allBuses) {
                String num = b.getBusNumber() != null ? b.getBusNumber().toLowerCase(Locale.US) : "";
                String src = b.getSource() != null ? b.getSource().toLowerCase(Locale.US) : "";
                String dst = b.getDestination() != null ? b.getDestination().toLowerCase(Locale.US) : "";
                String drv = b.getDriverName() != null ? b.getDriverName().toLowerCase(Locale.US) : "";
                if (num.contains(q) || src.contains(q) || dst.contains(q) || drv.contains(q)) {
                    filteredBuses.add(b);
                }
            }
        }
        adapter.notifyDataSetChanged();
        if (tvBusCountPill != null) {
            tvBusCountPill.setText(filteredBuses.size() + (filteredBuses.size() == 1 ? " Bus" : " Buses"));
        }
        if (tvHomeEmptyBuses != null) {
            tvHomeEmptyBuses.setVisibility(filteredBuses.isEmpty() ? View.VISIBLE : View.GONE);
        }
    }
}
