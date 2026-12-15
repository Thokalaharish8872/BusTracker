package com.example.busloc8.backend.service;

import com.example.busloc8.backend.dto.BusLocationDto;
import com.example.busloc8.backend.dto.LocationUpdateRequest;
import com.example.busloc8.backend.model.LocationRecord;
import com.example.busloc8.backend.model.User;
import com.example.busloc8.backend.repository.LocationRecordRepository;
import com.example.busloc8.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
@RequiredArgsConstructor
@Slf4j
public class LocationService {

    private final LocationRecordRepository locationRecordRepository;
    private final UserRepository userRepository;
    private final TripService tripService;
    private final SimpMessagingTemplate messagingTemplate;

    // Cache of latest bus locations
    private final Map<String, BusLocationDto> liveLocations = new ConcurrentHashMap<>();

    // SSE subscribers per busNumber
    private final Map<String, List<SseEmitter>> sseEmitters = new ConcurrentHashMap<>();

    public BusLocationDto updateLocation(LocationUpdateRequest request) {
        boolean active = tripService.isTripActive(request.getBusNumber());
        long now = request.getTimestamp() != null ? request.getTimestamp() : System.currentTimeMillis();

        BusLocationDto dto = BusLocationDto.builder()
                .busNumber(request.getBusNumber())
                .latitude(request.getLatitude())
                .longitude(request.getLongitude())
                .speed(request.getSpeed() != null ? request.getSpeed() : 0.0)
                .heading(request.getHeading() != null ? request.getHeading() : 0.0f)
                .lastUpdated(now)
                .isTripActive(active)
                .driverName(request.getDriverEmail())
                .build();

        // 1. Update cache
        liveLocations.put(request.getBusNumber(), dto);

        // 2. Persist to database async / record
        LocationRecord record = LocationRecord.builder()
                .busNumber(request.getBusNumber())
                .driverEmail(request.getDriverEmail())
                .latitude(request.getLatitude())
                .longitude(request.getLongitude())
                .speed(request.getSpeed())
                .heading(request.getHeading())
                .recordedAt(LocalDateTime.now())
                .build();
        locationRecordRepository.save(record);

        // 3. Broadcast to WebSockets
        try {
            messagingTemplate.convertAndSend("/topic/bus-location/" + request.getBusNumber(), dto);
            messagingTemplate.convertAndSend("/topic/bus-locations", dto);
        } catch (Exception e) {
            log.warn("WebSocket notification error: {}", e.getMessage());
        }

        // 4. Notify SSE subscribers
        notifySseEmitters(request.getBusNumber(), dto);

        return dto;
    }

    public Optional<BusLocationDto> getLatestLocation(String busNumber) {
        if (busNumber == null) return Optional.empty();
        String key = busNumber.trim();
        BusLocationDto cached = liveLocations.get(key);
        if (cached != null) {
            cached.setIsTripActive(tripService.isTripActive(key));
            return Optional.of(cached);
        }

        Optional<LocationRecord> fromDb = locationRecordRepository.findTopByBusNumberOrderByRecordedAtDesc(key);
        if (fromDb.isEmpty()) {
            // Fallback: find the driver assigned to this busNumber and fetch their latest location
            List<User> drivers = userRepository.findByUserType(2);
            for (User driver : drivers) {
                if (driver.getAssignedBusNumber() != null && driver.getAssignedBusNumber().trim().equalsIgnoreCase(key)) {
                    fromDb = locationRecordRepository.findTopByDriverEmailOrderByRecordedAtDesc(driver.getEmail());
                    if (fromDb.isPresent()) break;
                }
            }
        }

        return fromDb.map(rec -> {
                    BusLocationDto dto = BusLocationDto.builder()
                            .busNumber(key)
                            .latitude(rec.getLatitude())
                            .longitude(rec.getLongitude())
                            .speed(rec.getSpeed() != null ? rec.getSpeed() : 0.0)
                            .heading(rec.getHeading() != null ? rec.getHeading() : 0.0f)
                            .lastUpdated(System.currentTimeMillis())
                            .isTripActive(tripService.isTripActive(key))
                            .driverName(rec.getDriverEmail())
                            .build();
                    liveLocations.put(key, dto);
                    return dto;
                });
    }

    public Collection<BusLocationDto> getAllLiveLocations() {
        return liveLocations.values();
    }

    public SseEmitter subscribeToBusStream(String busNumber) {
        SseEmitter emitter = new SseEmitter(180_000L); // 3 minutes timeout
        sseEmitters.computeIfAbsent(busNumber, k -> new CopyOnWriteArrayList<>()).add(emitter);

        emitter.onCompletion(() -> removeEmitter(busNumber, emitter));
        emitter.onTimeout(() -> removeEmitter(busNumber, emitter));
        emitter.onError((e) -> removeEmitter(busNumber, emitter));

        // Immediately send current cached location if exists
        BusLocationDto current = liveLocations.get(busNumber);
        if (current != null) {
            try {
                emitter.send(SseEmitter.event().name("location").data(current));
            } catch (IOException e) {
                removeEmitter(busNumber, emitter);
            }
        }

        return emitter;
    }

    private void notifySseEmitters(String busNumber, BusLocationDto dto) {
        List<SseEmitter> emitters = sseEmitters.get(busNumber);
        if (emitters != null) {
            List<SseEmitter> failed = new ArrayList<>();
            for (SseEmitter emitter : emitters) {
                try {
                    emitter.send(SseEmitter.event().name("location").data(dto));
                } catch (Exception e) {
                    failed.add(emitter);
                }
            }
            emitters.removeAll(failed);
        }
    }

    private void removeEmitter(String busNumber, SseEmitter emitter) {
        List<SseEmitter> emitters = sseEmitters.get(busNumber);
        if (emitters != null) {
            emitters.remove(emitter);
        }
    }
}
