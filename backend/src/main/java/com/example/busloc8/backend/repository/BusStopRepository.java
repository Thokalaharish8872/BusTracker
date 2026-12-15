package com.example.busloc8.backend.repository;

import com.example.busloc8.backend.model.BusStop;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BusStopRepository extends JpaRepository<BusStop, Long> {
    List<BusStop> findByBusNumberOrderByStopOrderAsc(String busNumber);
    void deleteByBusNumber(String busNumber);
}
