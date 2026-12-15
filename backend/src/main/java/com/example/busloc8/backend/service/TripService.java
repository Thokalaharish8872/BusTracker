package com.example.busloc8.backend.service;

import com.example.busloc8.backend.dto.TripRequest;
import com.example.busloc8.backend.model.Trip;
import com.example.busloc8.backend.repository.TripRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class TripService {

    private final TripRepository tripRepository;

    public Trip startTrip(TripRequest request) {
        tripRepository.findFirstByBusNumberAndStatus(request.getBusNumber(), "ACTIVE")
                .ifPresent(trip -> {
                    trip.setStatus("COMPLETED");
                    trip.setEndTime(LocalDateTime.now());
                    tripRepository.save(trip);
                });

        Trip newTrip = Trip.builder()
                .busNumber(request.getBusNumber())
                .driverEmail(request.getDriverEmail())
                .startTime(LocalDateTime.now())
                .status("ACTIVE")
                .build();

        return tripRepository.save(newTrip);
    }

    public Trip endTrip(TripRequest request) {
        Trip trip = tripRepository.findFirstByBusNumberAndStatus(request.getBusNumber(), "ACTIVE")
                .orElseThrow(() -> new IllegalArgumentException("No active trip found for bus: " + request.getBusNumber()));

        trip.setStatus("COMPLETED");
        trip.setEndTime(LocalDateTime.now());
        return tripRepository.save(trip);
    }

    public boolean isTripActive(String busNumber) {
        return tripRepository.findFirstByBusNumberAndStatus(busNumber, "ACTIVE").isPresent();
    }

    public List<Trip> getActiveTrips() {
        return tripRepository.findByStatus("ACTIVE");
    }
}
