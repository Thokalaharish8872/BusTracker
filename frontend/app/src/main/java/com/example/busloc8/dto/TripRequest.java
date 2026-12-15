package com.example.busloc8.dto;

public class TripRequest {
    private String busNumber;
    private String driverEmail;

    public TripRequest() {}

    public TripRequest(String busNumber, String driverEmail) {
        this.busNumber = busNumber;
        this.driverEmail = driverEmail;
    }

    public String getBusNumber() { return busNumber; }
    public void setBusNumber(String busNumber) { this.busNumber = busNumber; }

    public String getDriverEmail() { return driverEmail; }
    public void setDriverEmail(String driverEmail) { this.driverEmail = driverEmail; }
}
