package com.example.busloc8.backend.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "buses")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Bus {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String busNumber;

    private String numberPlate;
    private String driverName;

    private String source;
    private String destination;

    private String route;
    private String boardingTime;
    private String arrivalTime;

    private int stops;

    private double startLatitude;
    private double startLongitude;

    @Lob
    @Column(columnDefinition = "TEXT")
    private String polyline;
}
