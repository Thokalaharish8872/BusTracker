package com.example.busloc8.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.busloc8.GoogleMaps;
import com.example.busloc8.R;
import com.example.busloc8.dto.BusLocationDto;
import com.example.busloc8.retrofit.RetrofitClient;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AdminTripsFragment extends Fragment {

    private RecyclerView recyclerView;
    private TextView tvEmptyState;
    private final List<BusLocationDto> locations = new ArrayList<>();
    private LiveLocationAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_admin_list, container, false);

        TextView title = view.findViewById(R.id.tvAdminTitle);
        TextView subtitle = view.findViewById(R.id.tvAdminSubtitle);
        tvEmptyState = view.findViewById(R.id.tvEmptyState);
        recyclerView = view.findViewById(R.id.adminRecyclerView);
        FloatingActionButton fab = view.findViewById(R.id.fabAdminAction);

        title.setText("Live Bus Tracking");
        subtitle.setText("Tap any bus to inspect on map; tap button to refresh");
        fab.setImageResource(R.drawable.baseline_refresh_24);

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new LiveLocationAdapter(locations);
        recyclerView.setAdapter(adapter);

        fab.setOnClickListener(v -> loadLiveLocations());

        loadLiveLocations();
        return view;
    }

    private void loadLiveLocations() {
        RetrofitClient.getApi(getContext()).getAllLiveLocations().enqueue(new Callback<List<BusLocationDto>>() {
            @Override
            public void onResponse(Call<List<BusLocationDto>> call, Response<List<BusLocationDto>> response) {
                if (!isAdded()) return;
                if (response.isSuccessful() && response.body() != null) {
                    locations.clear();
                    locations.addAll(response.body());
                    adapter.notifyDataSetChanged();
                    tvEmptyState.setText("No live bus broadcasts yet");
                    tvEmptyState.setVisibility(locations.isEmpty() ? View.VISIBLE : View.GONE);
                } else {
                    Toast.makeText(getContext(), "Failed to load live locations", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<BusLocationDto>> call, Throwable t) {
                if (!isAdded()) return;
                Toast.makeText(getContext(), "Connection Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private class LiveLocationAdapter extends RecyclerView.Adapter<LiveLocationAdapter.VH> {
        private final List<BusLocationDto> items;

        LiveLocationAdapter(List<BusLocationDto> items) {
            this.items = items;
        }

        class VH extends RecyclerView.ViewHolder {
            TextView tvBusNo, tvStatus, tvDriver, tvCoords;

            VH(View itemView) {
                super(itemView);
                tvBusNo = itemView.findViewById(R.id.tvTripBusNo);
                tvStatus = itemView.findViewById(R.id.tvTripStatus);
                tvDriver = itemView.findViewById(R.id.tvTripDriver);
                tvCoords = itemView.findViewById(R.id.tvTripCoords);
            }
        }

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_admin_trip, parent, false);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(@NonNull VH holder, int position) {
            BusLocationDto loc = items.get(position);
            holder.tvBusNo.setText("Bus " + loc.getBusNumber());
            boolean active = Boolean.TRUE.equals(loc.getIsTripActive());
            holder.tvStatus.setText(active ? "ACTIVE TRIP" : "STANDBY");
            holder.tvDriver.setText("Driver: " + (loc.getDriverName() != null ? loc.getDriverName() : "N/A"));
            double lat = loc.getLatitude() != null ? loc.getLatitude() : 0.0;
            double lon = loc.getLongitude() != null ? loc.getLongitude() : 0.0;
            double speed = loc.getSpeed() != null ? loc.getSpeed() : 0.0;
            holder.tvCoords.setText(String.format(Locale.US, "GPS: %.4f, %.4f | Speed: %.1f km/h", lat, lon, speed));

            holder.itemView.setOnClickListener(v -> {
                Intent i = new Intent(v.getContext(), GoogleMaps.class);
                i.putExtra("BusNumber", loc.getBusNumber());
                i.putExtra("stLat", String.valueOf(lat));
                i.putExtra("stLon", String.valueOf(lon));
                i.putExtra("Start", "Live Position");
                v.getContext().startActivity(i);
            });
        }

        @Override
        public int getItemCount() {
            return items.size();
        }
    }
}
