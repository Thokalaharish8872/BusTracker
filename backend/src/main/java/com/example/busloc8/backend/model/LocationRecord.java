package com.example.busloc8.backend.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "location_records")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LocationRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String busNumber;

    private String driverEmail;

    private Double latitude;
    private Double longitude;
    private Double speed;
    private Float heading;

    private LocalDateTime recordedAt;
}
