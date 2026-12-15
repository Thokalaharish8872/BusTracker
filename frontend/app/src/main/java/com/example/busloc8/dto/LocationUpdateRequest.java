package com.example.busloc8.dto;

public class LocationUpdateRequest {
    private String busNumber;
    private String driverEmail;
    private Double latitude;
    private Double longitude;
    private Double speed;
    private Float heading;
    private Long timestamp;

    public LocationUpdateRequest() {}

    public LocationUpdateRequest(String busNumber, String driverEmail, Double latitude, Double longitude, Double speed, Float heading, Long timestamp) {
        this.busNumber = busNumber;
        this.driverEmail = driverEmail;
        this.latitude = latitude;
        this.longitude = longitude;
        this.speed = speed;
        this.heading = heading;
        this.timestamp = timestamp;
    }

    public String getBusNumber() { return busNumber; }
    public void setBusNumber(String busNumber) { this.busNumber = busNumber; }

    public String getDriverEmail() { return driverEmail; }
    public void setDriverEmail(String driverEmail) { this.driverEmail = driverEmail; }

    public Double getLatitude() { return latitude; }
    public void setLatitude(Double latitude) { this.latitude = latitude; }

    public Double getLongitude() { return longitude; }
    public void setLongitude(Double longitude) { this.longitude = longitude; }

    public Double getSpeed() { return speed; }
    public void setSpeed(Double speed) { this.speed = speed; }

    public Float getHeading() { return heading; }
    public void setHeading(Float heading) { this.heading = heading; }

    public Long getTimestamp() { return timestamp; }
    public void setTimestamp(Long timestamp) { this.timestamp = timestamp; }
}
