package com.example.busloc8.backend.controller;

import com.example.busloc8.backend.dto.TripRequest;
import com.example.busloc8.backend.model.Trip;
import com.example.busloc8.backend.service.TripService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/trips")
@RequiredArgsConstructor
public class TripController {

    private final TripService tripService;

    @PostMapping("/start")
    public ResponseEntity<Trip> startTrip(@RequestBody TripRequest request) {
        return ResponseEntity.ok(tripService.startTrip(request));
    }

    @PostMapping("/end")
    public ResponseEntity<Trip> endTrip(@RequestBody TripRequest request) {
        return ResponseEntity.ok(tripService.endTrip(request));
    }

    @GetMapping("/active")
    public ResponseEntity<List<Trip>> getActiveTrips() {
        return ResponseEntity.ok(tripService.getActiveTrips());
    }
}
