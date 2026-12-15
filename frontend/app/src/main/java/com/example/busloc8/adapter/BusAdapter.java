package com.example.busloc8.adapter;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.busloc8.GoogleMaps;
import com.example.busloc8.R;
import com.example.busloc8.dto.Bus;

import java.util.List;

public class BusAdapter extends RecyclerView.Adapter<BusAdapter.ViewHolder> {

    private final List<Bus> busList;

    public BusAdapter(List<Bus> busList) {
        this.busList = busList;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView busNo, source, destination, eatTime, numberPlate, startTime, endTime, stops, tvDriverName;

        public ViewHolder(View itemView) {
            super(itemView);
            busNo = itemView.findViewById(R.id.busNo);
            source = itemView.findViewById(R.id.source);
            destination = itemView.findViewById(R.id.destination);
            eatTime = itemView.findViewById(R.id.eatTime);
            numberPlate = itemView.findViewById(R.id.NumberPlate);
            startTime = itemView.findViewById(R.id.StartTime);
            endTime = itemView.findViewById(R.id.EndTime);
            stops = itemView.findViewById(R.id.stops);
            tvDriverName = itemView.findViewById(R.id.tvDriverName);
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.each_bus_for_search, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Bus bus = busList.get(position);

        if (holder.busNo != null) {
            holder.busNo.setText(bus.getBusNumber() != null ? "Bus " + bus.getBusNumber() : "Bus");
        }
        if (holder.source != null && bus.getSource() != null) {
            holder.source.setText(bus.getSource());
        }
        if (holder.destination != null && bus.getDestination() != null) {
            holder.destination.setText(bus.getDestination());
        }
        if (holder.numberPlate != null && bus.getNumberPlate() != null) {
            holder.numberPlate.setText(bus.getNumberPlate());
        }
        if (holder.startTime != null && bus.getBoardingTime() != null) {
            holder.startTime.setText(bus.getBoardingTime());
        }
        if (holder.endTime != null && bus.getArrivalTime() != null) {
            holder.endTime.setText(bus.getArrivalTime());
        }
        if (holder.stops != null) {
            holder.stops.setText(bus.getStops() + " stops");
        }
        if (holder.eatTime != null) {
            holder.eatTime.setText(String.valueOf(Math.max(10, bus.getStops() * 2)));
        }
        if (holder.tvDriverName != null) {
            String driver = (bus.getDriverName() != null && !bus.getDriverName().isEmpty())
                    ? bus.getDriverName() : "Assigned Driver";
            holder.tvDriverName.setText("Driver: " + driver);
        }

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(v.getContext(), GoogleMaps.class);
            intent.putExtra("BusNumber", bus.getBusNumber());
            intent.putExtra("NumberPlate", bus.getNumberPlate());
            intent.putExtra("Start", bus.getSource());
            intent.putExtra("StartTime", bus.getBoardingTime());
            intent.putExtra("EndTime", bus.getArrivalTime());
            intent.putExtra("stops", String.valueOf(bus.getStops()));
            intent.putExtra("stLat", String.valueOf(bus.getStartLatitude()));
            intent.putExtra("stLon", String.valueOf(bus.getStartLongitude()));
            intent.putExtra("points", bus.getPolyline());
            v.getContext().startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return busList != null ? busList.size() : 0;
    }
}
