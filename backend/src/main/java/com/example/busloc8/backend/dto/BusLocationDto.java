package com.example.busloc8.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BusLocationDto {
    private String busNumber;
    private Double latitude;
    private Double longitude;
    private Double speed;
    private Float heading;
    private Long lastUpdated;
    private Boolean isTripActive;
    private String driverName;
}
