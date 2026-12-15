package com.example.busloc8.backend.controller;

import com.example.busloc8.backend.model.BusStop;
import com.example.busloc8.backend.repository.BusRepository;
import com.example.busloc8.backend.repository.BusStopRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/stops")
@RequiredArgsConstructor
public class BusStopController {

    private final BusStopRepository busStopRepository;
    private final BusRepository busRepository;

    @GetMapping("/{busNumber}")
    public ResponseEntity<List<BusStop>> getStopsByBus(@PathVariable String busNumber) {
        return ResponseEntity.ok(busStopRepository.findByBusNumberOrderByStopOrderAsc(busNumber));
    }

    @PostMapping("/{busNumber}")
    @Transactional
    public ResponseEntity<List<BusStop>> saveStopsForBus(
            @PathVariable String busNumber,
            @RequestBody List<BusStop> stops) {

        busStopRepository.deleteByBusNumber(busNumber);

        for (int i = 0; i < stops.size(); i++) {
            BusStop stop = stops.get(i);
            stop.setId(null);
            stop.setBusNumber(busNumber);
            if (stop.getStopOrder() == null) {
                stop.setStopOrder(i + 1);
            }
        }

        List<BusStop> saved = busStopRepository.saveAll(stops);

        busRepository.findByBusNumber(busNumber).ifPresent(bus -> {
            bus.setStops(saved.size());
            if (!saved.isEmpty()) {
                bus.setStartLatitude(saved.get(0).getLatitude());
                bus.setStartLongitude(saved.get(0).getLongitude());
            }
            busRepository.save(bus);
        });

        return ResponseEntity.ok(saved);
    }
}
