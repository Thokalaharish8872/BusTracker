package com.example.busloc8.dto;

public class Bus {

    private Long id;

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

    private String polyline;

    public Bus() {}

    public Bus(Long id, String arrivalTime, String source, String busNumber, String numberPlate, String driverName, String route, String destination, String boardingTime, int stops, double startLatitude, String polyline, double startLongitude) {
        this.id = id;
        this.arrivalTime = arrivalTime;
        this.source = source;
        this.busNumber = busNumber;
        this.numberPlate = numberPlate;
        this.driverName = driverName;
        this.route = route;
        this.destination = destination;
        this.boardingTime = boardingTime;
        this.stops = stops;
        this.startLatitude = startLatitude;
        this.polyline = polyline;
        this.startLongitude = startLongitude;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getBusNumber() {
        return busNumber;
    }

    public void setBusNumber(String busNumber) {
        this.busNumber = busNumber;
    }

    public String getNumberPlate() {
        return numberPlate;
    }

    public void setNumberPlate(String numberPlate) {
        this.numberPlate = numberPlate;
    }

    public String getDriverName() {
        return driverName;
    }

    public void setDriverName(String driverName) {
        this.driverName = driverName;
    }

    public String getStartLocation() {
        return source;
    }

    public void setStartLocation(String source) {
        this.source = source;
    }

    public String getDestination() {
        return destination;
    }

    public void setDestination(String destination) {
        this.destination = destination;
    }

    public String getRoute() {
        return route;
    }

    public void setRoute(String route) {
        this.route = route;
    }

    public String getBoardingTime() {
        return boardingTime;
    }

    public void setBoardingTime(String boardingTime) {
        this.boardingTime = boardingTime;
    }

    public String getArrivalTime() {
        return arrivalTime;
    }

    public void setArrivalTime(String arrivalTime) {
        this.arrivalTime = arrivalTime;
    }

    public int getStops() {
        return stops;
    }

    public void setStops(int stops) {
        this.stops = stops;
    }

    public double getStartLatitude() {
        return startLatitude;
    }

    public void setStartLatitude(double startLatitude) {
        this.startLatitude = startLatitude;
    }

    public double getStartLongitude() {
        return startLongitude;
    }

    public void setStartLongitude(double startLongitude) {
        this.startLongitude = startLongitude;
    }

    public String getPolyline() {
        return polyline;
    }

    public void setPolyline(String polyline) {
        this.polyline = polyline;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }
}