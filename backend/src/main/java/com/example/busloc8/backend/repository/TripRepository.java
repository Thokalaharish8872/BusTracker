package com.example.busloc8.backend.repository;

import com.example.busloc8.backend.model.Trip;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TripRepository extends JpaRepository<Trip, Long> {
    List<Trip> findByStatus(String status);
    Optional<Trip> findFirstByBusNumberAndStatus(String busNumber, String status);
    Optional<Trip> findFirstByDriverEmailAndStatus(String driverEmail, String status);
}
