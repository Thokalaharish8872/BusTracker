package com.example.busloc8.backend.service;

import com.example.busloc8.backend.model.Bus;
import com.example.busloc8.backend.repository.BusRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class BusService {

    private final BusRepository busRepository;

    public List<Bus> getAllBuses() {
        return busRepository.findAll();
    }

    public Optional<Bus> getBusById(Long id) {
        return busRepository.findById(id);
    }

    public Optional<Bus> getBusByNumber(String busNumber) {
        return busRepository.findByBusNumber(busNumber);
    }

    public Bus saveBus(Bus bus) {
        return busRepository.save(bus);
    }

    public Bus updateBus(Long id, Bus updatedBus) {
        return busRepository.findById(id).map(bus -> {
            if (updatedBus.getBusNumber() != null) bus.setBusNumber(updatedBus.getBusNumber());
            if (updatedBus.getNumberPlate() != null) bus.setNumberPlate(updatedBus.getNumberPlate());
            if (updatedBus.getDriverName() != null) bus.setDriverName(updatedBus.getDriverName());
            if (updatedBus.getSource() != null) bus.setSource(updatedBus.getSource());
            if (updatedBus.getDestination() != null) bus.setDestination(updatedBus.getDestination());
            if (updatedBus.getRoute() != null) bus.setRoute(updatedBus.getRoute());
            if (updatedBus.getBoardingTime() != null) bus.setBoardingTime(updatedBus.getBoardingTime());
            if (updatedBus.getArrivalTime() != null) bus.setArrivalTime(updatedBus.getArrivalTime());
            if (updatedBus.getStops() > 0) bus.setStops(updatedBus.getStops());
            if (updatedBus.getStartLatitude() != 0) bus.setStartLatitude(updatedBus.getStartLatitude());
            if (updatedBus.getStartLongitude() != 0) bus.setStartLongitude(updatedBus.getStartLongitude());
            if (updatedBus.getPolyline() != null) bus.setPolyline(updatedBus.getPolyline());
            return busRepository.save(bus);
        }).orElseThrow(() -> new IllegalArgumentException("Bus not found with id: " + id));
    }

    public void deleteBus(Long id) {
        busRepository.deleteById(id);
    }
}
