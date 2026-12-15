package com.example.busloc8.backend.controller;

import com.example.busloc8.backend.dto.BusLocationDto;
import com.example.busloc8.backend.dto.LocationUpdateRequest;
import com.example.busloc8.backend.service.LocationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.Collection;

@RestController
@RequestMapping("/api/location")
@RequiredArgsConstructor
public class LocationController {

    private final LocationService locationService;

    @PostMapping("/update")
    public ResponseEntity<BusLocationDto> updateLocation(@RequestBody LocationUpdateRequest request) {
        BusLocationDto updated = locationService.updateLocation(request);
        return ResponseEntity.ok(updated);
    }

    @GetMapping("/{busNumber}")
    public ResponseEntity<BusLocationDto> getLatestLocation(@PathVariable String busNumber) {
        return locationService.getLatestLocation(busNumber)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/all")
    public ResponseEntity<Collection<BusLocationDto>> getAllLocations() {
        return ResponseEntity.ok(locationService.getAllLiveLocations());
    }

    @GetMapping(value = "/stream/{busNumber}", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter streamBusLocation(@PathVariable String busNumber) {
        return locationService.subscribeToBusStream(busNumber);
    }

    @MessageMapping("/bus/location")
    public void handleWsLocationUpdate(@Payload LocationUpdateRequest request) {
        locationService.updateLocation(request);
    }
}
