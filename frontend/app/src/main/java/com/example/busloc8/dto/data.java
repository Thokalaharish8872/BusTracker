package com.example.busloc8.dto;

public class data {
    public String BusNumber = "";
    public String CollegeName = "";
    public String Start = "";
    public String NumberPlate = "";
    public String StartTime = "";
    public String EndTime = "";
    public String stops = "";
    public String ArrivingTime = "";
    public String stLat = "";
    public String stLon = "";
    public String endLat = "";
    public String endLon = "";
    public String points = "";
    public String[] waypoints = {"via:17.35529372435894, 78.55642408980903"};

    public data() {
    }

    public data(String CollegeName, String Start, String number) {
        this.BusNumber = number;
        this.Start = Start;
        this.CollegeName = CollegeName;
    }

    public data(String Start, String BusNumber, String NumberPlate, String StartTime, String EndTime,
                String stops, String ArrivingTime, String stLat, String stLon, String endLat, String endLon, String points) {
        this.Start = Start;
        this.BusNumber = BusNumber;
        this.NumberPlate = NumberPlate;
        this.StartTime = StartTime;
        this.EndTime = EndTime;
        this.stops = stops;
        this.ArrivingTime = ArrivingTime;
        this.stLat = stLat;
        this.stLon = stLon;
        this.endLat = endLat;
        this.endLon = endLon;
        this.points = points;
    }
}
