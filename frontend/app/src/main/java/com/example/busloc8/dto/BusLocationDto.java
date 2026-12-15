package com.example.busloc8.dto;

public class BusLocationDto {
    private String busNumber;
    private Double latitude;
    private Double longitude;
    private Double speed;
    private Float heading;
    private Long lastUpdated;
    private Boolean isTripActive;
    private String driverName;

    public BusLocationDto() {}

    public String getBusNumber() { return busNumber; }
    public void setBusNumber(String busNumber) { this.busNumber = busNumber; }

    public Double getLatitude() { return latitude; }
    public void setLatitude(Double latitude) { this.latitude = latitude; }

    public Double getLongitude() { return longitude; }
    public void setLongitude(Double longitude) { this.longitude = longitude; }

    public Double getSpeed() { return speed; }
    public void setSpeed(Double speed) { this.speed = speed; }

    public Float getHeading() { return heading; }
    public void setHeading(Float heading) { this.heading = heading; }

    public Long getLastUpdated() { return lastUpdated; }
    public void setLastUpdated(Long lastUpdated) { this.lastUpdated = lastUpdated; }

    public Boolean getIsTripActive() { return isTripActive; }
    public void setIsTripActive(Boolean isTripActive) { this.isTripActive = isTripActive; }

    public String getDriverName() { return driverName; }
    public void setDriverName(String driverName) { this.driverName = driverName; }
}
