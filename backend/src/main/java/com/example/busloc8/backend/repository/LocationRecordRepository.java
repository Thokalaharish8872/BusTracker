package com.example.busloc8.backend.repository;

import com.example.busloc8.backend.model.LocationRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LocationRecordRepository extends JpaRepository<LocationRecord, Long> {
    List<LocationRecord> findTop50ByBusNumberOrderByRecordedAtDesc(String busNumber);
    Optional<LocationRecord> findTopByBusNumberOrderByRecordedAtDesc(String busNumber);
    Optional<LocationRecord> findTopByDriverEmailOrderByRecordedAtDesc(String driverEmail);
}
